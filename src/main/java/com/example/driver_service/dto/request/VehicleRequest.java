package com.example.driver_service.dto.request;

import com.example.driver_service.model.CarClass;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VehicleRequest(
	@NotBlank(message = "Brand is required")
    String brand,

	@NotBlank(message = "Model is required")
	String model,

	@NotBlank(message = "Color is required")
	String color,
		
	@NotBlank(message = "Plate number is required")
	String plateNumber,
	
	@NotNull(message = "Car class is required")
	CarClass carClass
) {}
