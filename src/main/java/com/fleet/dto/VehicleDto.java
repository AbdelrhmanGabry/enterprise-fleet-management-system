package com.fleet.dto;
import com.fleet.enums.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class VehicleDto {
    private Long id;
    private String plateNumber;
    private String vin;
    private String make;
    private String model;
    private Integer year;
    private String color;
    private String categoryName;
    private Integer capacity;
    private FuelType fuelType;
    private BigDecimal fuelCapacity;
    private BigDecimal currentFuel;
    private BigDecimal odometer;
    private VehicleStatus status;
    private Long currentDriverId;
    private String currentDriverName;
    private BigDecimal currentLocationLat;
    private BigDecimal currentLocationLng;
    private LocalDateTime lastLocationUpdate;
    private LocalDate insuranceExpiry;
    private LocalDate registrationExpiry;
    private LocalDate lastMaintenance;
    private LocalDate nextMaintenanceDue;
    private LocalDate purchaseDate;
    private BigDecimal purchasePrice;
    private String imageUrl;
    private LocalDateTime createdAt;
}
