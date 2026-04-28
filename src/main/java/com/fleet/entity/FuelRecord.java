package com.fleet.entity;
import com.fleet.enums.FuelType;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "fuel_records")
@Data @Builder @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode(of = "id")
public class FuelRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "vehicle_id", nullable = false) private Vehicle vehicle;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "driver_id") private Driver driver;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "trip_id") private Trip trip;
    @Enumerated(EnumType.STRING) @Column(name = "fuel_type", nullable = false, length = 20) private FuelType fuelType;
    @Column(nullable = false, precision = 8, scale = 2) private BigDecimal quantity;
    @Column(name = "unit_price", nullable = false, precision = 8, scale = 2) private BigDecimal unitPrice;
    @Column(name = "total_cost", nullable = false, precision = 10, scale = 2) private BigDecimal totalCost;
    @Column(precision = 12, scale = 2) private BigDecimal odometer;
    @Column(name = "station_name", length = 100) private String stationName;
    @Column(name = "station_location", length = 255) private String stationLocation;
    @Column(name = "receipt_number", length = 50) private String receiptNumber;
    @Column(name = "refueled_at", nullable = false) @Builder.Default private LocalDateTime refueledAt = LocalDateTime.now();
    @Column(columnDefinition = "TEXT") private String notes;
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
}
