package com.ecommerce.repository;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser(User user);

    Optional<Order> findByOrderCode(String orderCode);

    List<Order> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    @Query("""
            SELECT DISTINCT o
            FROM Order o
            JOIN FETCH o.user
            LEFT JOIN FETCH o.items i
            LEFT JOIN FETCH i.product
            WHERE o.id = :id
            """)
    Optional<Order> findDetailedById(Long id);

    @Query("""
            SELECT DISTINCT o
            FROM Order o
            JOIN FETCH o.user
            LEFT JOIN FETCH o.items i
            LEFT JOIN FETCH i.product
            WHERE o.user = :user
            ORDER BY o.createdAt DESC
            """)
    List<Order> findDetailedByUser(User user);

    @Query("""
            SELECT DISTINCT o
            FROM Order o
            JOIN FETCH o.user
            LEFT JOIN FETCH o.items i
            LEFT JOIN FETCH i.product
            ORDER BY o.createdAt DESC
            """)
    List<Order> findAllDetailed();

    @Query("""
            SELECT DISTINCT o
            FROM Order o
            JOIN FETCH o.user
            LEFT JOIN FETCH o.items i
            LEFT JOIN FETCH i.product
            WHERE o.createdAt BETWEEN :start AND :end
            ORDER BY o.createdAt DESC
            """)
    List<Order> findDetailedByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}
