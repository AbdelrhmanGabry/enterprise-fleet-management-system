package com.fleet.dto;
import com.fleet.enums.*;
import lombok.*;
import java.time.LocalDateTime;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AlertDto {
    private Long id;
    private AlertType alertType;
    private AlertSeverity severity;
    private String title;
    private String message;
    private Long vehicleId;
    private String vehiclePlate;
    private Long driverId;
    private String driverName;
    private Boolean isRead;
    private Boolean isResolved;
    private LocalDateTime resolvedAt;
    private LocalDateTime createdAt;
}
