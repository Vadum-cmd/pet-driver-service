package com.example.driver_service.dto.request;

import jakarta.validation.constraints.NotNull;

public record UpdateDriverStatusRequest(
	@NotNull(message = "Online status is required")
	Boolean isOnline
) {}
