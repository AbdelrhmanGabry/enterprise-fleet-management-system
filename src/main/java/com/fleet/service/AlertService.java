package com.fleet.service;

import com.fleet.dto.AlertDto;
import com.fleet.entity.*;
import com.fleet.enums.*;
import com.fleet.repository.AlertRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j @Service @RequiredArgsConstructor
public class AlertService {
    private final AlertRepository alertRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public AlertDto createAlert(AlertType type, AlertSeverity severity, String title, String message,
                                 Vehicle vehicle, Driver driver, Trip trip) {
        Alert alert = Alert.builder()
            .alertType(type).severity(severity).title(title).message(message)
            .vehicle(vehicle).driver(driver).trip(trip).build();
        alert = alertRepository.save(alert);
        AlertDto dto = toDto(alert);
        try { messagingTemplate.convertAndSend("/topic/alerts", dto); } catch (Exception e) {}
        return dto;
    }

    public Page<AlertDto> getAllAlerts(Pageable pageable) {
        return alertRepository.findAllByOrderByCreatedAtDesc(pageable).map(this::toDto);
    }

    public Page<AlertDto> getUnresolvedAlerts(Pageable pageable) {
        return alertRepository.findByIsResolvedFalseOrderByCreatedAtDesc(pageable).map(this::toDto);
    }

    public long getUnreadCount() { return alertRepository.countByIsReadFalse(); }

    @Transactional
    public void markAllAsRead() { alertRepository.markAllAsRead(); }

    @Transactional
    public AlertDto resolveAlert(Long id, String notes) {
        Alert alert = alertRepository.findById(id).orElseThrow();
        alert.setIsResolved(true);
        alert.setIsRead(true);
        alert.setResolutionNotes(notes);
        alert.setResolvedAt(java.time.LocalDateTime.now());
        return toDto(alertRepository.save(alert));
    }

    public AlertDto toDto(Alert a) {
        return AlertDto.builder()
            .id(a.getId()).alertType(a.getAlertType()).severity(a.getSeverity())
            .title(a.getTitle()).message(a.getMessage())
            .vehicleId(a.getVehicle() != null ? a.getVehicle().getId() : null)
            .vehiclePlate(a.getVehicle() != null ? a.getVehicle().getPlateNumber() : null)
            .driverId(a.getDriver() != null ? a.getDriver().getId() : null)
            .driverName(a.getDriver() != null && a.getDriver().getUser() != null ? a.getDriver().getUser().getFullName() : null)
            .isRead(a.getIsRead()).isResolved(a.getIsResolved())
            .resolvedAt(a.getResolvedAt()).createdAt(a.getCreatedAt()).build();
    }
}
