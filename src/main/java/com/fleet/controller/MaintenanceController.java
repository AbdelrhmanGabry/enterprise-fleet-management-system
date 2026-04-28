package com.fleet.controller;

import com.fleet.dto.*;
import com.fleet.entity.*;
import com.fleet.enums.MaintenanceType;
import com.fleet.repository.MaintenanceRecordRepository;
import com.fleet.service.VehicleService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/maintenance")
@RequiredArgsConstructor
@Tag(name = "Maintenance", description = "Maintenance record management")
public class MaintenanceController {

    private final MaintenanceRecordRepository maintenanceRepository;
    private final VehicleService vehicleService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<MaintenanceRecordDto>>> getAllMaintenance(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<MaintenanceRecordDto> result = maintenanceRepository.findAll(pageable).map(this::toDto);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/vehicle/{vehicleId}")
    public ResponseEntity<ApiResponse<Page<MaintenanceRecordDto>>> getByVehicle(
            @PathVariable Long vehicleId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("performedDate").descending());
        return ResponseEntity.ok(ApiResponse.success(
                maintenanceRepository.findByVehicleId(vehicleId, pageable).map(this::toDto)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<MaintenanceRecordDto>> createRecord(@RequestBody CreateMaintenanceRequest req) {
        Vehicle vehicle = vehicleService.findById(req.getVehicleId());
        MaintenanceRecord record = MaintenanceRecord.builder()
                .vehicle(vehicle)
                .maintenanceType(req.getMaintenanceType())
                .description(req.getDescription())
                .performedBy(req.getPerformedBy())
                .vendor(req.getVendor())
                .cost(req.getCost())
                .odometerAtService(req.getOdometerAtService())
                .partsReplaced(req.getPartsReplaced())
                .performedDate(req.getPerformedDate() != null ? req.getPerformedDate() : LocalDate.now())
                .nextDueDate(req.getNextDueDate())
                .status("COMPLETED")
                .notes(req.getNotes())
                .build();

        // Update vehicle maintenance dates
        vehicle.setLastMaintenance(record.getPerformedDate());
        vehicle.setNextMaintenanceDue(req.getNextDueDate());
        if (vehicle.getStatus() == com.fleet.enums.VehicleStatus.MAINTENANCE) {
            vehicle.setStatus(com.fleet.enums.VehicleStatus.AVAILABLE);
        }
        vehicleService.saveVehicle(vehicle);

        record = maintenanceRepository.save(record);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Maintenance record created", toDto(record)));
    }

    private MaintenanceRecordDto toDto(MaintenanceRecord m) {
        return MaintenanceRecordDto.builder()
                .id(m.getId())
                .vehicleId(m.getVehicle().getId())
                .vehiclePlate(m.getVehicle().getPlateNumber())
                .maintenanceType(m.getMaintenanceType())
                .description(m.getDescription())
                .performedBy(m.getPerformedBy())
                .vendor(m.getVendor())
                .cost(m.getCost())
                .odometerAtService(m.getOdometerAtService())
                .partsReplaced(m.getPartsReplaced())
                .performedDate(m.getPerformedDate())
                .nextDueDate(m.getNextDueDate())
                .status(m.getStatus())
                .notes(m.getNotes())
                .createdAt(m.getCreatedAt())
                .build();
    }
}
