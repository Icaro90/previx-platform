package com.example.icaro.demo.test.extinguisher.domain;

import java.util.Locale;
import java.util.regex.Pattern;

/** Canonicalizes and validates optional customer contact identifiers without framework dependencies. */
public final class CustomerContact {
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+$");

    private CustomerContact() {}

    public static String cnpj(String input) {
        String value = optional(input);
        if (value == null) return null;
        String canonical = value.toUpperCase(Locale.ROOT).replaceAll("[./\\-\\s]", "");
        if (!canonical.matches("[A-Z0-9]{12}[0-9]{2}") || canonical.chars().allMatch(c -> c == canonical.charAt(0))) {
            throw new InvalidOperationException("CNPJ inválido.");
        }
        int first = checkDigit(canonical.substring(0, 12));
        int second = checkDigit(canonical.substring(0, 12) + first);
        if (canonical.charAt(12) - '0' != first || canonical.charAt(13) - '0' != second) {
            throw new InvalidOperationException("CNPJ inválido.");
        }
        return canonical;
    }

    public static String phone(String input) {
        String value = optional(input);
        if (value == null) return null;
        String canonical = value.replaceAll("[()\\-\\s]", "");
        if (!canonical.matches("[0-9]{10,11}")) throw new InvalidOperationException("Telefone deve conter DDD e 8 ou 9 dígitos.");
        return canonical;
    }

    public static String email(String input) {
        String value = optional(input);
        if (value == null) return null;
        String canonical = value.toLowerCase(Locale.ROOT);
        if (canonical.length() > 180 || !EMAIL.matcher(canonical).matches()) {
            throw new InvalidOperationException("E-mail inválido.");
        }
        return canonical;
    }

    private static String optional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static int checkDigit(String body) {
        int sum = 0;
        int weight = 2;
        for (int i = body.length() - 1; i >= 0; i--) {
            sum += (body.charAt(i) - 48) * weight;
            weight = weight == 9 ? 2 : weight + 1;
        }
        int remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }
}
