package com.example.driver_service.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import com.example.driver_service.model.VerificationStatus;

public record DriverResponse(
	UUID id,
	String email,
	String firstName,
	String lastName,
	String phone,
	String licenseNumber,
	BigDecimal rating,
	Boolean isOnline,
	BigDecimal currentLat,
	BigDecimal currentLng,
	VerificationStatus verificationStatus,
	VehicleResponse vehicle,
	OffsetDateTime createdAt,
	OffsetDateTime updatedAt
) {}
