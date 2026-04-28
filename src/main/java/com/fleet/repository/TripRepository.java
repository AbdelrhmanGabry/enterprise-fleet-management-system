package com.fleet.repository;
import com.fleet.entity.Trip;
import com.fleet.enums.TripStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TripRepository extends JpaRepository<Trip, Long> {
    Optional<Trip> findByTripNumber(String tripNumber);
    Page<Trip> findByStatus(TripStatus status, Pageable pageable);
    Page<Trip> findByDriverId(Long driverId, Pageable pageable);
    Page<Trip> findByVehicleId(Long vehicleId, Pageable pageable);
    List<Trip> findByStatusIn(List<TripStatus> statuses);
    @Query("SELECT t FROM Trip t WHERE t.driver.id = :driverId AND t.status IN ('PENDING', 'IN_PROGRESS', 'ASSIGNED')")
    List<Trip> findActiveTripsForDriver(Long driverId);
    @Query("SELECT t FROM Trip t WHERE t.status = 'IN_PROGRESS'")
    List<Trip> findAllActiveTrips();
    @Query("SELECT COUNT(t) FROM Trip t WHERE t.status = :status")
    long countByStatus(TripStatus status);
    @Query("SELECT COUNT(t) FROM Trip t WHERE t.createdAt >= :from AND t.createdAt <= :to")
    long countTripsInPeriod(LocalDateTime from, LocalDateTime to);
    @Query("SELECT SUM(t.distanceKm) FROM Trip t WHERE t.status = 'COMPLETED' AND t.completedAt >= :from")
    BigDecimal sumDistanceFromDate(LocalDateTime from);
    @Query("SELECT t FROM Trip t WHERE LOWER(t.tripNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(t.originAddress) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(t.destinationAddress) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Trip> searchTrips(String search, Pageable pageable);
}
