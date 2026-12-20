package com.example.driver_service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.example.driver_service.dto.request.VehicleRequest;
import com.example.driver_service.dto.response.VehicleResponse;
import com.example.driver_service.model.Vehicle;

@Mapper(componentModel = "spring")
public interface VehicleMapper {
	VehicleResponse toVehicleResponse(Vehicle vehicle);
	
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "driver", ignore = true)
	Vehicle toVehicle(VehicleRequest request);
	
	@Mapping(target = "id", ignore = true)
	@Mapping(target = "driver", ignore = true)
	void updateVehicleFromRequest(VehicleRequest request, @MappingTarget Vehicle vehicle);
}
