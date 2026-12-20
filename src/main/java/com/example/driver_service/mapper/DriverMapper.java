package com.example.driver_service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.driver_service.dto.request.RegisterDriverRequest;
import com.example.driver_service.dto.response.AvailableDriverResponse;
import com.example.driver_service.dto.response.DriverResponse;
import com.example.driver_service.model.Driver;

@Mapper(componentModel = "spring", uses = VehicleMapper.class)
public abstract class DriverMapper {
	@Autowired
    protected PasswordEncoder passwordEncoder;
	
	public abstract DriverResponse toDriverResponse(Driver driver);
	
	public abstract AvailableDriverResponse toAvailableDriverResponse(Driver driver);
	
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "rating", ignore = true)
	@Mapping(target = "isOnline", ignore = true)
    @Mapping(target = "currentLat", ignore = true)
    @Mapping(target = "currentLng", ignore = true)
    @Mapping(target = "verificationStatus", ignore = true)
	@Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "vehicle", ignore = true)
    @Mapping(target = "driverDocuments", ignore = true)
    @Mapping(target = "passwordHash", expression = "java(passwordEncoder.encode(request.password()))")
	public abstract Driver toDriver(RegisterDriverRequest request);
}
