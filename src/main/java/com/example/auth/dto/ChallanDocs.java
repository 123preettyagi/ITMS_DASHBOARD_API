package com.example.auth.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ChallanDocs(String challanNo, String stateCode, String docPurpose, String docCode) 
{
	
	
}