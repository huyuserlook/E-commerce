package com.ecommerce.repository;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrder(Order order);

    @Modifying
    @Query(value = """
            INSERT INTO order_items (
                order_id,
                product_id,
                product_name,
                quantity,
                unit_price,
                total_price,
                created_at
            ) VALUES (
                :orderId,
                :productId,
                :productName,
                :quantity,
                :unitPrice,
                :totalPrice,
                CURRENT_TIMESTAMP
            )
            """, nativeQuery = true)
    void insertOrderItem(
            @Param("orderId") Long orderId,
            @Param("productId") Long productId,
            @Param("productName") String productName,
            @Param("quantity") Integer quantity,
            @Param("unitPrice") BigDecimal unitPrice,
            @Param("totalPrice") BigDecimal totalPrice
    );
}
