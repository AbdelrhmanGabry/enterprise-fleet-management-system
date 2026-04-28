package com.fleet.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "location_history")
@Data @Builder @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode(of = "id")
public class LocationHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "vehicle_id", nullable = false) private Vehicle vehicle;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "driver_id") private Driver driver;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "trip_id") private Trip trip;
    @Column(nullable = false, precision = 10, scale = 8) private BigDecimal latitude;
    @Column(nullable = false, precision = 11, scale = 8) private BigDecimal longitude;
    @Column(precision = 6, scale = 2) private BigDecimal speed;
    @Column(precision = 5, scale = 2) private BigDecimal heading;
    @Column(name = "recorded_at", nullable = false) @Builder.Default private LocalDateTime recordedAt = LocalDateTime.now();
}
