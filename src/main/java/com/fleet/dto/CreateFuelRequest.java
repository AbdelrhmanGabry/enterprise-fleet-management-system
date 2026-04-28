package com.fleet.dto;
import com.fleet.enums.FuelType;
import lombok.*;
import java.math.BigDecimal;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateFuelRequest {
    private Long vehicleId;
    private Long driverId;
    private FuelType fuelType;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal odometer;
    private BigDecimal currentFuelLevel;
    private String stationName;
    private String stationLocation;
    private String receiptNumber;
    private String notes;
}
