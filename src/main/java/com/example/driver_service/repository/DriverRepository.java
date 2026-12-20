package com.example.driver_service.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.driver_service.model.CarClass;
import com.example.driver_service.model.Driver;
import com.example.driver_service.model.VerificationStatus;

@Repository
public interface DriverRepository extends JpaRepository<Driver, UUID> {
	boolean existsByEmail(String email);

	boolean existsByPhone(String phone);

	boolean existsByLicenseNumber(String licenseNumber);
	
	Optional<Driver> findById(UUID id);
	
	List<Driver> findByIsOnlineTrueAndVerificationStatusAndVehicleCarClass(VerificationStatus verificationStatus, CarClass carClass);
}
