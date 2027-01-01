package com.example.auth.controller;

import java.nio.charset.StandardCharsets;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.auth.dto.ViewDocumentApiRequest;
import com.example.auth.dto.ViewDocumentResponse;
import com.example.auth.service.ParivahanDocumentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/itms/documents")
public class ItmsDocumentController
{

    private final ParivahanDocumentService documentService;

    public ItmsDocumentController(ParivahanDocumentService documentService) {
        this.documentService = documentService;
    }

    /** Returns the Parivahan view-document JSON (fileContent as Base64). */
    @PostMapping("/view")
    public ResponseEntity<ViewDocumentResponse> view(@Valid @RequestBody ViewDocumentApiRequest request) 
    {

        System.out.println("========== DOCUMENT API HIT ==========");
        System.out.println("Document view controller executed");
        return ResponseEntity.ok(documentService.viewDocument(request));
    }

    /** Returns the decoded file as a binary download (application/pdf etc.). */
    @PostMapping("/view/download")
    public ResponseEntity<byte[]> download(@Valid @RequestBody ViewDocumentApiRequest request) {
        ViewDocumentResponse resp = documentService.viewDocument(request);
        byte[] file = documentService.decodeFileContent(resp.fileContent());

        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        if (resp.mimeType() != null && !resp.mimeType().isBlank()) {
            try {
                mediaType = MediaType.parseMediaType(resp.mimeType());
            } catch (Exception ignored) {
                // keep octet-stream
            }
        }

        String baseName = (resp.fileName() == null || resp.fileName().isBlank()) ? "document" : resp.fileName();
        String ext = (resp.fileExt() == null || resp.fileExt().isBlank()) ? "pdf" : resp.fileExt();
        String fileName = baseName.contains(".") ? baseName : baseName + "." + ext;

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(fileName, StandardCharsets.UTF_8).build().toString())
                .body(file);
    }
    
}