package com.previx.platform.extinguisher.adapter.in.rest;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.previx.platform.extinguisher.application.imports.ImportBatchApplicationService;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/imports")
public class ImportController {
    private static final long MAX_FILE_BYTES = 10L * 1024 * 1024;
    private static final int MAX_ROWS = 10_000;
    private final ImportBatchApplicationService imports;
    private final ObjectMapper json;

    public ImportController(ImportBatchApplicationService imports, ObjectMapper json) { this.imports = imports; this.json = json; }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> invalidImportRequest(IllegalArgumentException error) {
        return ResponseEntity.badRequest().body(Map.of("message", error.getMessage() == null ? "Arquivo ou prévia inválida." : error.getMessage()));
    }

    @PostMapping(path = "/preview", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportBatchApplicationService.Preview preview(
            @RequestPart(value = "customers", required = false) MultipartFile customers,
            @RequestPart(value = "equipment", required = false) MultipartFile equipment,
            @RequestPart(value = "service-orders", required = false) MultipartFile serviceOrders,
            @RequestPart(value = "sales", required = false) MultipartFile sales,
            @RequestParam(value = "mapping", required = false) String mappingJson) throws Exception {
        Map<String, MultipartFile> files = new LinkedHashMap<>();
        if (customers != null) files.put("customers", customers);
        if (equipment != null) files.put("equipment", equipment);
        if (serviceOrders != null) files.put("service-orders", serviceOrders);
        if (sales != null) files.put("sales", sales);
        Map<String, Map<String, String>> mappings = mappingJson == null || mappingJson.isBlank() ? Map.of()
                : json.readValue(mappingJson, new TypeReference<>() {});
        Map<String, List<Map<String, String>>> groups = new LinkedHashMap<>();
        for (String group : List.of("customers", "equipment", "service-orders", "sales")) {
            MultipartFile file = files.get(group);
            if (file == null || file.isEmpty()) continue;
            if (file.getSize() > MAX_FILE_BYTES) throw new IllegalArgumentException("Arquivo excede o limite técnico de 10 MB.");
            String contentType = file.getContentType();
            if (contentType != null && !contentType.equals("application/octet-stream")
                    && groupMimeMismatch(file.getOriginalFilename(), contentType)) {
                throw new IllegalArgumentException("O tipo do arquivo não corresponde à extensão enviada.");
            }
            List<Map<String, String>> parsed = parse(file);
            if (parsed.size() > MAX_ROWS) throw new IllegalArgumentException("Arquivo excede 10.000 linhas.");
            groups.put(group, applyMapping(parsed, mappings.get(group)));
        }
        return imports.preview(groups);
    }

    private static boolean groupMimeMismatch(String filename, String contentType) {
        String name = filename == null ? "" : filename.toLowerCase(Locale.ROOT);
        return name.endsWith(".csv") ? !(contentType.equals("text/csv") || contentType.equals("application/vnd.ms-excel"))
                : name.endsWith(".xlsx") && !contentType.equals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    }

    @PostMapping("/{batchId}/confirm")
    public ImportBatchApplicationService.ImportResult confirm(@PathVariable String batchId) { return imports.confirm(batchId); }

    @GetMapping("/{batchId}/report")
    public ResponseEntity<byte[]> report(@PathVariable String batchId) {
        return ResponseEntity.ok().contentType(MediaType.parseMediaType("text/csv; charset=utf-8"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=previx-import-report.csv")
                .body(imports.errorReport(batchId));
    }

    @GetMapping("/templates/{group}")
    public ResponseEntity<byte[]> template(@PathVariable String group) {
        List<String> columns = switch (group) {
            case "customers" -> List.of("companyName", "document", "contactName", "phone", "email", "address");
            case "equipment" -> List.of("customerDocument", "family", "displayLabel", "locationDescription", "details");
            case "service-orders" -> List.of("customerDocument", "equipmentLabel", "activityType", "type", "scheduledDate", "technician", "notes");
            case "sales" -> List.of("customerDocument", "equipmentType", "quantity", "unitPrice", "saleDate", "notes");
            default -> throw new IllegalArgumentException("Grupo de importação inválido.");
        };
        try (var workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook(); var out = new java.io.ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("Dados"); var header = sheet.createRow(0);
            for (int i = 0; i < columns.size(); i++) { header.createCell(i).setCellValue(columns.get(i)); sheet.autoSizeColumn(i); }
            workbook.write(out);
            return ResponseEntity.ok().contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=previx-" + group + "-template-v1.xlsx")
                    .header("X-Previx-Template-Version", "1")
                    .body(out.toByteArray());
        } catch (java.io.IOException e) { throw new IllegalStateException("Não foi possível gerar o template.", e); }
    }

    private List<Map<String, String>> parse(MultipartFile file) throws Exception {
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (name.endsWith(".csv")) return parseCsv(new String(file.getBytes(), StandardCharsets.UTF_8));
        if (!name.endsWith(".xlsx")) throw new IllegalArgumentException("Envie um arquivo CSV ou XLSX.");
        try (var workbook = WorkbookFactory.create(new ByteArrayInputStream(file.getBytes()))) {
            var sheet = workbook.getSheetAt(0);
            if (sheet.getPhysicalNumberOfRows() == 0) return List.of();
            DataFormatter formatter = new DataFormatter(Locale.ROOT);
            var headerRow = sheet.getRow(sheet.getFirstRowNum());
            List<String> headers = new ArrayList<>();
            for (int c = 0; c < headerRow.getLastCellNum(); c++) headers.add(cell(headerRow.getCell(c), formatter));
            List<Map<String, String>> result = new ArrayList<>();
            for (int r = sheet.getFirstRowNum() + 1; r <= sheet.getLastRowNum(); r++) {
                var row = sheet.getRow(r); if (row == null) continue;
                Map<String, String> values = new LinkedHashMap<>();
                for (int c = 0; c < headers.size(); c++) if (!headers.get(c).isBlank()) values.put(headers.get(c), cell(row.getCell(c), formatter));
                result.add(values);
            }
            return result;
        }
    }
    private static String cell(Cell cell, DataFormatter formatter) {
        if (cell == null) return "";
        if (cell.getCellType() == CellType.FORMULA) throw new IllegalArgumentException("Fórmulas não são aceitas; envie valores calculados.");
        return formatter.formatCellValue(cell).strip();
    }
    private static List<Map<String, String>> parseCsv(String text) {
        List<List<String>> records = new ArrayList<>(); List<String> record = new ArrayList<>(); StringBuilder field = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (quoted && ch == '"' && i + 1 < text.length() && text.charAt(i + 1) == '"') { field.append('"'); i++; }
            else if (ch == '"') quoted = !quoted;
            else if (!quoted && ch == ',') { record.add(field.toString().strip()); field.setLength(0); }
            else if (!quoted && (ch == '\n' || ch == '\r')) { if (ch == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') i++; record.add(field.toString().strip()); records.add(record); record = new ArrayList<>(); field.setLength(0); }
            else field.append(ch);
        }
        if (quoted) throw new IllegalArgumentException("CSV inválido: aspas não fechadas.");
        if (!field.isEmpty() || !record.isEmpty()) { record.add(field.toString().strip()); records.add(record); }
        if (records.isEmpty()) return List.of();
        List<String> headers = records.getFirst(); List<Map<String, String>> rows = new ArrayList<>();
        for (int r = 1; r < records.size(); r++) { Map<String, String> row = new LinkedHashMap<>(); for (int c = 0; c < headers.size(); c++) row.put(headers.get(c), c < records.get(r).size() ? records.get(r).get(c) : ""); rows.add(row); }
        return rows;
    }
    private static List<Map<String, String>> applyMapping(List<Map<String, String>> input, Map<String, String> mapping) {
        if (mapping == null || mapping.isEmpty()) return input;
        List<Map<String, String>> result = new ArrayList<>();
        for (Map<String, String> row : input) { Map<String, String> mapped = new LinkedHashMap<>(); mapping.forEach((canonical, header) -> mapped.put(canonical, row.getOrDefault(header, ""))); result.add(mapped); }
        return result;
    }
}
