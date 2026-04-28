package com.fleet.repository;
import com.fleet.entity.MaintenanceRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
public interface MaintenanceRecordRepository extends JpaRepository<MaintenanceRecord, Long> {
    Page<MaintenanceRecord> findByVehicleId(Long vehicleId, Pageable pageable);
    @Query("SELECT SUM(m.cost) FROM MaintenanceRecord m WHERE m.vehicle.id = :vehicleId")
    BigDecimal sumCostByVehicleId(Long vehicleId);
    @Query("SELECT SUM(m.cost) FROM MaintenanceRecord m")
    BigDecimal sumTotalCost();
}
