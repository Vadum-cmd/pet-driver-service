package com.example.driver_service.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.driver_service.model.DocumentType;
import com.example.driver_service.model.DriverDocument;

@Repository
public interface DriverDocumentRepository extends JpaRepository<DriverDocument, UUID> {
	boolean existsByDriverId(UUID driverId);
	
	Optional<DriverDocument> findByDriverIdAndDocType(UUID driverId, DocumentType docType);
	
	List<DriverDocument> findByDriverId(UUID driverId);
}
