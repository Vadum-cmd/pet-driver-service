package com.example.driver_service.service;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.driver_service.dto.request.DriverDocumentRequest;
import com.example.driver_service.dto.request.RegisterDriverRequest;
import com.example.driver_service.dto.request.UpdateDriverStatusRequest;
import com.example.driver_service.dto.request.UpdateLocationRequest;
import com.example.driver_service.dto.request.VehicleRequest;
import com.example.driver_service.dto.response.AvailableDriverResponse;
import com.example.driver_service.dto.response.DriverDocumentResponse;
import com.example.driver_service.dto.response.DriverResponse;
import com.example.driver_service.dto.response.VehicleResponse;
import com.example.driver_service.exception.ConflictException;
import com.example.driver_service.exception.ForbiddenException;
import com.example.driver_service.exception.ResourceNotFoundException;
import com.example.driver_service.mapper.DriverDocumentMapper;
import com.example.driver_service.mapper.DriverMapper;
import com.example.driver_service.mapper.VehicleMapper;
import com.example.driver_service.model.CarClass;
import com.example.driver_service.model.DocumentStatus;
import com.example.driver_service.model.Driver;
import com.example.driver_service.model.DriverDocument;
import com.example.driver_service.model.Vehicle;
import com.example.driver_service.model.VerificationStatus;
import com.example.driver_service.repository.DriverDocumentRepository;
import com.example.driver_service.repository.DriverRepository;
import com.example.driver_service.repository.VehicleRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class DriverService {
	private final DriverRepository driverRepository;
	private final DriverDocumentRepository driverDocumentRepository;
	private final VehicleRepository vehicleRepository;
	
	private final DriverMapper driverMapper;
	private final DriverDocumentMapper driverDocumentMapper;
	private final VehicleMapper vehicleMapper;
	
	@Transactional
	public DriverResponse registerDriver(RegisterDriverRequest request) {
		if (driverRepository.existsByEmail(request.email())) {
			log.warn("Driver registration rejected: email is already in use");
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already in use");
		}
		if (driverRepository.existsByPhone(request.phone())) {
			log.warn("Driver registration rejected: phone number is already in use");
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number is already in use");
		}
		
		Driver driver = driverMapper.toDriver(request);
		
		Driver savedDriver = driverRepository.save(driver);
		log.info("Registered new driver with id={}", savedDriver.getId());
		return driverMapper.toDriverResponse(savedDriver);
	}
	
	@Transactional(readOnly = true)
	public DriverResponse getDriverById(UUID id) {
		log.debug("Fetching driver with id={}", id);
		Driver driver = driverRepository.getById(id);
		return driverMapper.toDriverResponse(driver);
	}
	
	@Transactional
	public VehicleResponse addOrUpdateVehicle(UUID driverId, VehicleRequest request) {
		Driver driver = driverRepository.findById(driverId)
			.orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + driverId));

		Vehicle vehicle = vehicleRepository.findByDriverId(driverId)
			.map(existing -> {
				if (!existing.getPlateNumber().equals(request.plateNumber()) && vehicleRepository.existsByPlateNumber(request.plateNumber())) {
					log.warn("Vehicle update rejected for driver id={}: plate number {} already in use", driverId, request.plateNumber());
					throw new ConflictException("Plate number already in use: " + request.plateNumber());
		        }
				vehicleMapper.updateVehicleFromRequest(request, existing);
				log.info("Updated vehicle id={} for driver id={}", existing.getId(), driverId);
				return existing;
			})
			.orElseGet(() -> {
				if (vehicleRepository.existsByPlateNumber(request.plateNumber())) {
					log.warn("Vehicle creation rejected for driver id={}: plate number {} already in use", driverId, request.plateNumber());
					throw new ConflictException("Plate number already in use: " + request.plateNumber());
				}
				Vehicle newVehicle = vehicleMapper.toVehicle(request);
				newVehicle.setDriver(driver);
				return newVehicle;
			});

		boolean isNew = vehicle.getId() == null;
		Vehicle savedVehicle = vehicleRepository.save(vehicle);
		driver.setVehicle(savedVehicle);
		
		if (isNew) {
			log.info("Added vehicle id={} for driver id={}", savedVehicle.getId(), driverId);
		}

		return vehicleMapper.toVehicleResponse(savedVehicle);
	}
	
	@Transactional
	public DriverDocumentResponse uploadDocument(UUID driverId, DriverDocumentRequest request) {
		Driver driver = findDriverOrThrow(driverId);

		DriverDocument document = driverDocumentRepository
			.findByDriverIdAndDocType(driverId, request.docType())
			.map(existing -> {
				existing.setDocumentUrl(request.documentUrl());
				existing.setStatus(DocumentStatus.PENDING);
				log.info("Updated document id={} (type={}) for driver id={}", existing.getId(), request.docType(), driverId);
				return existing;
			})
			.orElseGet(() -> {
				DriverDocument newDoc = driverDocumentMapper.toDocument(request);
				newDoc.setDriver(driver);
				return newDoc;
			});

		boolean isNew = document.getId() == null;
		DriverDocument savedDocument = driverDocumentRepository.save(document);
		
		if (isNew) {
			log.info("Uploaded document id={} (type={}) for driver id={}", savedDocument.getId(), request.docType(), driverId);
		}
		
		return driverDocumentMapper.toDocumentResponse(savedDocument);
	}
	
	@Transactional
	public DriverResponse verifyDriver(UUID driverId) {
		Driver driver = findDriverOrThrow(driverId);
		driver.setVerificationStatus(VerificationStatus.VERIFIED);
		log.info("Driver id={} verified", driverId);
		return driverMapper.toDriverResponse(driverRepository.save(driver));
	}
	
	@Transactional
	public DriverResponse updateDriverStatus(UUID driverId, UpdateDriverStatusRequest request) {
		Driver driver = findDriverOrThrow(driverId);

		if (Boolean.TRUE.equals(request.isOnline())) {
			if (driver.getVerificationStatus() != VerificationStatus.VERIFIED) {
				log.warn("Driver id={} attempted to go online without verification", driverId);
				throw new ForbiddenException("Driver must be verified before going online");
			}
			if (driver.getVehicle() == null) {
				log.warn("Driver id={} attempted to go online without a vehicle", driverId);
				throw new ConflictException("Driver must have a vehicle registered before going online");
			}
		}

		driver.setIsOnline(request.isOnline());
		log.info("Driver id={} status updated to isOnline={}", driverId, request.isOnline());
		return driverMapper.toDriverResponse(driverRepository.save(driver));
	}
	
	@Transactional
	public DriverResponse updateLocation(UUID driverId, UpdateLocationRequest request) {
		Driver driver = findDriverOrThrow(driverId);
		driver.setCurrentLat(request.lat());
		driver.setCurrentLng(request.lng());
		log.debug("Updated location for driver id={} to lat={}, lng={}", driverId, request.lat(), request.lng());
		return driverMapper.toDriverResponse(driverRepository.save(driver));
	}
	
	@Transactional(readOnly = true)
	public List<AvailableDriverResponse> getAvailableDrivers(CarClass carClass) {
		log.debug("Fetching available drivers for carClass={}", carClass);
		return driverRepository
			.findByIsOnlineTrueAndVerificationStatusAndVehicleCarClass(VerificationStatus.VERIFIED, carClass)
			.stream()
			.map(driverMapper::toAvailableDriverResponse)
			.toList();
	}

	private Driver findDriverOrThrow(UUID driverId) {
		return driverRepository.findById(driverId)
			.orElseThrow(() -> {
				log.warn("Driver not found with id={}", driverId);
				return new ResourceNotFoundException("Driver not found with id: " + driverId);
			});
	}
}
