package com.example.driver_service.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.driver_service.dto.request.DriverDocumentRequest;
import com.example.driver_service.dto.request.RegisterDriverRequest;
import com.example.driver_service.dto.request.UpdateDriverStatusRequest;
import com.example.driver_service.dto.request.UpdateLocationRequest;
import com.example.driver_service.dto.request.VehicleRequest;
import com.example.driver_service.dto.response.AvailableDriverResponse;
import com.example.driver_service.dto.response.DriverDocumentResponse;
import com.example.driver_service.dto.response.DriverResponse;
import com.example.driver_service.dto.response.VehicleResponse;
import com.example.driver_service.model.CarClass;
import com.example.driver_service.service.DriverService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/drivers")
@RequiredArgsConstructor
public class DriverController {
	private final DriverService driverService;

	@Operation(summary = "Register a new driver", description = "Creates a new driver profile with PENDING verification status.")
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "Driver registered successfully"),
		@ApiResponse(responseCode = "400", description = "Validation failed"),
		@ApiResponse(responseCode = "409", description = "Email, phone, or license number already in use")
	})
	@PostMapping
	public ResponseEntity<DriverResponse> registerDriver(@Valid @RequestBody RegisterDriverRequest request) {
		log.info("POST /api/drivers");
		DriverResponse response = driverService.registerDriver(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@Operation(summary = "Get driver by ID", description = "Retrieves a driver's profile including vehicle details if registered.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Driver found"),
		@ApiResponse(responseCode = "404", description = "Driver not found")
	})
	@GetMapping("/{id}")
	public ResponseEntity<DriverResponse> getDriverById(@PathVariable("id") UUID id) {
		log.info("GET /api/drivers/{}", id);
		return ResponseEntity.ok(driverService.getDriverById(id));
	}

	
	@Operation(summary = "Add or update driver's vehicle", description = "Registers a vehicle for the driver or updates the existing one.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Vehicle added or updated successfully"),
		@ApiResponse(responseCode = "400", description = "Validation failed"),
		@ApiResponse(responseCode = "404", description = "Driver not found"),
		@ApiResponse(responseCode = "409", description = "Plate number already in use")
	})
	@PutMapping("/{driverId}/vehicle")
	public ResponseEntity<VehicleResponse> addOrUpdateVehicle(@PathVariable("driverId") UUID driverId, @Valid @RequestBody VehicleRequest request) {
		log.info("PUT /api/drivers/{}/vehicle", driverId);
		return ResponseEntity.ok(driverService.addOrUpdateVehicle(driverId, request));
	}

	@Operation(summary = "Upload a driver document", description = "Uploads or replaces a driver document and sets its status to PENDING.")
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "Document uploaded successfully"),
		@ApiResponse(responseCode = "400", description = "Validation failed"),
		@ApiResponse(responseCode = "404", description = "Driver not found")
	})
	@PostMapping("/{driverId}/documents")
	public ResponseEntity<DriverDocumentResponse> uploadDocument(@PathVariable("driverId") UUID driverId, @Valid @RequestBody DriverDocumentRequest request) {
		log.info("POST /api/drivers/{}/documents", driverId);
		DriverDocumentResponse response = driverService.uploadDocument(driverId, request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@Operation(summary = "Verify a driver", description = "Updates the driver's verification status to VERIFIED.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Driver verified successfully"),
		@ApiResponse(responseCode = "404", description = "Driver not found")
	})
	@PatchMapping("/{driverId}/verify")
	public ResponseEntity<DriverResponse> verifyDriver(@PathVariable("driverId") UUID driverId) {
		log.info("PATCH /api/drivers/{}/verify", driverId);
		return ResponseEntity.ok(driverService.verifyDriver(driverId));
	}

	@Operation(summary = "Update driver online status", description = "Sets the driver online or offline. Driver must be verified and have a vehicle to go online.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Driver status updated successfully"),
		@ApiResponse(responseCode = "400", description = "Validation failed"),
		@ApiResponse(responseCode = "403", description = "Driver is not verified"),
		@ApiResponse(responseCode = "404", description = "Driver not found"),
		@ApiResponse(responseCode = "409", description = "Driver must have a vehicle registered before going online")
	})
	@PatchMapping("/{driverId}/status")
	public ResponseEntity<DriverResponse> updateDriverStatus(@PathVariable("driverId") UUID driverId, @Valid @RequestBody UpdateDriverStatusRequest request) {
		log.info("PATCH /api/drivers/{}/status", driverId);
		return ResponseEntity.ok(driverService.updateDriverStatus(driverId, request));
	}

	@Operation(summary = "Update driver location", description = "Updates the driver's current latitude and longitude.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Driver location updated successfully"),
		@ApiResponse(responseCode = "400", description = "Validation failed"),
		@ApiResponse(responseCode = "404", description = "Driver not found")
	})
	@PatchMapping("/{driverId}/location")
	public ResponseEntity<DriverResponse> updateLocation(@PathVariable("driverId") UUID driverId, @Valid @RequestBody UpdateLocationRequest request) {
		log.info("PATCH /api/drivers/{}/location", driverId);
		return ResponseEntity.ok(driverService.updateLocation(driverId, request));
	}

	@Operation(summary = "Get available drivers", description = "Returns all online and verified drivers matching the requested car class.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "List of available drivers retrieved successfully"),
		@ApiResponse(responseCode = "400", description = "Invalid car class parameter")
	})
	@GetMapping("/available")
	public ResponseEntity<List<AvailableDriverResponse>> getAvailableDrivers(@RequestParam CarClass carClass) {
		log.info("GET /api/drivers/available");
		return ResponseEntity.ok(driverService.getAvailableDrivers(carClass));
	}
}
