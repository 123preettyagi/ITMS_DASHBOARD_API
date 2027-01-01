package com.example.auth.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ViewDocumentResponse(
        String statusCode,
        String statusDesc,
        String fileContent,
        String fileName,
        String fileExt,
        String mimeType,
        String docPurpose) 
{
	
}