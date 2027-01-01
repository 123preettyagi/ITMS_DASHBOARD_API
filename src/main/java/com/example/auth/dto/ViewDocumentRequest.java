package com.example.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ViewDocumentRequest(@JsonProperty("challanDocs") ChallanDocs challanDocs) 
{
	
}