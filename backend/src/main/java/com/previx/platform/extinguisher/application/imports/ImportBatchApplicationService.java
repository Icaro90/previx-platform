package com.previx.platform.extinguisher.application.imports;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.previx.platform.extinguisher.application.port.in.MvpUseCases;
import com.previx.platform.extinguisher.application.port.in.MvpUseCases.CustomerInput;
import com.previx.platform.extinguisher.application.port.in.MvpUseCases.EquipmentInput;
import com.previx.platform.extinguisher.application.port.in.MvpUseCases.SaleInput;
import com.previx.platform.extinguisher.application.port.in.MvpUseCases.ServiceOrderInput;
import com.previx.platform.extinguisher.application.port.in.MvpUseCases.ServiceOrderItemInput;
import com.previx.platform.extinguisher.application.port.out.ImportBatchStore;
import com.previx.platform.extinguisher.application.port.out.TenantScopePort;
import com.previx.platform.extinguisher.application.port.out.TenantScopePort.TenantScope;
import com.previx.platform.extinguisher.domain.EquipmentFamily;
import com.previx.platform.extinguisher.domain.ServiceType;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ImportBatchApplicationService {
    private static final List<String> GROUPS = List.of("customers", "equipment", "service-orders", "sales");
    private final ImportBatchStore store;
    private final TenantScopePort tenantScope;
    private final MvpUseCases useCases;
    private final ImportRowTransaction rowTransaction;
    private final ObjectMapper json;
    private final long ttlHours;

    public ImportBatchApplicationService(ImportBatchStore store, TenantScopePort tenantScope, MvpUseCases useCases,
                                         ImportRowTransaction rowTransaction,
                                         ObjectMapper json, @Value("${app.imports.batch-ttl-hours:24}") long ttlHours) {
        this.store = store; this.tenantScope = tenantScope; this.useCases = useCases; this.rowTransaction = rowTransaction; this.json = json;
        this.ttlHours = Math.max(1, ttlHours);
    }

    @Transactional
    public Preview preview(Map<String, List<Map<String, String>>> groups) {
        TenantScope scope = adminScope();
        if (groups == null || groups.isEmpty() || groups.keySet().stream().anyMatch(g -> !GROUPS.contains(g))) {
            throw new IllegalArgumentException("Selecione ao menos um grupo válido para a importação.");
        }
        Map<String, List<PreviewRow>> rows = new LinkedHashMap<>();
        Map<String, Object> payload = new LinkedHashMap<>();
        for (var group : groups.entrySet()) {
            List<PreviewRow> groupRows = new ArrayList<>();
            Map<Integer, String> duplicateLines = duplicateLines(group.getKey(), group.getValue());
            int line = 1;
            for (Map<String, String> values : group.getValue()) {
                line++;
                String issue = validate(group.getKey(), values);
                if (issue == null) issue = duplicateLines.get(line);
                if (issue == null && duplicate(group.getKey(), values)) issue = "Registro possivelmente duplicado; corrija ou remova a linha antes de importar.";
                groupRows.add(new PreviewRow(line, issue == null ? "valid" : "invalid", issue, values));
            }
            rows.put(group.getKey(), groupRows);
            payload.put(group.getKey(), group.getValue());
        }
        String id = UUID.randomUUID().toString();
        Instant now = Instant.now();
        try {
            store.save(new ImportBatchStore.Batch(id, scope.providerId().value(), scope.username(), now,
                    now.plus(ttlHours, ChronoUnit.HOURS), "preview", json.writeValueAsString(payload)));
        } catch (Exception e) { throw new IllegalStateException("Não foi possível guardar a prévia da importação.", e); }
        return new Preview(id, now.plus(ttlHours, ChronoUnit.HOURS), rows);
    }

    @Transactional
    public ImportResult confirm(String batchId) {
        TenantScope scope = adminScope();
        ImportBatchStore.Batch batch = store.findActive(batchId, scope.providerId().value(), scope.username(), Instant.now())
                .orElseThrow(() -> new IllegalArgumentException("Prévia não encontrada ou expirada."));
        if ("completed".equals(batch.status())) {
            try { return json.readValue(batch.payload(), ImportResult.class); }
            catch (Exception e) { throw new IllegalStateException("Resultado da prévia inválido.", e); }
        }
        if (!"preview".equals(batch.status())) throw new IllegalArgumentException("Esta prévia não pode ser confirmada.");
        try {
            Map<String, List<Map<String, String>>> groups = json.readValue(batch.payload(), new TypeReference<>() {});
            Map<String, List<PreviewRow>> results = new LinkedHashMap<>();
            for (String group : List.of("customers", "equipment", "service-orders", "sales")) {
                if (!groups.containsKey(group)) continue;
                List<PreviewRow> rows = new ArrayList<>();
                Map<Integer, String> duplicateLines = duplicateLines(group, groups.get(group));
                int line = 1;
                for (Map<String, String> values : groups.get(group)) {
                    line++;
                    String issue = validate(group, values);
                    if (issue == null) issue = duplicateLines.get(line);
                    if (issue == null && duplicate(group, values)) issue = "Registro possivelmente duplicado; a linha não foi importada.";
                    if (issue == null) {
                        try { rowTransaction.run(() -> importRow(group, values)); }
                        catch (RuntimeException e) { issue = safeMessage(e); }
                    }
                    rows.add(new PreviewRow(line, issue == null ? "imported" : "error", issue, values));
                }
                results.put(group, rows.stream().map(row -> new PreviewRow(row.line(), row.status(), row.issue(), Map.of())).toList());
            }
            ImportResult response = new ImportResult(batch.id(), results);
            store.save(new ImportBatchStore.Batch(batch.id(), batch.providerId(), batch.createdBy(), batch.createdAt(),
                    batch.expiresAt(), "completed", json.writeValueAsString(response)));
            return response;
        } catch (RuntimeException e) { throw e; }
        catch (Exception e) { throw new IllegalStateException("Não foi possível confirmar a importação.", e); }
    }

    @Transactional(readOnly = true)
    public byte[] errorReport(String batchId) {
        TenantScope scope = adminScope();
        ImportBatchStore.Batch batch = store.findActive(batchId, scope.providerId().value(), scope.username(), Instant.now())
                .orElseThrow(() -> new IllegalArgumentException("Prévia não encontrada ou expirada."));
        try {
            Map<String, List<PreviewRow>> groups;
            if ("completed".equals(batch.status())) groups = json.readValue(batch.payload(), ImportResult.class).groups();
            else groups = previewRows(json.readValue(batch.payload(), new TypeReference<Map<String, List<Map<String, String>>>>() {}));
            StringBuilder csv = new StringBuilder("grupo,linha,status,motivo\r\n");
            groups.forEach((group, rows) -> rows.stream().filter(row -> row.issue() != null).forEach(row -> csv.append(csv(group))
                    .append(',').append(row.line()).append(',').append(csv(row.status())).append(',').append(csv(row.issue())).append("\r\n")));
            return csv.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) { throw new IllegalStateException("Não foi possível gerar o relatório.", e); }
    }

    private void importRow(String group, Map<String, String> row) {
        switch (group) {
            case "customers" -> useCases.createCustomer(new CustomerInput(value(row, "companyName"), value(row, "document"),
                    value(row, "contactName"), value(row, "phone"), value(row, "email"), value(row, "address")));
            case "equipment" -> {
                var customer = findCustomer(row);
                var family = EquipmentFamily.valueOf(value(row, "family").toUpperCase());
                useCases.createEquipment(new EquipmentInput(customer.id(), family, value(row, "displayLabel"),
                        value(row, "locationDescription"), details(row)));
            }
            case "service-orders" -> {
                var customer = findCustomer(row);
                String label = value(row, "equipmentLabel");
                var matches = useCases.equipment(customer.id(), null, null).stream()
                        .filter(e -> e.displayLabel().equalsIgnoreCase(label)).toList();
                if (matches.size() != 1) throw new IllegalArgumentException("Equipamento não encontrado ou vínculo ambíguo; use o nome exato.");
                useCases.createServiceOrder(new ServiceOrderInput(customer.id(), null,
                        ServiceType.valueOf(value(row, "type").toUpperCase()), List.of(new ServiceOrderItemInput(
                                matches.getFirst().id(), value(row, "activityType").isBlank() ? "INSPECTION" : value(row, "activityType"))),
                        LocalDate.parse(value(row, "scheduledDate")), value(row, "technician"), value(row, "notes")));
            }
            case "sales" -> {
                var customer = findCustomer(row);
                useCases.createSale(new SaleInput(customer.id(), value(row, "equipmentType"),
                        Integer.parseInt(value(row, "quantity")), new BigDecimal(value(row, "unitPrice")),
                        LocalDate.parse(value(row, "saleDate")), value(row, "notes")));
            }
            default -> throw new IllegalArgumentException("Grupo de dados inválido.");
        }
    }

    private com.previx.platform.extinguisher.application.dto.MvpData.CustomerView findCustomer(Map<String, String> row) {
        String document = value(row, "customerDocument");
        String name = value(row, "customerName");
        var matches = useCases.customers().stream().filter(c -> !document.isBlank()
                && canonicalDocument(document).equals(canonicalDocument(c.document()))
                || document.isBlank() && !name.isBlank() && name.equalsIgnoreCase(c.companyName())).toList();
        if (matches.size() != 1) throw new IllegalArgumentException("Cliente não encontrado ou vínculo ambíguo; informe o documento exato do cliente.");
        return matches.getFirst();
    }

    private String validate(String group, Map<String, String> row) {
        if (row == null || row.values().stream().allMatch(v -> v == null || v.isBlank())) return "Linha vazia.";
        List<String> required = switch (group) {
            case "customers" -> List.of("companyName");
            case "equipment" -> List.of("customerDocument", "family", "displayLabel");
            case "service-orders" -> List.of("customerDocument", "equipmentLabel", "type", "scheduledDate");
            case "sales" -> List.of("customerDocument", "equipmentType", "quantity", "unitPrice", "saleDate");
            default -> List.of();
        };
        for (String key : required) if (value(row, key).isBlank()) return "Campo obrigatório ausente: " + key;
        try {
            if (group.equals("customers")) com.previx.platform.extinguisher.domain.CustomerContact.cnpj(value(row, "document"));
            if (List.of("equipment", "service-orders", "sales").contains(group)) canonicalDocument(value(row, "customerDocument"));
            if (group.equals("equipment")) EquipmentFamily.valueOf(value(row, "family").toUpperCase());
            if (group.equals("service-orders")) { ServiceType.valueOf(value(row, "type").toUpperCase()); LocalDate.parse(value(row, "scheduledDate")); }
            if (group.equals("sales")) { Integer.parseInt(value(row, "quantity")); new BigDecimal(value(row, "unitPrice")); LocalDate.parse(value(row, "saleDate")); }
        } catch (RuntimeException e) { return "Formato ou valor inválido."; }
        return null;
    }
    private Map<String, List<PreviewRow>> previewRows(Map<String, List<Map<String, String>>> groups) {
        Map<String, List<PreviewRow>> output = new LinkedHashMap<>();
        groups.forEach((group, values) -> {
            List<PreviewRow> rows = new ArrayList<>(); int line = 1; Map<Integer, String> duplicateLines = duplicateLines(group, values);
            for (Map<String, String> value : values) { line++; String issue = validate(group, value); if (issue == null) issue = duplicateLines.get(line); if (issue == null && duplicate(group, value)) issue = "Registro possivelmente duplicado.";
                rows.add(new PreviewRow(line, issue == null ? "valid" : "invalid", issue, value)); }
            output.put(group, rows);
        });
        return output;
    }
    private Map<Integer, String> duplicateLines(String group, List<Map<String, String>> values) {
        Map<String, List<Integer>> occurrences = new LinkedHashMap<>();
        for (int index = 0; index < values.size(); index++) {
            Map<String, String> row = values.get(index);
            if (row == null) continue;
            if (validate(group, row) != null) continue;
            String key = switch (group) {
                case "customers" -> customerKey(row);
                case "equipment" -> (value(row, "customerDocument") + "|" + value(row, "displayLabel")).toLowerCase(Locale.ROOT);
                case "service-orders" -> (value(row, "customerDocument") + "|" + value(row, "equipmentLabel") + "|"
                        + value(row, "type") + "|" + value(row, "scheduledDate")).toLowerCase(Locale.ROOT);
                case "sales" -> (value(row, "customerDocument") + "|" + value(row, "equipmentType") + "|"
                        + value(row, "saleDate") + "|" + Integer.parseInt(value(row, "quantity")) + "|"
                        + new BigDecimal(value(row, "unitPrice")).stripTrailingZeros().toPlainString()).toLowerCase(Locale.ROOT);
                default -> "";
            };
            if (!key.isBlank()) occurrences.computeIfAbsent(key, ignored -> new ArrayList<>()).add(index + 2);
        }
        Map<Integer, String> duplicateLines = new LinkedHashMap<>();
        occurrences.values().stream().filter(lines -> lines.size() > 1).forEach(lines -> lines.forEach(line ->
                duplicateLines.put(line, "Registro duplicado dentro do arquivo; nenhuma linha deste conjunto será importada.")));
        return duplicateLines;
    }
    private static String customerKey(Map<String, String> row) {
        String document = value(row, "document");
        return document.isBlank() ? value(row, "companyName").toLowerCase(Locale.ROOT)
                : com.previx.platform.extinguisher.domain.CustomerContact.cnpj(document);
    }
    private static String canonicalDocument(String document) {
        return document == null || document.isBlank() ? "" : com.previx.platform.extinguisher.domain.CustomerContact.cnpj(document);
    }
    private boolean duplicate(String group, Map<String, String> row) {
        var customers = useCases.customers();
        try { return switch (group) {
            case "customers" -> customers.stream().anyMatch(c -> !value(row, "document").isBlank()
                    ? canonicalDocument(value(row, "document")).equals(canonicalDocument(c.document()))
                    : value(row, "companyName").equalsIgnoreCase(c.companyName()));
            case "equipment" -> {
                var customer = findCustomer(row);
                yield useCases.equipment(customer.id(), null, null).stream()
                        .anyMatch(e -> value(row, "displayLabel").equalsIgnoreCase(e.displayLabel()));
            }
            case "service-orders" -> {
                var customer = findCustomer(row);
                String label = value(row, "equipmentLabel");
                boolean hasEquipment = useCases.equipment(customer.id(), null, null).stream().anyMatch(e -> e.displayLabel().equalsIgnoreCase(label));
                yield !hasEquipment || useCases.serviceOrders().stream().anyMatch(o -> customer.id().equals(o.customerId())
                        && value(row, "type").equalsIgnoreCase(o.type()) && o.scheduledDate() != null
                        && value(row, "scheduledDate").equals(o.scheduledDate().toString()));
            }
            case "sales" -> {
                var customer = findCustomer(row);
                yield useCases.sales().stream().anyMatch(s -> customer.id().equals(s.customerId())
                        && value(row, "equipmentType").equalsIgnoreCase(s.equipmentType())
                        && value(row, "saleDate").equals(String.valueOf(s.saleDate()))
                        && value(row, "quantity").equals(String.valueOf(s.quantity()))
                        && new BigDecimal(value(row, "unitPrice")).compareTo(s.unitPrice()) == 0);
            }
            default -> false;
        }; } catch (IllegalArgumentException unresolvedDependency) { return false; }
    }
    private Map<String, Object> details(Map<String, String> row) {
        String raw = value(row, "details");
        if (raw.isBlank()) return Map.of();
        try { return json.readValue(raw, new TypeReference<>() {}); }
        catch (Exception e) { throw new IllegalArgumentException("Campo details deve conter um objeto JSON válido."); }
    }
    private TenantScope adminScope() {
        TenantScope scope = tenantScope.currentScope();
        if (!scope.admin()) throw new org.springframework.security.access.AccessDeniedException("Importação disponível somente para ADMIN.");
        return scope;
    }
    private static String value(Map<String, String> row, String key) { return row.getOrDefault(key, "").strip(); }
    private static String csv(String value) {
        String safe = value.replace("\r", " ").replace("\n", " ");
        if (!safe.isEmpty() && "=+-@".indexOf(safe.charAt(0)) >= 0) safe = "'" + safe;
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }
    private static String safeMessage(RuntimeException e) { return e.getMessage() == null ? "Linha não importada." : e.getMessage(); }

    public record Preview(String batchId, Instant expiresAt, Map<String, List<PreviewRow>> groups) {}
    public record ImportResult(String batchId, Map<String, List<PreviewRow>> groups) {}
    public record PreviewRow(int line, String status, String issue, Map<String, String> values) {}
}
