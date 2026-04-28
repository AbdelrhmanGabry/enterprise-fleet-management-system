package com.fleet.repository;
import com.fleet.entity.Vehicle;
import com.fleet.enums.VehicleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    Optional<Vehicle> findByPlateNumber(String plateNumber);
    Optional<Vehicle> findByVin(String vin);
    List<Vehicle> findByStatus(VehicleStatus status);
    Page<Vehicle> findByStatus(VehicleStatus status, Pageable pageable);
    @Query("SELECT v FROM Vehicle v WHERE LOWER(v.plateNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(v.make) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(v.model) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Vehicle> searchVehicles(String search, Pageable pageable);
    @Query("SELECT v FROM Vehicle v WHERE v.insuranceExpiry BETWEEN :today AND :expiryDate")
    List<Vehicle> findVehiclesWithExpiringInsurance(LocalDate today, LocalDate expiryDate);
    @Query("SELECT v FROM Vehicle v WHERE v.nextMaintenanceDue <= :date OR v.nextMaintenanceDue IS NULL")
    List<Vehicle> findVehiclesDueForMaintenance(LocalDate date);
    long countByStatus(VehicleStatus status);
    @Query("SELECT COUNT(v) FROM Vehicle v WHERE v.status != 'OUT_OF_SERVICE'")
    long countActiveVehicles();
}
