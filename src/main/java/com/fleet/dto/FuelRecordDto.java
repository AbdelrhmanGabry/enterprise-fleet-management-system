package com.fleet.dto;
import com.fleet.enums.FuelType;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class FuelRecordDto {
    private Long id;
    private Long vehicleId;
    private String vehiclePlate;
    private Long driverId;
    private String driverName;
    private FuelType fuelType;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalCost;
    private BigDecimal odometer;
    private String stationName;
    private LocalDateTime refueledAt;
    private LocalDateTime createdAt;
}
