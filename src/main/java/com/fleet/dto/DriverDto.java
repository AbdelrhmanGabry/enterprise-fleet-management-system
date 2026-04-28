package com.fleet.dto;
import com.fleet.enums.DriverStatus;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DriverDto {
    private Long id;
    private Long userId;
    private String fullName;
    private String email;
    private String phone;
    private String employeeId;
    private String licenseNumber;
    private LocalDate licenseExpiry;
    private String licenseClass;
    private DriverStatus status;
    private BigDecimal rating;
    private Integer totalTrips;
    private BigDecimal totalDistance;
    private BigDecimal currentLocationLat;
    private BigDecimal currentLocationLng;
    private LocalDateTime lastLocationUpdate;
    private LocalDate hireDate;
    private LocalDate dateOfBirth;
    private String emergencyContact;
    private String emergencyPhone;
    private LocalDateTime createdAt;
}
