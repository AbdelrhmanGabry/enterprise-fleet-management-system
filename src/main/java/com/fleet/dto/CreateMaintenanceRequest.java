package com.fleet.dto;
import com.fleet.enums.MaintenanceType;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateMaintenanceRequest {
    private Long vehicleId;
    private MaintenanceType maintenanceType;
    private String description;
    private String performedBy;
    private String vendor;
    private BigDecimal cost;
    private BigDecimal odometerAtService;
    private String partsReplaced;
    private LocalDate performedDate;
    private LocalDate nextDueDate;
    private String notes;
}
