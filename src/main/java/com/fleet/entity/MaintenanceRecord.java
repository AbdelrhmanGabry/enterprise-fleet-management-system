package com.fleet.entity;
import com.fleet.enums.MaintenanceType;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity @Table(name = "maintenance_records")
@Data @Builder @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode(of = "id")
public class MaintenanceRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "vehicle_id", nullable = false) private Vehicle vehicle;
    @Enumerated(EnumType.STRING) @Column(name = "maintenance_type", nullable = false, length = 30) private MaintenanceType maintenanceType;
    @Column(nullable = false, columnDefinition = "TEXT") private String description;
    @Column(name = "performed_by", length = 100) private String performedBy;
    @Column(length = 100) private String vendor;
    @Column(precision = 10, scale = 2) private BigDecimal cost;
    @Column(name = "odometer_at_service", precision = 12, scale = 2) private BigDecimal odometerAtService;
    @Column(name = "parts_replaced", columnDefinition = "TEXT") private String partsReplaced;
    @Column(name = "invoice_number", length = 50) private String invoiceNumber;
    @Column(name = "scheduled_date") private LocalDate scheduledDate;
    @Column(name = "performed_date", nullable = false) private LocalDate performedDate;
    @Column(name = "next_due_date") private LocalDate nextDueDate;
    @Column(name = "next_due_km", precision = 12, scale = 2) private BigDecimal nextDueKm;
    @Column(length = 20) @Builder.Default private String status = "COMPLETED";
    @Column(columnDefinition = "TEXT") private String notes;
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private LocalDateTime updatedAt;
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); updatedAt = LocalDateTime.now(); }
    @PreUpdate protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
