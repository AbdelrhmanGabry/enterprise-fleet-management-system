package com.fleet.controller;

import com.fleet.dto.*;
import com.fleet.enums.DriverStatus;
import com.fleet.service.DriverService;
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
@RequestMapping("/drivers")
@RequiredArgsConstructor
@Tag(name = "Drivers", description = "Driver management")
public class DriverController {

    private final DriverService driverService;

    @GetMapping
    @Operation(summary = "Get all drivers")
    public ResponseEntity<ApiResponse<Page<DriverDto>>> getAllDrivers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<DriverDto> result = search != null && !search.isBlank()
                ? driverService.searchDrivers(search, pageable)
                : driverService.getAllDrivers(pageable);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/available")
    @Operation(summary = "Get available drivers")
    public ResponseEntity<ApiResponse<List<DriverDto>>> getAvailableDrivers() {
        return ResponseEntity.ok(ApiResponse.success(driverService.getAvailableDrivers()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get driver by ID")
    public ResponseEntity<ApiResponse<DriverDto>> getDriver(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(driverService.getDriverById(id)));
    }

    @PostMapping
    @Operation(summary = "Create new driver")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<DriverDto>> createDriver(@Valid @RequestBody CreateDriverRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Driver created successfully", driverService.createDriver(request)));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update driver status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DISPATCHER')")
    public ResponseEntity<ApiResponse<DriverDto>> updateStatus(@PathVariable Long id, @RequestParam DriverStatus status) {
        return ResponseEntity.ok(ApiResponse.success(driverService.updateDriverStatus(id, status)));
    }

    @GetMapping("/expiring-licenses")
    @Operation(summary = "Get drivers with expiring licenses")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<DriverDto>>> getExpiringLicenses(
            @RequestParam(defaultValue = "30") int daysAhead) {
        return ResponseEntity.ok(ApiResponse.success(driverService.getDriversWithExpiringLicense(daysAhead)));
    }
}
