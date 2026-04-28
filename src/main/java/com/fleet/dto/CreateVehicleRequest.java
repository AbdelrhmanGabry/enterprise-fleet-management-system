package com.fleet.dto;
import com.fleet.enums.FuelType;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateVehicleRequest {
    @NotBlank private String plateNumber;
    @NotBlank private String vin;
    @NotBlank private String make;
    @NotBlank private String model;
    @NotNull @Min(1990) private Integer year;
    private String color;
    private Long categoryId;
    private Integer capacity;
    @NotNull private FuelType fuelType;
    private BigDecimal fuelCapacity;
    private BigDecimal currentFuel;
    private BigDecimal odometer;
    private LocalDate insuranceExpiry;
    private LocalDate registrationExpiry;
    private LocalDate purchaseDate;
    private BigDecimal purchasePrice;
    private String notes;
}
