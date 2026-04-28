package com.fleet.controller;

import com.fleet.dto.*;
import com.fleet.enums.VehicleStatus;
import com.fleet.service.VehicleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/vehicles")
@RequiredArgsConstructor
@Tag(name = "Vehicles", description = "Vehicle management")
public class VehicleController {

    private final VehicleService vehicleService;

    @GetMapping
    @Operation(summary = "Get all vehicles")
    public ResponseEntity<ApiResponse<Page<VehicleDto>>> getAllVehicles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) VehicleStatus status) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).descending());
        Page<VehicleDto> result;
        if (search != null && !search.isBlank()) {
            result = vehicleService.searchVehicles(search, pageable);
        } else if (status != null) {
            result = vehicleService.getVehiclesByStatus(status, pageable);
        } else {
            result = vehicleService.getAllVehicles(pageable);
        }
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/available")
    @Operation(summary = "Get available vehicles")
    public ResponseEntity<ApiResponse<List<VehicleDto>>> getAvailableVehicles() {
        return ResponseEntity.ok(ApiResponse.success(vehicleService.getAvailableVehicles()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get vehicle by ID")
    public ResponseEntity<ApiResponse<VehicleDto>> getVehicle(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(vehicleService.getVehicleById(id)));
    }

    @PostMapping
    @Operation(summary = "Create new vehicle")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<VehicleDto>> createVehicle(@Valid @RequestBody CreateVehicleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Vehicle created successfully", vehicleService.createVehicle(request)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update vehicle")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<VehicleDto>> updateVehicle(@PathVariable Long id, @Valid @RequestBody CreateVehicleRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Vehicle updated", vehicleService.updateVehicle(id, request)));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update vehicle status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DISPATCHER')")
    public ResponseEntity<ApiResponse<VehicleDto>> updateStatus(@PathVariable Long id, @RequestParam VehicleStatus status) {
        return ResponseEntity.ok(ApiResponse.success(vehicleService.updateVehicleStatus(id, status)));
    }

    @PostMapping("/{id}/maintenance")
    @Operation(summary = "Send vehicle to maintenance")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<Void>> sendToMaintenance(@PathVariable Long id) {
        vehicleService.sendToMaintenance(id);
        return ResponseEntity.ok(ApiResponse.success("Vehicle sent to maintenance", null));
    }
}
