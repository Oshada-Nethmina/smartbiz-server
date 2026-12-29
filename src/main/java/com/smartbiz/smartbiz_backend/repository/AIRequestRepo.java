package com.smartbiz.smartbiz_backend.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import com.smartbiz.smartbiz_backend.entity.AIRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AIRequestRepo extends JpaRepository<AIRequest,Long> {
    List<AIRequest> findByBusinessBusinessId(Long businessId);
    List<AIRequest> findByBusinessBusinessIdOrderByCreatedAtDesc(Long businessId);
    long countByDateGreaterThanEqual(LocalDateTime since);

    List<AIRequest> findTop20ByOrderByDateDesc();

    @Query("SELECT r.type, COUNT(r) FROM AIRequest r GROUP BY r.type")
    List<Object[]> countByType();

    @Query("SELECT r.date FROM AIRequest r WHERE r.date >= :since")
    List<LocalDateTime> findDatesSince(@Param("since") LocalDateTime since);

    @Query("SELECT r.business.name, COUNT(r) FROM AIRequest r GROUP BY r.business.businessId, r.business.name ORDER BY COUNT(r) DESC")
    List<Object[]> countByBusiness(Pageable pageable);
}
