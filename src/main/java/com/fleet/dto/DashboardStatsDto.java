package com.fleet.dto;
import lombok.*;
import java.math.BigDecimal;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {
    private long totalVehicles;
    private long availableVehicles;
    private long vehiclesInUse;
    private long vehiclesInMaintenance;
    private long totalDrivers;
    private long availableDrivers;
    private long driversOnTrip;
    private long totalTripsToday;
    private long activeTrips;
    private long completedTripsToday;
    private long pendingTrips;
    private long unreadAlerts;
    private long criticalAlerts;
    private BigDecimal totalDistanceToday;
    private BigDecimal totalFuelCostMonth;
    private BigDecimal totalMaintenanceCost;
}
