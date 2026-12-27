package com.example.icaro.demo.test.extinguisher.evidence.domain;

public enum EvidenceType {
    PDF("application/pdf", ".pdf"),
    JPEG("image/jpeg", ".jpg"),
    PNG("image/png", ".png");

    private final String mediaType;
    private final String extension;

    EvidenceType(String mediaType, String extension) {
        this.mediaType = mediaType;
        this.extension = extension;
    }

    public String mediaType() { return mediaType; }
    public String extension() { return extension; }

    public static EvidenceType detect(byte[] bytes) {
        if (bytes == null || bytes.length < 3) throw new InvalidEvidenceException("O arquivo está vazio ou inválido.");
        if (bytes.length >= 5 && bytes[0] == '%' && bytes[1] == 'P' && bytes[2] == 'D'
                && bytes[3] == 'F' && bytes[4] == '-' && hasAsciiInLast(bytes, "%%EOF", 1024)) return PDF;
        if (bytes.length >= 8 && (bytes[0] & 0xff) == 0x89 && bytes[1] == 'P' && bytes[2] == 'N'
                && bytes[3] == 'G' && bytes[4] == 0x0d && bytes[5] == 0x0a
                && bytes[6] == 0x1a && bytes[7] == 0x0a && hasAsciiAt(bytes, bytes.length - 8, "IEND")) return PNG;
        if ((bytes[0] & 0xff) == 0xff && (bytes[1] & 0xff) == 0xd8 && (bytes[2] & 0xff) == 0xff
                && bytes.length >= 4 && (bytes[bytes.length - 2] & 0xff) == 0xff
                && (bytes[bytes.length - 1] & 0xff) == 0xd9) return JPEG;
        throw new InvalidEvidenceException("Formato não permitido. Envie PDF, JPEG ou PNG.");
    }

    private static boolean hasAsciiInLast(byte[] bytes, String marker, int range) {
        int start = Math.max(0, bytes.length - range);
        for (int i = start; i <= bytes.length - marker.length(); i++) {
            if (hasAsciiAt(bytes, i, marker)) return true;
        }
        return false;
    }

    private static boolean hasAsciiAt(byte[] bytes, int start, String marker) {
        if (start < 0 || start + marker.length() > bytes.length) return false;
        for (int i = 0; i < marker.length(); i++) if (bytes[start + i] != marker.charAt(i)) return false;
        return true;
    }
}
