package com.ecommerce.service;

import com.ecommerce.dto.OrderDTO;
import com.ecommerce.dto.OrderItemDTO;
import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.Invoice;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.ShoppingCart;
import com.ecommerce.entity.User;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.exception.ValidationException;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.InvoiceRepository;
import com.ecommerce.repository.OrderItemRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.util.StringUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final InvoiceRepository invoiceRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public OrderDTO createOrderFromCart(String username, String shippingAddress,
                                        String shippingPhone, String paymentMethod, String notes) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User khong ton tai"));

        ShoppingCart cart = cartRepository.findDetailedByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Gio hang khong ton tai"));

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new ValidationException("Gio hang trong");
        }

        Order order = Order.builder()
                .orderCode(StringUtil.generateOrderCode())
                .user(user)
                .shippingAddress(shippingAddress)
                .shippingPhone(shippingPhone)
                .paymentMethod(parsePaymentMethod(paymentMethod))
                .notes(notes)
                .totalPrice(cart.getTotalPrice())
                .discount(BigDecimal.ZERO)
                .shippingFee(BigDecimal.valueOf(50000))
                .finalPrice(cart.getTotalPrice().add(BigDecimal.valueOf(50000)))
                .paymentStatus(Order.PaymentStatus.UNPAID)
                .orderStatus(Order.OrderStatus.PENDING)
                .build();

        Order savedOrder = orderRepository.save(order);

        for (CartItem cartItem : cart.getItems()) {
            if (cartItem.getProduct() == null) {
                throw new ValidationException("San pham trong gio hang khong hop le");
            }
            orderItemRepository.insertOrderItem(
                    savedOrder.getId(),
                    cartItem.getProduct().getId(),
                    cartItem.getProduct().getName(),
                    cartItem.getQuantity(),
                    cartItem.getUnitPrice(),
                    cartItem.getTotalPrice()
            );
        }

        // Flush native inserts xuong DB, sau do clear Hibernate cache
        // de cac query tiep theo doc duoc du lieu moi nhat tu DB
        entityManager.flush();
        entityManager.clear();

        // Re-fetch order sau clear de lay items vua insert
        Order reloadedOrder = orderRepository.findById(savedOrder.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Don hang khong ton tai"));

        Invoice invoice = Invoice.builder()
                .order(reloadedOrder)
                .invoiceCode(StringUtil.generateInvoiceCode())
                .build();
        invoiceRepository.save(invoice);

        // Re-fetch cart sau clear de thuc su xoa items
        ShoppingCart freshCart = cartRepository.findDetailedByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Gio hang khong ton tai"));
        freshCart.getItems().clear();
        freshCart.setTotalItems(0);
        freshCart.setTotalPrice(BigDecimal.ZERO);
        cartRepository.save(freshCart);

        log.info("Created order {} for user {}", reloadedOrder.getOrderCode(), username);
        return mapToDTO(findOrderEntity(reloadedOrder.getId()));
    }

    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Long id) {
        return mapToDTO(findOrderEntity(id));
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getUserOrders(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User khong ton tai"));

        return orderRepository.findDetailedByUser(user)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAllDetailed()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public OrderDTO updateOrderStatus(Long id, String status) {
        Order order = findOrderEntity(id);
        order.setOrderStatus(parseOrderStatus(status));
        Order updated = orderRepository.save(order);
        log.info("Updated order {} to status {}", updated.getOrderCode(), updated.getOrderStatus());
        return mapToDTO(findOrderEntity(updated.getId()));
    }

    public OrderDTO cancelOrder(Long id) {
        Order order = findOrderEntity(id);

        if (order.getOrderStatus() != Order.OrderStatus.PENDING) {
            throw new ValidationException("Chi co the huy don hang o trang thai PENDING");
        }

        order.setOrderStatus(Order.OrderStatus.CANCELLED);
        Order cancelled = orderRepository.save(order);
        log.info("Cancelled order {}", cancelled.getOrderCode());
        return mapToDTO(findOrderEntity(cancelled.getId()));
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByDateRange(LocalDateTime start, LocalDateTime end) {
        return orderRepository.findDetailedByCreatedAtBetween(start, end)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private Order findOrderEntity(Long id) {
        return orderRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Don hang khong ton tai"));
    }

    private Order.OrderStatus parseOrderStatus(String status) {
        try {
            return Order.OrderStatus.valueOf(status.toUpperCase(Locale.ROOT));
        } catch (Exception ex) {
            throw new ValidationException("Trang thai don hang khong hop le", ex);
        }
    }

    private Order.PaymentMethod parsePaymentMethod(String paymentMethod) {
        try {
            return Order.PaymentMethod.valueOf(paymentMethod.toUpperCase(Locale.ROOT));
        } catch (Exception ex) {
            throw new ValidationException("Phuong thuc thanh toan khong hop le", ex);
        }
    }

    private OrderDTO mapToDTO(Order order) {
        List<OrderItemDTO> items = order.getItems().stream()
                .map(this::mapItemToDTO)
                .collect(Collectors.toList());

        return OrderDTO.builder()
                .id(order.getId())
                .orderCode(order.getOrderCode())
                .userId(order.getUser().getId())
                .username(order.getUser().getUsername())
                .totalPrice(order.getTotalPrice())
                .discount(order.getDiscount())
                .shippingFee(order.getShippingFee())
                .finalPrice(order.getFinalPrice())
                .shippingAddress(order.getShippingAddress())
                .shippingPhone(order.getShippingPhone())
                .orderStatus(order.getOrderStatus())
                .paymentMethod(order.getPaymentMethod())
                .paymentStatus(order.getPaymentStatus())
                .notes(order.getNotes())
                .createdAt(order.getCreatedAt())
                .items(items)
                .build();
    }

    private OrderItemDTO mapItemToDTO(OrderItem item) {
        return OrderItemDTO.builder()
                .id(item.getId())
                .productId(item.getProduct() != null ? item.getProduct().getId() : null)
                .productName(item.getProductName())
                .productImage(item.getProduct() != null ? item.getProduct().getImageUrl() : null)
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .totalPrice(item.getTotalPrice())
                .build();
    }
}