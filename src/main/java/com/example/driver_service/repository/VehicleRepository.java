package com.example.driver_service.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.driver_service.model.Vehicle;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, UUID> {
	boolean existsByPlateNumber(String plateNumber);
	
	Optional<Vehicle> findByDriverId(UUID driverId);
}
