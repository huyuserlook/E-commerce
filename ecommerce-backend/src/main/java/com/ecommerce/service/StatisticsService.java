package com.ecommerce.service;

import com.ecommerce.entity.DailyStatistics;
import com.ecommerce.entity.ProductStatistics;
import com.ecommerce.repository.DailyStatisticsRepository;
import com.ecommerce.repository.ProductStatisticsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class StatisticsService {

    private final DailyStatisticsRepository dailyStatsRepository;
    private final ProductStatisticsRepository productStatsRepository;

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        LocalDate today = LocalDate.now();
        DailyStatistics todayStats = dailyStatsRepository.findByStatDate(today)
                .orElseGet(() -> DailyStatistics.builder().statDate(today).build());

        stats.put("todayOrders", todayStats.getTotalOrders());
        stats.put("todayRevenue", todayStats.getTotalRevenue());
        stats.put("newCustomers", todayStats.getNewCustomers());

        LocalDate weekAgo = today.minusDays(7);
        List<DailyStatistics> weeklyStats = dailyStatsRepository.findByDateRange(weekAgo, today);

        int weeklyOrders = weeklyStats.stream()
                .mapToInt(item -> item.getTotalOrders() != null ? item.getTotalOrders() : 0)
                .sum();
        BigDecimal weeklyRevenue = weeklyStats.stream()
                .map(item -> item.getTotalRevenue() != null ? item.getTotalRevenue() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        stats.put("weeklyOrders", weeklyOrders);
        stats.put("weeklyRevenue", weeklyRevenue);

        List<ProductStatistics> topProducts = productStatsRepository.findTopProductsByRevenue();
        stats.put("topProducts", topProducts.subList(0, Math.min(5, topProducts.size())));

        return stats;
    }

    public List<DailyStatistics> getRevenueByDateRange(LocalDate startDate, LocalDate endDate) {
        return dailyStatsRepository.findByDateRange(startDate, endDate);
    }

    public List<ProductStatistics> getTopProductsByRevenue(int limit) {
        return productStatsRepository.findTopProductsByRevenue()
                .stream()
                .limit(limit)
                .toList();
    }

    public List<ProductStatistics> getTopProductsByPurchases(int limit) {
        return productStatsRepository.findTopProductsByPurchases()
                .stream()
                .limit(limit)
                .toList();
    }

    public Map<String, Object> getMonthlyStats(int month, int year) {
        Map<String, Object> stats = new HashMap<>();

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);
        List<DailyStatistics> monthlyData = dailyStatsRepository.findByDateRange(startDate, endDate);

        int totalOrders = monthlyData.stream()
                .mapToInt(item -> item.getTotalOrders() != null ? item.getTotalOrders() : 0)
                .sum();
        BigDecimal totalRevenue = monthlyData.stream()
                .map(item -> item.getTotalRevenue() != null ? item.getTotalRevenue() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        stats.put("month", month);
        stats.put("year", year);
        stats.put("totalOrders", totalOrders);
        stats.put("totalRevenue", totalRevenue);
        stats.put("dailyData", monthlyData);

        return stats;
    }
}
