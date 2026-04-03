package com.ecommerce.repository;

import com.ecommerce.entity.DailyStatistics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailyStatisticsRepository extends JpaRepository<DailyStatistics, Long> {
    Optional<DailyStatistics> findByStatDate(LocalDate date);

    @Query("SELECT ds FROM DailyStatistics ds WHERE ds.statDate BETWEEN :startDate AND :endDate ORDER BY ds.statDate ASC")
    List<DailyStatistics> findByDateRange(@Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate);
}
