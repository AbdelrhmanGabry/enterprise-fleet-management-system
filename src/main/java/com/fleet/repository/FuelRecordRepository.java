package com.fleet.repository;
import com.fleet.entity.FuelRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public interface FuelRecordRepository extends JpaRepository<FuelRecord, Long> {
    Page<FuelRecord> findByVehicleId(Long vehicleId, Pageable pageable);
    @Query("SELECT SUM(f.totalCost) FROM FuelRecord f WHERE f.refueledAt >= :from")
    BigDecimal sumFuelCostFromDate(LocalDateTime from);
    @Query("SELECT SUM(f.totalCost) FROM FuelRecord f")
    BigDecimal sumTotalFuelCost();
}
