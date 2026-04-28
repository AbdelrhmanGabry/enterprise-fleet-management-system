package com.fleet.repository;
import com.fleet.entity.LocationHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
public interface LocationHistoryRepository extends JpaRepository<LocationHistory, Long> {
    List<LocationHistory> findByVehicleIdAndRecordedAtBetweenOrderByRecordedAtAsc(Long vehicleId, LocalDateTime from, LocalDateTime to);
    Page<LocationHistory> findByVehicleIdOrderByRecordedAtDesc(Long vehicleId, Pageable pageable);
}
