package com.ecommerce.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.ecommerce.entity.Order;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDTO {
    private Long id;
    private String orderCode;
    private Long userId;
    private String username;
    private BigDecimal totalPrice;
    private BigDecimal discount;
    private BigDecimal shippingFee;
    private BigDecimal finalPrice;
    private String shippingAddress;
    private String shippingPhone;
    private Order.OrderStatus orderStatus;
    private Order.PaymentMethod paymentMethod;
    private Order.PaymentStatus paymentStatus;
    private String notes;
    private LocalDateTime createdAt;
    private List<OrderItemDTO> items;
}