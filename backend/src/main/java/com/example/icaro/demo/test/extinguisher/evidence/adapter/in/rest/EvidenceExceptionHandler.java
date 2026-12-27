package com.example.icaro.demo.test.extinguisher.evidence.adapter.in.rest;

import com.example.icaro.demo.test.extinguisher.evidence.domain.EvidenceNotFoundException;
import com.example.icaro.demo.test.extinguisher.evidence.domain.EvidenceStorageUnavailableException;
import com.example.icaro.demo.test.extinguisher.evidence.domain.InvalidEvidenceException;
import java.util.Map;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = ServiceOrderEvidenceController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class EvidenceExceptionHandler {
    @ExceptionHandler(EvidenceStorageUnavailableException.class)
    public ResponseEntity<Map<String, String>> storageUnavailable() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("code", "EVIDENCE_STORAGE_UNAVAILABLE",
                        "message", "Armazenamento de anexos ainda não configurado."));
    }

    @ExceptionHandler(EvidenceNotFoundException.class)
    public ResponseEntity<Map<String, String>> notFound() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Evidência não encontrada."));
    }

    @ExceptionHandler(InvalidEvidenceException.class)
    public ResponseEntity<Map<String, String>> invalidEvidence(InvalidEvidenceException exception) {
        return ResponseEntity.badRequest().body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, String>> fileTooLarge() {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(Map.of("code", "EVIDENCE_TOO_LARGE", "message", "O arquivo excede o limite permitido."));
    }
}
