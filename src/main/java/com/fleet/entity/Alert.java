package com.fleet.entity;
import com.fleet.enums.AlertSeverity;
import com.fleet.enums.AlertType;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name = "alerts")
@Data @Builder @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode(of = "id")
public class Alert {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING) @Column(name = "alert_type", nullable = false, length = 30)
    private AlertType alertType;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10)
    @Builder.Default private AlertSeverity severity = AlertSeverity.INFO;
    @Column(nullable = false, length = 200)
    private String title;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "driver_id")
    private Driver driver;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "trip_id")
    private Trip trip;
    @Column(name = "is_read") @Builder.Default private Boolean isRead = false;
    @Column(name = "is_resolved") @Builder.Default private Boolean isResolved = false;
    @Column(name = "resolved_at") private LocalDateTime resolvedAt;
    @Column(name = "resolution_notes", columnDefinition = "TEXT") private String resolutionNotes;
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
}
