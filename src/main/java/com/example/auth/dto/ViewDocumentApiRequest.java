package com.example.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record ViewDocumentApiRequest(
        @NotBlank(message = "challanNo is required") String challanNo,
        @NotBlank(message = "stateCode is required") String stateCode,
        @NotBlank(message = "docPurpose is required") String docPurpose,
        @NotBlank(message = "docCode is required") String docCode) {
}
	