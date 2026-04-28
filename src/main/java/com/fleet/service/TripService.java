package com.fleet.service;

import com.fleet.dto.*;
import com.fleet.entity.*;
import com.fleet.enums.*;
import com.fleet.exception.BusinessException;
import com.fleet.exception.ResourceNotFoundException;
import com.fleet.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class TripService {

    private final TripRepository tripRepository;
    private final VehicleService vehicleService;
    private final DriverService driverService;
    private final UserService userService;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public TripDto createTrip(CreateTripRequest request, String dispatcherUsername) {
        Vehicle vehicle = vehicleService.findById(request.getVehicleId());
        Driver driver = driverService.findById(request.getDriverId());

        // Business validations
        if (vehicle.getStatus() != VehicleStatus.AVAILABLE) {
            throw new BusinessException("Vehicle is not available: " + vehicle.getPlateNumber());
        }
        if (driver.getStatus() != DriverStatus.AVAILABLE) {
            throw new BusinessException("Driver is not available: " + driver.getEmployeeId());
        }

        // Check for active trips
        List<Trip> activeDriverTrips = tripRepository.findActiveTripsForDriver(driver.getId());
        if (!activeDriverTrips.isEmpty()) {
            throw new BusinessException("Driver already has an active trip");
        }

        User dispatcher = userService.findById(0L); // fallback
        try {
            dispatcher = userService.loadUserByUsername(dispatcherUsername) instanceof User u ? u : dispatcher;
        } catch (Exception e) {
            log.warn("Could not find dispatcher: {}", dispatcherUsername);
        }

        String tripNumber = generateTripNumber();

        Trip trip = Trip.builder()
                .tripNumber(tripNumber)
                .vehicle(vehicle)
                .driver(driver)
                .dispatcher(dispatcher)
                .tripType(request.getTripType())
                .status(TripStatus.PENDING)
                .priority(request.getPriority())
                .originAddress(request.getOriginAddress())
                .originLat(request.getOriginLat())
                .originLng(request.getOriginLng())
                .destinationAddress(request.getDestinationAddress())
                .destinationLat(request.getDestinationLat())
                .destinationLng(request.getDestinationLng())
                .scheduledStart(request.getScheduledStart())
                .passengerName(request.getPassengerName())
                .passengerPhone(request.getPassengerPhone())
                .passengerCount(request.getPassengerCount() != null ? request.getPassengerCount() : 0)
                .cargoDescription(request.getCargoDescription())
                .cargoWeight(request.getCargoWeight())
                .notes(request.getNotes())
                .build();

        // Calculate estimated distance (simplified)
        BigDecimal distance = calculateEstimatedDistance(
                request.getOriginLat(), request.getOriginLng(),
                request.getDestinationLat(), request.getDestinationLng());
        trip.setDistanceKm(distance);

        // Set estimated arrival (30 min/10km rough estimate)
        LocalDateTime estimatedArrival = (request.getScheduledStart() != null ? request.getScheduledStart() : LocalDateTime.now())
                .plusMinutes(distance.longValue() * 3);
        trip.setEstimatedArrival(estimatedArrival);

        trip = tripRepository.save(trip);

        // Update vehicle and driver status
        vehicle.setStatus(VehicleStatus.RESERVED);
        vehicle.setCurrentDriver(driver);
        vehicleService.saveVehicle(vehicle);

        log.info("Trip created: {} for driver {} with vehicle {}", tripNumber, driver.getEmployeeId(), vehicle.getPlateNumber());

        // Broadcast via WebSocket
        broadcastTripUpdate(toDto(trip));

        return toDto(trip);
    }

    @Transactional
    public TripDto startTrip(Long id) {
        Trip trip = findById(id);
        if (trip.getStatus() != TripStatus.PENDING && trip.getStatus() != TripStatus.ASSIGNED) {
            throw new BusinessException("Trip cannot be started in current status: " + trip.getStatus());
        }

        trip.setStatus(TripStatus.IN_PROGRESS);
        trip.setActualStart(LocalDateTime.now());

        // Update vehicle status
        Vehicle vehicle = trip.getVehicle();
        vehicle.setStatus(VehicleStatus.IN_USE);
        vehicleService.saveVehicle(vehicle);

        // Update driver status
        Driver driver = trip.getDriver();
        driver.setStatus(DriverStatus.ON_TRIP);
        driverService.saveDriver(driver);

        trip = tripRepository.save(trip);
        broadcastTripUpdate(toDto(trip));
        return toDto(trip);
    }

    @Transactional
    public TripDto completeTrip(Long id) {
        Trip trip = findById(id);
        if (trip.getStatus() != TripStatus.IN_PROGRESS) {
            throw new BusinessException("Only in-progress trips can be completed");
        }

        LocalDateTime now = LocalDateTime.now();
        trip.setStatus(TripStatus.COMPLETED);
        trip.setActualArrival(now);
        trip.setCompletedAt(now);

        // Calculate duration
        if (trip.getActualStart() != null) {
            long minutes = java.time.Duration.between(trip.getActualStart(), now).toMinutes();
            trip.setDurationMinutes((int) minutes);
        }

        // Update vehicle status
        Vehicle vehicle = trip.getVehicle();
        vehicle.setStatus(VehicleStatus.AVAILABLE);
        vehicle.setCurrentDriver(null);
        if (trip.getDistanceKm() != null) {
            vehicle.setOdometer(vehicle.getOdometer().add(trip.getDistanceKm()));
        }
        vehicleService.saveVehicle(vehicle);

        // Update driver stats
        Driver driver = trip.getDriver();
        driver.setStatus(DriverStatus.AVAILABLE);
        driver.setTotalTrips(driver.getTotalTrips() + 1);
        if (trip.getDistanceKm() != null) {
            driver.setTotalDistance(driver.getTotalDistance().add(trip.getDistanceKm()));
        }
        driverService.saveDriver(driver);

        trip = tripRepository.save(trip);
        log.info("Trip completed: {}", trip.getTripNumber());
        broadcastTripUpdate(toDto(trip));
        return toDto(trip);
    }

    @Transactional
    public TripDto cancelTrip(Long id, String reason) {
        Trip trip = findById(id);
        if (trip.getStatus() == TripStatus.COMPLETED || trip.getStatus() == TripStatus.CANCELLED) {
            throw new BusinessException("Trip is already " + trip.getStatus().name().toLowerCase());
        }

        trip.setStatus(TripStatus.CANCELLED);
        trip.setCancellationReason(reason);
        trip.setCancelledAt(LocalDateTime.now());

        // Release vehicle and driver
        if (trip.getStatus() != TripStatus.PENDING) {
            trip.getVehicle().setStatus(VehicleStatus.AVAILABLE);
            vehicleService.saveVehicle(trip.getVehicle());
            trip.getDriver().setStatus(DriverStatus.AVAILABLE);
            driverService.saveDriver(trip.getDriver());
        }

        trip = tripRepository.save(trip);
        broadcastTripUpdate(toDto(trip));
        return toDto(trip);
    }

    public Page<TripDto> getAllTrips(Pageable pageable) {
        return tripRepository.findAll(pageable).map(this::toDto);
    }

    public Page<TripDto> getTripsByStatus(TripStatus status, Pageable pageable) {
        return tripRepository.findByStatus(status, pageable).map(this::toDto);
    }

    public Page<TripDto> searchTrips(String search, Pageable pageable) {
        return tripRepository.searchTrips(search, pageable).map(this::toDto);
    }

    public List<TripDto> getActiveTrips() {
        return tripRepository.findAllActiveTrips().stream().map(this::toDto).toList();
    }

    public TripDto getTripById(Long id) {
        return toDto(findById(id));
    }

    private Trip findById(Long id) {
        return tripRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found: " + id));
    }

    private String generateTripNumber() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String random = String.format("%04d", new Random().nextInt(9999));
        return "TRP-" + date + "-" + random;
    }

    private BigDecimal calculateEstimatedDistance(BigDecimal lat1, BigDecimal lng1, BigDecimal lat2, BigDecimal lng2) {
        // Haversine formula approximation
        double R = 6371;
        double dLat = Math.toRadians(lat2.doubleValue() - lat1.doubleValue());
        double dLon = Math.toRadians(lng2.doubleValue() - lng1.doubleValue());
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1.doubleValue())) * Math.cos(Math.toRadians(lat2.doubleValue())) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return BigDecimal.valueOf(R * c).setScale(2, java.math.RoundingMode.HALF_UP);
    }

    private void broadcastTripUpdate(TripDto tripDto) {
        try {
            messagingTemplate.convertAndSend("/topic/trips", tripDto);
        } catch (Exception e) {
            log.warn("Failed to broadcast trip update: {}", e.getMessage());
        }
    }

    public TripDto toDto(Trip t) {
        return TripDto.builder()
                .id(t.getId())
                .tripNumber(t.getTripNumber())
                .vehicleId(t.getVehicle() != null ? t.getVehicle().getId() : null)
                .vehiclePlate(t.getVehicle() != null ? t.getVehicle().getPlateNumber() : null)
                .vehicleMakeModel(t.getVehicle() != null ? t.getVehicle().getMake() + " " + t.getVehicle().getModel() : null)
                .driverId(t.getDriver() != null ? t.getDriver().getId() : null)
                .driverName(t.getDriver() != null && t.getDriver().getUser() != null ? t.getDriver().getUser().getFullName() : null)
                .dispatcherId(t.getDispatcher() != null ? t.getDispatcher().getId() : null)
                .dispatcherName(t.getDispatcher() != null ? t.getDispatcher().getFullName() : null)
                .tripType(t.getTripType())
                .status(t.getStatus())
                .priority(t.getPriority())
                .originAddress(t.getOriginAddress())
                .originLat(t.getOriginLat())
                .originLng(t.getOriginLng())
                .destinationAddress(t.getDestinationAddress())
                .destinationLat(t.getDestinationLat())
                .destinationLng(t.getDestinationLng())
                .scheduledStart(t.getScheduledStart())
                .actualStart(t.getActualStart())
                .estimatedArrival(t.getEstimatedArrival())
                .actualArrival(t.getActualArrival())
                .completedAt(t.getCompletedAt())
                .distanceKm(t.getDistanceKm())
                .durationMinutes(t.getDurationMinutes())
                .fuelUsed(t.getFuelUsed())
                .passengerName(t.getPassengerName())
                .passengerPhone(t.getPassengerPhone())
                .passengerCount(t.getPassengerCount())
                .cargoDescription(t.getCargoDescription())
                .notes(t.getNotes())
                .createdAt(t.getCreatedAt())
                .build();
    }
}
