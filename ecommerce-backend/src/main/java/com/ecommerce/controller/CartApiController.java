package com.ecommerce.controller;

import com.ecommerce.dto.CartDTO;
import com.ecommerce.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartApiController {

    private final CartService cartService;

    /**
     * GET /api/cart/summary
     * Trả về toàn bộ CartDTO (items + totalItems + totalPrice) dưới dạng JSON.
     * Dùng cho navbar badge + popup mini giỏ hàng.
     */
    @GetMapping("/summary")
    public ResponseEntity<?> cartSummary() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null
                || !auth.isAuthenticated()
                || auth instanceof AnonymousAuthenticationToken) {
            return ResponseEntity.ok(Map.of(
                    "totalItems", 0,
                    "totalPrice", 0,
                    "items", List.of()
            ));
        }
        CartDTO cart = cartService.getCart(auth.getName());
        return ResponseEntity.ok(cart);
    }

    /**
     * POST /api/cart/add?productId=X&quantity=Y
     * Thêm sản phẩm vào giỏ, trả về CartDTO mới nhất.
     * Dùng cho AJAX từ trang chi tiết sản phẩm (không redirect).
     */
    @PostMapping("/add")
    public ResponseEntity<?> addToCart(
            @RequestParam Long productId,
            @RequestParam(defaultValue = "1") Integer quantity) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null
                || !auth.isAuthenticated()
                || auth instanceof AnonymousAuthenticationToken) {
            return ResponseEntity.status(401).body(Map.of("error", "Chua dang nhap"));
        }

        CartDTO cart = cartService.addToCart(auth.getName(), productId, quantity);
        return ResponseEntity.ok(cart);
    }
}