package com.fleet.controller;

import com.fleet.dto.*;
import com.fleet.service.AlertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/alerts")
@RequiredArgsConstructor
@Tag(name = "Alerts", description = "Alert management")
public class AlertController {

    private final AlertService alertService;

    @GetMapping
    @Operation(summary = "Get all alerts")
    public ResponseEntity<ApiResponse<Page<AlertDto>>> getAlerts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "false") boolean unresolvedOnly) {
        Pageable pageable = PageRequest.of(page, size);
        Page<AlertDto> result = unresolvedOnly
                ? alertService.getUnresolvedAlerts(pageable)
                : alertService.getAllAlerts(pageable);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Get unread alert count")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount() {
        return ResponseEntity.ok(ApiResponse.success(alertService.getUnreadCount()));
    }

    @PostMapping("/mark-all-read")
    @Operation(summary = "Mark all alerts as read")
    public ResponseEntity<ApiResponse<Void>> markAllRead() {
        alertService.markAllAsRead();
        return ResponseEntity.ok(ApiResponse.success("All alerts marked as read", null));
    }

    @PostMapping("/{id}/resolve")
    @Operation(summary = "Resolve an alert")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DISPATCHER')")
    public ResponseEntity<ApiResponse<AlertDto>> resolveAlert(
            @PathVariable Long id,
            @RequestParam(required = false) String notes) {
        return ResponseEntity.ok(ApiResponse.success("Alert resolved", alertService.resolveAlert(id, notes)));
    }
}
