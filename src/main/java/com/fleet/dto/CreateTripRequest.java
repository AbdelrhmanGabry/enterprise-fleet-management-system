package com.fleet.dto;
import com.fleet.enums.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateTripRequest {
    @NotNull private Long vehicleId;
    @NotNull private Long driverId;
    @NotNull private TripType tripType;
    @NotNull private TripPriority priority;
    @NotBlank private String originAddress;
    @NotNull private BigDecimal originLat;
    @NotNull private BigDecimal originLng;
    @NotBlank private String destinationAddress;
    @NotNull private BigDecimal destinationLat;
    @NotNull private BigDecimal destinationLng;
    private LocalDateTime scheduledStart;
    private String passengerName;
    private String passengerPhone;
    private Integer passengerCount;
    private String cargoDescription;
    private BigDecimal cargoWeight;
    private String notes;
}
