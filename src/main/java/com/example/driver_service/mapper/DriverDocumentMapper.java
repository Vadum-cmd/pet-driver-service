package com.example.driver_service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.example.driver_service.dto.request.DriverDocumentRequest;
import com.example.driver_service.dto.response.DriverDocumentResponse;
import com.example.driver_service.model.DriverDocument;

@Mapper(componentModel = "spring")
public interface DriverDocumentMapper {
	DriverDocumentResponse toDocumentResponse(DriverDocument document);
	
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "driver", ignore = true)
	@Mapping(target = "status", ignore = true)
	DriverDocument toDocument(DriverDocumentRequest request);
}
