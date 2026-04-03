package com.ecommerce.controller;

import com.ecommerce.dto.OrderDTO;
import com.ecommerce.dto.ResponseDTO;
import com.ecommerce.service.InvoiceService;
import com.ecommerce.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;
    private final InvoiceService invoiceService;

    @PostMapping
    public ResponseEntity<ResponseDTO<OrderDTO>> createOrder(@RequestParam String username,
                                                             @RequestParam String shippingAddress,
                                                             @RequestParam String shippingPhone,
                                                             @RequestParam String paymentMethod,
                                                             @RequestParam(required = false) String notes) {
        OrderDTO order = orderService.createOrderFromCart(
                username, shippingAddress, shippingPhone, paymentMethod, notes);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ResponseDTO<>("success", "Don hang tao thanh cong", order));
    }

    @GetMapping
    public ResponseEntity<ResponseDTO<List<OrderDTO>>> getUserOrders(@RequestParam String username) {
        return ResponseEntity.ok(ResponseDTO.success(orderService.getUserOrders(username)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseDTO<OrderDTO>> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(ResponseDTO.success(orderService.getOrderById(id)));
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseDTO<List<OrderDTO>>> getAllOrders() {
        return ResponseEntity.ok(ResponseDTO.success(orderService.getAllOrders()));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ResponseDTO<OrderDTO>> updateOrderStatus(@PathVariable Long id,
                                                                   @RequestParam String status) {
        return ResponseEntity.ok(new ResponseDTO<>("success", "Cap nhat thanh cong",
                orderService.updateOrderStatus(id, status)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseDTO<OrderDTO>> cancelOrder(@PathVariable Long id) {
        return ResponseEntity.ok(new ResponseDTO<>("success", "Huy don hang thanh cong",
                orderService.cancelOrder(id)));
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadInvoicePDF(@PathVariable Long id) throws Exception {
        byte[] pdf = invoiceService.generateInvoicePDF(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=invoice_" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

}
