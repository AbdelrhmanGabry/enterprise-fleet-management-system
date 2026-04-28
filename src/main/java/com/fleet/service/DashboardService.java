package com.fleet.service;

import com.fleet.dto.DashboardStatsDto;
import com.fleet.enums.*;
import com.fleet.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service @RequiredArgsConstructor
public class DashboardService {
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final TripRepository tripRepository;
    private final AlertRepository alertRepository;
    private final FuelRecordRepository fuelRecordRepository;
    private final MaintenanceRecordRepository maintenanceRepository;

    public DashboardStatsDto getDashboardStats() {
        LocalDateTime todayStart = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime monthStart = LocalDateTime.now().withDayOfMonth(1).toLocalDate().atStartOfDay();

        BigDecimal totalDistance = tripRepository.sumDistanceFromDate(todayStart);
        BigDecimal fuelCost = fuelRecordRepository.sumFuelCostFromDate(monthStart);
        BigDecimal maintenanceCost = maintenanceRepository.sumTotalCost();

        return DashboardStatsDto.builder()
            .totalVehicles(vehicleRepository.countActiveVehicles())
            .availableVehicles(vehicleRepository.countByStatus(VehicleStatus.AVAILABLE))
            .vehiclesInUse(vehicleRepository.countByStatus(VehicleStatus.IN_USE))
            .vehiclesInMaintenance(vehicleRepository.countByStatus(VehicleStatus.MAINTENANCE))
            .totalDrivers(driverRepository.count())
            .availableDrivers(driverRepository.countByStatus(DriverStatus.AVAILABLE))
            .driversOnTrip(driverRepository.countByStatus(DriverStatus.ON_TRIP))
            .totalTripsToday(tripRepository.countTripsInPeriod(todayStart, LocalDateTime.now()))
            .activeTrips(tripRepository.countByStatus(TripStatus.IN_PROGRESS))
            .completedTripsToday(tripRepository.countByStatus(TripStatus.COMPLETED))
            .pendingTrips(tripRepository.countByStatus(TripStatus.PENDING))
            .unreadAlerts(alertRepository.countByIsReadFalse())
            .criticalAlerts(alertRepository.countByIsResolvedFalse())
            .totalDistanceToday(totalDistance != null ? totalDistance : BigDecimal.ZERO)
            .totalFuelCostMonth(fuelCost != null ? fuelCost : BigDecimal.ZERO)
            .totalMaintenanceCost(maintenanceCost != null ? maintenanceCost : BigDecimal.ZERO)
            .build();
    }
}
