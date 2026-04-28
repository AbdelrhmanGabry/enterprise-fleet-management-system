package com.fleet.service;

import com.fleet.dto.*;
import com.fleet.entity.Driver;
import com.fleet.entity.User;
import com.fleet.enums.DriverStatus;
import com.fleet.enums.UserRole;
import com.fleet.enums.UserStatus;
import com.fleet.exception.ResourceNotFoundException;
import com.fleet.repository.DriverRepository;
import com.fleet.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DriverService {

    private final DriverRepository driverRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public DriverDto createDriver(CreateDriverRequest request) {
        // Create user account for driver
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .role(UserRole.DRIVER)
                .status(UserStatus.ACTIVE)
                .build();
        user = userRepository.save(user);

        Driver driver = Driver.builder()
                .user(user)
                .employeeId(request.getEmployeeId())
                .licenseNumber(request.getLicenseNumber())
                .licenseExpiry(request.getLicenseExpiry())
                .licenseClass(request.getLicenseClass())
                .dateOfBirth(request.getDateOfBirth())
                .address(request.getAddress())
                .emergencyContact(request.getEmergencyContact())
                .emergencyPhone(request.getEmergencyPhone())
                .hireDate(request.getHireDate())
                .notes(request.getNotes())
                .status(DriverStatus.AVAILABLE)
                .build();

        driver = driverRepository.save(driver);
        log.info("Driver created: {} ({})", request.getFullName(), request.getEmployeeId());
        return toDto(driver);
    }

    public Page<DriverDto> getAllDrivers(Pageable pageable) {
        return driverRepository.findAll(pageable).map(this::toDto);
    }

    public Page<DriverDto> searchDrivers(String search, Pageable pageable) {
        return driverRepository.searchDrivers(search, pageable).map(this::toDto);
    }

    public List<DriverDto> getAvailableDrivers() {
        return driverRepository.findByStatus(DriverStatus.AVAILABLE)
                .stream().map(this::toDto).toList();
    }

    public DriverDto getDriverById(Long id) {
        return toDto(findById(id));
    }

    @Transactional
    public DriverDto updateDriverStatus(Long id, DriverStatus status) {
        Driver driver = findById(id);
        driver.setStatus(status);
        return toDto(driverRepository.save(driver));
    }

    @Transactional
    public DriverDto updateDriverLocation(Long id, BigDecimal lat, BigDecimal lng) {
        Driver driver = findById(id);
        driver.setCurrentLocationLat(lat);
        driver.setCurrentLocationLng(lng);
        driver.setLastLocationUpdate(LocalDateTime.now());
        return toDto(driverRepository.save(driver));
    }

    public List<DriverDto> getDriversWithExpiringLicense(int daysAhead) {
        LocalDate today = LocalDate.now();
        LocalDate expiryDate = today.plusDays(daysAhead);
        return driverRepository.findDriversWithExpiringLicense(today, expiryDate)
                .stream().map(this::toDto).toList();
    }

    public Driver findById(Long id) {
        return driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found: " + id));
    }

    public DriverDto toDto(Driver d) {
        User user = d.getUser();
        return DriverDto.builder()
                .id(d.getId())
                .userId(user != null ? user.getId() : null)
                .fullName(user != null ? user.getFullName() : null)
                .email(user != null ? user.getEmail() : null)
                .phone(user != null ? user.getPhone() : null)
                .employeeId(d.getEmployeeId())
                .licenseNumber(d.getLicenseNumber())
                .licenseExpiry(d.getLicenseExpiry())
                .licenseClass(d.getLicenseClass())
                .status(d.getStatus())
                .rating(d.getRating())
                .totalTrips(d.getTotalTrips())
                .totalDistance(d.getTotalDistance())
                .currentLocationLat(d.getCurrentLocationLat())
                .currentLocationLng(d.getCurrentLocationLng())
                .lastLocationUpdate(d.getLastLocationUpdate())
                .hireDate(d.getHireDate())
                .dateOfBirth(d.getDateOfBirth())
                .emergencyContact(d.getEmergencyContact())
                .emergencyPhone(d.getEmergencyPhone())
                .createdAt(d.getCreatedAt())
                .build();
    }
    public Driver saveDriver(Driver driver) { return driverRepository.save(driver); }
}
