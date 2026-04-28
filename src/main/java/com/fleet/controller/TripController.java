package com.fleet.controller;

import com.fleet.dto.*;
import com.fleet.enums.TripStatus;
import com.fleet.service.TripService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/trips")
@RequiredArgsConstructor
@Tag(name = "Trips", description = "Trip management")
public class TripController {

    private final TripService tripService;

    @GetMapping
    @Operation(summary = "Get all trips")
    public ResponseEntity<ApiResponse<Page<TripDto>>> getAllTrips(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) TripStatus status) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<TripDto> result;
        if (search != null && !search.isBlank()) {
            result = tripService.searchTrips(search, pageable);
        } else if (status != null) {
            result = tripService.getTripsByStatus(status, pageable);
        } else {
            result = tripService.getAllTrips(pageable);
        }
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/active")
    @Operation(summary = "Get active trips")
    public ResponseEntity<ApiResponse<List<TripDto>>> getActiveTrips() {
        return ResponseEntity.ok(ApiResponse.success(tripService.getActiveTrips()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get trip by ID")
    public ResponseEntity<ApiResponse<TripDto>> getTrip(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(tripService.getTripById(id)));
    }

    @PostMapping
    @Operation(summary = "Create new trip")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DISPATCHER')")
    public ResponseEntity<ApiResponse<TripDto>> createTrip(
            @Valid @RequestBody CreateTripRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Trip created successfully",
                        tripService.createTrip(request, userDetails.getUsername())));
    }

    @PostMapping("/{id}/start")
    @Operation(summary = "Start a trip")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DISPATCHER', 'DRIVER')")
    public ResponseEntity<ApiResponse<TripDto>> startTrip(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Trip started", tripService.startTrip(id)));
    }

    @PostMapping("/{id}/complete")
    @Operation(summary = "Complete a trip")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DISPATCHER', 'DRIVER')")
    public ResponseEntity<ApiResponse<TripDto>> completeTrip(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Trip completed", tripService.completeTrip(id)));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel a trip")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DISPATCHER')")
    public ResponseEntity<ApiResponse<TripDto>> cancelTrip(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "Cancelled by dispatcher") String reason) {
        return ResponseEntity.ok(ApiResponse.success("Trip cancelled", tripService.cancelTrip(id, reason)));
    }
}
