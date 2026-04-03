package com.ecommerce.repository;

import com.ecommerce.entity.ShoppingCart;
import com.ecommerce.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<ShoppingCart, Long> {
    Optional<ShoppingCart> findByUser(User user);

    @Query("""
            SELECT DISTINCT c
            FROM ShoppingCart c
            LEFT JOIN FETCH c.user
            LEFT JOIN FETCH c.items i
            LEFT JOIN FETCH i.product
            WHERE c.user = :user
            """)
    Optional<ShoppingCart> findDetailedByUser(User user);
}
