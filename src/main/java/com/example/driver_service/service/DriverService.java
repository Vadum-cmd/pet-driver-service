package com.example.driver_service.service;

import org.springframework.stereotype.Service;

import com.example.driver_service.mapper.DriverDocumentMapper;
import com.example.driver_service.mapper.DriverMapper;
import com.example.driver_service.mapper.VehicleMapper;
import com.example.driver_service.repository.DriverDocumentRepository;
import com.example.driver_service.repository.DriverRepository;
import com.example.driver_service.repository.VehicleRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DriverService {
	private final DriverRepository driverRepository;
	private final DriverDocumentRepository driverDocumentRepository;
	private final VehicleRepository vehicleRepository;
	
	private final DriverMapper driverMapper;
	private final DriverDocumentMapper driverDocumentMapper;
	private final VehicleMapper vehicleMapper;
	
	
}
