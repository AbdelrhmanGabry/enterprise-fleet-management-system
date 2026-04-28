package com.fleet.controller;

import com.fleet.dto.*;
import com.fleet.entity.*;
import com.fleet.repository.FuelRecordRepository;
import com.fleet.service.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/fuel")
@RequiredArgsConstructor
@Tag(name = "Fuel", description = "Fuel record management")
public class FuelController {

    private final FuelRecordRepository fuelRecordRepository;
    private final VehicleService vehicleService;
    private final DriverService driverService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<FuelRecordDto>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("refueledAt").descending());
        return ResponseEntity.ok(ApiResponse.success(
                fuelRecordRepository.findAll(pageable).map(this::toDto)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FuelRecordDto>> createRecord(@RequestBody CreateFuelRequest req) {
        Vehicle vehicle = vehicleService.findById(req.getVehicleId());
        FuelRecord record = FuelRecord.builder()
                .vehicle(vehicle)
                .fuelType(req.getFuelType())
                .quantity(req.getQuantity())
                .unitPrice(req.getUnitPrice())
                .totalCost(req.getQuantity().multiply(req.getUnitPrice()))
                .odometer(req.getOdometer())
                .stationName(req.getStationName())
                .stationLocation(req.getStationLocation())
                .receiptNumber(req.getReceiptNumber())
                .notes(req.getNotes())
                .build();

        // Update vehicle fuel level
        if (req.getCurrentFuelLevel() != null) {
            vehicle.setCurrentFuel(req.getCurrentFuelLevel());
            vehicleService.saveVehicle(vehicle);
        }

        record = fuelRecordRepository.save(record);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Fuel record added", toDto(record)));
    }

    private FuelRecordDto toDto(FuelRecord f) {
        return FuelRecordDto.builder()
                .id(f.getId())
                .vehicleId(f.getVehicle().getId())
                .vehiclePlate(f.getVehicle().getPlateNumber())
                .driverId(f.getDriver() != null ? f.getDriver().getId() : null)
                .fuelType(f.getFuelType())
                .quantity(f.getQuantity())
                .unitPrice(f.getUnitPrice())
                .totalCost(f.getTotalCost())
                .odometer(f.getOdometer())
                .stationName(f.getStationName())
                .refueledAt(f.getRefueledAt())
                .createdAt(f.getCreatedAt())
                .build();
    }
}
