package com.fleet.repository;
import com.fleet.entity.Alert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
public interface AlertRepository extends JpaRepository<Alert, Long> {
    Page<Alert> findByIsReadFalseOrderByCreatedAtDesc(Pageable pageable);
    Page<Alert> findByIsResolvedFalseOrderByCreatedAtDesc(Pageable pageable);
    long countByIsReadFalse();
    long countByIsResolvedFalse();
    @Modifying @Query("UPDATE Alert a SET a.isRead = true WHERE a.isRead = false")
    int markAllAsRead();
    List<Alert> findTop10ByOrderByCreatedAtDesc();
    Page<Alert> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
