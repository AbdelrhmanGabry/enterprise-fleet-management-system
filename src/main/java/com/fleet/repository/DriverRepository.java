package com.fleet.repository;
import com.fleet.entity.Driver;
import com.fleet.enums.DriverStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
public interface DriverRepository extends JpaRepository<Driver, Long> {
    Optional<Driver> findByEmployeeId(String employeeId);
    Optional<Driver> findByLicenseNumber(String licenseNumber);
    Optional<Driver> findByUserId(Long userId);
    List<Driver> findByStatus(DriverStatus status);
    Page<Driver> findByStatus(DriverStatus status, Pageable pageable);
    @Query("SELECT d FROM Driver d JOIN d.user u WHERE LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(d.employeeId) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(d.licenseNumber) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Driver> searchDrivers(String search, Pageable pageable);
    @Query("SELECT d FROM Driver d WHERE d.licenseExpiry BETWEEN :today AND :expiryDate")
    List<Driver> findDriversWithExpiringLicense(LocalDate today, LocalDate expiryDate);
    long countByStatus(DriverStatus status);
}
