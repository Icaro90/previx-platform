package com.example.icaro.demo.test.extinguisher.evidence.adapter.in.rest;

import com.example.icaro.demo.test.extinguisher.evidence.application.EvidenceApplicationService;
import com.example.icaro.demo.test.extinguisher.evidence.domain.EvidenceMetadata;
import com.example.icaro.demo.test.extinguisher.evidence.domain.EvidenceStorageUnavailableException;
import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/service-orders/{orderId}/items/{itemId}/evidences")
public class ServiceOrderEvidenceController {
    private final EvidenceApplicationService evidence;

    public ServiceOrderEvidenceController(EvidenceApplicationService evidence) {
        this.evidence = evidence;
    }

    @GetMapping("/capability")
    public EvidenceCapability capability(@PathVariable Long orderId, @PathVariable Long itemId) {
        EvidenceApplicationService.Capability capability = evidence.capability(orderId, itemId);
        return new EvidenceCapability(capability.uploadAvailable(), capability.message());
    }

    @GetMapping
    public List<EvidenceView> list(@PathVariable Long orderId, @PathVariable Long itemId) {
        return evidence.list(orderId, itemId).stream().map(EvidenceView::from).toList();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EvidenceView> upload(@PathVariable Long orderId, @PathVariable Long itemId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description) throws java.io.IOException {
        if (!evidence.capability(orderId, itemId).uploadAvailable()) {
            throw new EvidenceStorageUnavailableException();
        }
        EvidenceMetadata created = evidence.upload(orderId, itemId, file.getOriginalFilename(), description, file.getBytes());
        return ResponseEntity.status(HttpStatus.CREATED).body(EvidenceView.from(created));
    }

    @GetMapping("/{evidenceId}/content")
    public ResponseEntity<byte[]> download(@PathVariable Long orderId, @PathVariable Long itemId,
                                           @PathVariable Long evidenceId) {
        EvidenceApplicationService.Download download = evidence.download(orderId, itemId, evidenceId);
        EvidenceMetadata metadata = download.metadata();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(metadata.type().mediaType()))
                .contentLength(metadata.size())
                .header("Content-Disposition", ContentDisposition.attachment()
                        .filename(metadata.originalFileName()).build().toString())
                .body(download.content());
    }

    public record EvidenceCapability(boolean uploadAvailable, String message) {}
    public record EvidenceView(Long id, Long itemId, String author, java.time.Instant createdAt,
                               String description, String type, long size, String originalFileName) {
        static EvidenceView from(EvidenceMetadata metadata) {
            return new EvidenceView(metadata.id(), metadata.itemId(), metadata.author(), metadata.createdAt(),
                    metadata.description(), metadata.type().name(), metadata.size(), metadata.originalFileName());
        }
    }
}
