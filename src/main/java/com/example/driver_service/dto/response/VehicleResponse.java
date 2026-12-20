package com.example.driver_service.dto.response;

import java.util.UUID;

import com.example.driver_service.model.CarClass;

public record VehicleResponse(
	UUID id,
	String brand,
	String model,
	String color,
	String plateNumber,
	CarClass carClass
) {}
