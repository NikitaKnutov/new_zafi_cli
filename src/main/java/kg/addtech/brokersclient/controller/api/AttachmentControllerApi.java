package kg.addtech.brokersclient.controller.api;

import kg.addtech.brokersclient.dto.AttachmentDto;
import kg.addtech.brokersclient.service.AttachmentService;
import kg.addtech.brokersclient.storage.StorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/attachment")
public class AttachmentControllerApi {
    private final static Logger LOGGER = LoggerFactory.getLogger(AttachmentControllerApi.class);

    private final StorageService storageService;
    private final AttachmentService attachmentService;

    public AttachmentControllerApi(StorageService storageService, AttachmentService attachmentService) {
        this.storageService = storageService;
        this.attachmentService = attachmentService;
    }

    @GetMapping("/img/{attachmentId}/{uid}")
    public ResponseEntity<InputStreamResource> getImage(
            @PathVariable Long attachmentId,
            @PathVariable String uid
    ) {
        // EntityNotFoundException from findById is translated to 404 by ExceptionAdvice.
        AttachmentDto attachment = attachmentService.findById(attachmentId);
        if (!attachment.getUid().equals(uid)) {
            // UID path-segment mismatch is treated as "not found" rather than
            // "bad request": the URL shape is a verification token, and a mismatch
            // means the resource at this path doesn't exist. We also don't want to
            // leak that the id exists with a different uid.
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        try {
            InputStreamResource inputStreamResource = new InputStreamResource(
                    this.storageService.loadAsResource(attachment.getUid()).getInputStream()
            );
            return new ResponseEntity<>(inputStreamResource, HttpStatus.OK);
        } catch (IOException e) {
            // Previously this logged the error and fell through to return 200 with a
            // null body, which the client would then fail to parse.
            LOGGER.error("Failed to load attachment {}", attachment.getUid(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @GetMapping("/{uid}")
    public ResponseEntity<Resource> getFile(@PathVariable String uid) {
        AttachmentDto attachment = attachmentService.findByUid(uid);
        String fileFormat = "";
        try {
            fileFormat = attachment.getOriginalFilename().substring(attachment.getOriginalFilename().lastIndexOf('.'));
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
        String downloadName = LocalDateTime.now() + fileFormat;
        ContentDisposition contentDisposition = ContentDisposition.attachment()
                .filename(downloadName, StandardCharsets.UTF_8)
                .build();

        Resource resource = this.storageService.loadAsResource(uid);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                .body(resource);
    }
}
