package com.example.driver_service.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record AvailableDriverResponse(
	UUID id,
	String email,
	String firstName,
	BigDecimal rating,
	BigDecimal currentLat,
	BigDecimal currentLng,
	VehicleResponse vehicle
) {}
