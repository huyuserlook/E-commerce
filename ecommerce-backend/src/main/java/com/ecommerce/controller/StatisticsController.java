package com.ecommerce.controller;

import com.ecommerce.dto.ResponseDTO;
import com.ecommerce.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/dashboard")
    public ResponseEntity<ResponseDTO<Map<String, Object>>> getDashboardStats() {
        return ResponseEntity.ok(ResponseDTO.success(statisticsService.getDashboardStats()));
    }

    @GetMapping("/revenue")
    public ResponseEntity<ResponseDTO<?>> getRevenueByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(ResponseDTO.success(
                statisticsService.getRevenueByDateRange(startDate, endDate)));
    }

    @GetMapping("/products/top-revenue")
    public ResponseEntity<ResponseDTO<?>> getTopProductsByRevenue(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ResponseDTO.success(
                statisticsService.getTopProductsByRevenue(limit)));
    }

    @GetMapping("/products/top-purchases")
    public ResponseEntity<ResponseDTO<?>> getTopProductsByPurchases(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ResponseDTO.success(
                statisticsService.getTopProductsByPurchases(limit)));
    }

    @GetMapping("/monthly")
    public ResponseEntity<ResponseDTO<Map<String, Object>>> getMonthlyStats(@RequestParam int month,
                                                                            @RequestParam int year) {
        return ResponseEntity.ok(ResponseDTO.success(statisticsService.getMonthlyStats(month, year)));
    }
}
