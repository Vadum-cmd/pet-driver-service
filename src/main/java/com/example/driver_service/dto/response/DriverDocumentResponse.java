package com.example.driver_service.dto.response;

import java.util.UUID;

import com.example.driver_service.model.DocumentStatus;
import com.example.driver_service.model.DocumentType;

public record DriverDocumentResponse(
	UUID id,
	DocumentType docType,
	String documentUrl,
	DocumentStatus status
) {}
