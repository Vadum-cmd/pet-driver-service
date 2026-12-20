package com.example.driver_service.dto.request;

import com.example.driver_service.model.DocumentType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DriverDocumentRequest(
	@NotNull(message = "Document type is required")
	DocumentType docType,
	
	@NotBlank(message = "Document URL is required")
	String documentUrl
) {}
