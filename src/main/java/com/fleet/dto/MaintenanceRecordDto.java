package com.fleet.dto;
import com.fleet.enums.MaintenanceType;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class MaintenanceRecordDto {
    private Long id;
    private Long vehicleId;
    private String vehiclePlate;
    private MaintenanceType maintenanceType;
    private String description;
    private String performedBy;
    private String vendor;
    private BigDecimal cost;
    private BigDecimal odometerAtService;
    private String partsReplaced;
    private LocalDate scheduledDate;
    private LocalDate performedDate;
    private LocalDate nextDueDate;
    private String status;
    private String notes;
    private LocalDateTime createdAt;
}
