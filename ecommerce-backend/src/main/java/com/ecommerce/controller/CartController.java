package com.ecommerce.controller;

import com.ecommerce.dto.CartDTO;
import com.ecommerce.dto.ResponseDTO;
import com.ecommerce.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<ResponseDTO<CartDTO>> getCart(@RequestParam(defaultValue = "customer1") String username) {
        return ResponseEntity.ok(ResponseDTO.success(cartService.getCart(username)));
    }

    @PostMapping("/items")
    public ResponseEntity<ResponseDTO<CartDTO>> addItem(@RequestBody Map<String, Object> payload) {
        String username = String.valueOf(payload.getOrDefault("username", "customer1"));
        Long productId = Long.valueOf(String.valueOf(payload.get("productId")));
        Integer quantity = Integer.valueOf(String.valueOf(payload.getOrDefault("quantity", 1)));
        return ResponseEntity.ok(new ResponseDTO<>("success", "Them vao gio hang thanh cong",
                cartService.addToCart(username, productId, quantity)));
    }

    @PutMapping("/items/{cartItemId}")
    public ResponseEntity<ResponseDTO<CartDTO>> updateItem(@PathVariable Long cartItemId,
                                                           @RequestBody Map<String, Object> payload) {
        String username = String.valueOf(payload.getOrDefault("username", "customer1"));
        Integer quantity = Integer.valueOf(String.valueOf(payload.getOrDefault("quantity", 1)));
        return ResponseEntity.ok(new ResponseDTO<>("success", "Cap nhat gio hang thanh cong",
                cartService.updateCartItem(username, cartItemId, quantity)));
    }

    @DeleteMapping("/items/{cartItemId}")
    public ResponseEntity<ResponseDTO<CartDTO>> removeItem(@PathVariable Long cartItemId,
                                                           @RequestParam(defaultValue = "customer1") String username) {
        return ResponseEntity.ok(new ResponseDTO<>("success", "Xoa san pham thanh cong",
                cartService.removeFromCart(username, cartItemId)));
    }

    @DeleteMapping("/clear")
    public ResponseEntity<ResponseDTO<Void>> clearCart(@RequestParam(defaultValue = "customer1") String username) {
        cartService.clearCart(username);
        return ResponseEntity.ok(new ResponseDTO<>("success", "Da xoa toan bo gio hang", null));
    }
}
