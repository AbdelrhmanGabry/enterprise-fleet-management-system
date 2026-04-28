package com.fleet.service;

import com.fleet.dto.*;
import com.fleet.entity.Vehicle;
import com.fleet.entity.VehicleCategory;
import com.fleet.enums.VehicleStatus;
import com.fleet.exception.BusinessException;
import com.fleet.exception.ConflictException;
import com.fleet.exception.ResourceNotFoundException;
import com.fleet.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final EntityManager entityManager;

    @Transactional
    public VehicleDto createVehicle(CreateVehicleRequest request) {
        if (vehicleRepository.findByPlateNumber(request.getPlateNumber()).isPresent()) {
            throw new ConflictException("Vehicle with plate number already exists: " + request.getPlateNumber());
        }
        if (vehicleRepository.findByVin(request.getVin()).isPresent()) {
            throw new ConflictException("Vehicle with VIN already exists: " + request.getVin());
        }

        VehicleCategory category = null;
        if (request.getCategoryId() != null) {
            category = entityManager.find(VehicleCategory.class, request.getCategoryId());
        }

        Vehicle vehicle = Vehicle.builder()
                .plateNumber(request.getPlateNumber().toUpperCase())
                .vin(request.getVin().toUpperCase())
                .make(request.getMake())
                .model(request.getModel())
                .year(request.getYear())
                .color(request.getColor())
                .category(category)
                .capacity(request.getCapacity())
                .fuelType(request.getFuelType())
                .fuelCapacity(request.getFuelCapacity())
                .currentFuel(request.getCurrentFuel())
                .odometer(request.getOdometer() != null ? request.getOdometer() : java.math.BigDecimal.ZERO)
                .status(VehicleStatus.AVAILABLE)
                .insuranceExpiry(request.getInsuranceExpiry())
                .registrationExpiry(request.getRegistrationExpiry())
                .purchaseDate(request.getPurchaseDate())
                .purchasePrice(request.getPurchasePrice())
                .notes(request.getNotes())
                .build();

        vehicle = vehicleRepository.save(vehicle);
        log.info("Vehicle created: {} {}", vehicle.getMake(), vehicle.getPlateNumber());
        return toDto(vehicle);
    }

    public Page<VehicleDto> getAllVehicles(Pageable pageable) {
        return vehicleRepository.findAll(pageable).map(this::toDto);
    }

    public Page<VehicleDto> searchVehicles(String search, Pageable pageable) {
        return vehicleRepository.searchVehicles(search, pageable).map(this::toDto);
    }

    public Page<VehicleDto> getVehiclesByStatus(VehicleStatus status, Pageable pageable) {
        return vehicleRepository.findByStatus(status, pageable).map(this::toDto);
    }

    public List<VehicleDto> getAvailableVehicles() {
        return vehicleRepository.findByStatus(VehicleStatus.AVAILABLE)
                .stream().map(this::toDto).toList();
    }

    public VehicleDto getVehicleById(Long id) {
        return toDto(findById(id));
    }

    @Transactional
    public VehicleDto updateVehicle(Long id, CreateVehicleRequest request) {
        Vehicle vehicle = findById(id);

        // Check plate/VIN uniqueness only if changed
        if (!vehicle.getPlateNumber().equals(request.getPlateNumber())) {
            vehicleRepository.findByPlateNumber(request.getPlateNumber())
                    .ifPresent(v -> { throw new ConflictException("Plate number already in use"); });
        }

        vehicle.setMake(request.getMake());
        vehicle.setModel(request.getModel());
        vehicle.setYear(request.getYear());
        vehicle.setColor(request.getColor());
        vehicle.setCapacity(request.getCapacity());
        vehicle.setFuelType(request.getFuelType());
        vehicle.setFuelCapacity(request.getFuelCapacity());
        vehicle.setInsuranceExpiry(request.getInsuranceExpiry());
        vehicle.setRegistrationExpiry(request.getRegistrationExpiry());
        vehicle.setNotes(request.getNotes());

        return toDto(vehicleRepository.save(vehicle));
    }

    @Transactional
    public VehicleDto updateVehicleStatus(Long id, VehicleStatus status) {
        Vehicle vehicle = findById(id);
        vehicle.setStatus(status);
        return toDto(vehicleRepository.save(vehicle));
    }

    @Transactional
    public VehicleDto updateLocation(Long id, java.math.BigDecimal lat, java.math.BigDecimal lng) {
        Vehicle vehicle = findById(id);
        vehicle.setCurrentLocationLat(lat);
        vehicle.setCurrentLocationLng(lng);
        vehicle.setLastLocationUpdate(LocalDateTime.now());
        return toDto(vehicleRepository.save(vehicle));
    }

    @Transactional
    public void sendToMaintenance(Long id) {
        Vehicle vehicle = findById(id);
        if (vehicle.getStatus() == VehicleStatus.IN_USE) {
            throw new BusinessException("Cannot send vehicle to maintenance while it is in use");
        }
        vehicle.setStatus(VehicleStatus.MAINTENANCE);
        vehicleRepository.save(vehicle);
    }

    public Vehicle findById(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + id));
    }

    public VehicleDto toDto(Vehicle v) {
        return VehicleDto.builder()
                .id(v.getId())
                .plateNumber(v.getPlateNumber())
                .vin(v.getVin())
                .make(v.getMake())
                .model(v.getModel())
                .year(v.getYear())
                .color(v.getColor())
                .categoryName(v.getCategory() != null ? v.getCategory().getName() : null)
                .capacity(v.getCapacity())
                .fuelType(v.getFuelType())
                .fuelCapacity(v.getFuelCapacity())
                .currentFuel(v.getCurrentFuel())
                .odometer(v.getOdometer())
                .status(v.getStatus())
                .currentDriverId(v.getCurrentDriver() != null ? v.getCurrentDriver().getId() : null)
                .currentDriverName(v.getCurrentDriver() != null && v.getCurrentDriver().getUser() != null
                        ? v.getCurrentDriver().getUser().getFullName() : null)
                .currentLocationLat(v.getCurrentLocationLat())
                .currentLocationLng(v.getCurrentLocationLng())
                .lastLocationUpdate(v.getLastLocationUpdate())
                .insuranceExpiry(v.getInsuranceExpiry())
                .registrationExpiry(v.getRegistrationExpiry())
                .lastMaintenance(v.getLastMaintenance())
                .nextMaintenanceDue(v.getNextMaintenanceDue())
                .purchaseDate(v.getPurchaseDate())
                .purchasePrice(v.getPurchasePrice())
                .imageUrl(v.getImageUrl())
                .createdAt(v.getCreatedAt())
                .build();
    }
    public Vehicle saveVehicle(Vehicle vehicle) { return vehicleRepository.save(vehicle); }
}
