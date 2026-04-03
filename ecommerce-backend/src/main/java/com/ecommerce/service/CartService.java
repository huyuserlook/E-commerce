package com.ecommerce.service;

import com.ecommerce.dto.CartDTO;
import com.ecommerce.dto.CartItemDTO;
import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.ShoppingCart;
import com.ecommerce.entity.User;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.CartItemRepository;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.util.MediaUrlUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartDTO getCart(String username) {
        User user = findUser(username);
        return mapToDTO(getOrCreateCart(user));
    }

    public CartDTO addToCart(String username, Long productId, Integer quantity) {
        User user = findUser(username);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("San pham khong ton tai"));

        ShoppingCart cart = getOrCreateCart(user);
        CartItem existingItem = cartItemRepository.findByCartAndProductId(cart, productId).orElse(null);

        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
            existingItem.setTotalPrice(existingItem.getUnitPrice()
                    .multiply(BigDecimal.valueOf(existingItem.getQuantity())));
            cartItemRepository.save(existingItem);
        } else {
            cartItemRepository.save(CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(quantity)
                    .unitPrice(product.getPrice())
                    .totalPrice(product.getPrice().multiply(BigDecimal.valueOf(quantity)))
                    .build());
        }

        ShoppingCart refreshedCart = getOrCreateCart(user);
        updateCartTotals(refreshedCart);
        ShoppingCart savedCart = cartRepository.save(refreshedCart);
        log.info("Them san pham vao gio: {}", product.getName());
        return mapToDTO(savedCart);
    }

    // FIX: Dùng deleteById trực tiếp thay vì tìm trong list (tránh Hibernate cache bug)
    public CartDTO removeFromCart(String username, Long cartItemId) {
        User user = findUser(username);

        if (!cartItemRepository.existsById(cartItemId)) {
            throw new ResourceNotFoundException("Item khong ton tai");
        }

        cartItemRepository.deleteById(cartItemId);
        cartItemRepository.flush(); // Flush ngay để Hibernate cập nhật DB

        ShoppingCart refreshedCart = getOrCreateCart(user);
        updateCartTotals(refreshedCart);
        cartRepository.save(refreshedCart);
        log.info("Xoa item {} khoi gio", cartItemId);
        return mapToDTO(refreshedCart);
    }

    public CartDTO updateCartItem(String username, Long cartItemId, Integer quantity) {
        User user = findUser(username);
        ShoppingCart cart = getOrCreateCart(user);

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Item khong ton tai"));

        item.setQuantity(quantity);
        item.setTotalPrice(item.getUnitPrice().multiply(BigDecimal.valueOf(quantity)));
        cartItemRepository.save(item);

        ShoppingCart refreshedCart = getOrCreateCart(user);
        updateCartTotals(refreshedCart);
        ShoppingCart savedCart = cartRepository.save(refreshedCart);
        log.info("Cap nhat so luong item");
        return mapToDTO(savedCart);
    }

    public void clearCart(String username) {
        User user = findUser(username);
        ShoppingCart cart = getOrCreateCart(user);

        cart.getItems().clear();
        cart.setTotalItems(0);
        cart.setTotalPrice(BigDecimal.ZERO);
        cartRepository.save(cart);
        log.info("Xoa toan bo gio hang");
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User khong ton tai"));
    }

    private ShoppingCart getOrCreateCart(User user) {
        return cartRepository.findDetailedByUser(user)
                .orElseGet(() -> cartRepository.save(ShoppingCart.builder()
                        .user(user)
                        .totalItems(0)
                        .totalPrice(BigDecimal.ZERO)
                        .build()));
    }

    private void updateCartTotals(ShoppingCart cart) {
        int totalItems = 0;
        BigDecimal totalPrice = BigDecimal.ZERO;

        for (CartItem item : cart.getItems()) {
            totalItems += item.getQuantity();
            totalPrice = totalPrice.add(item.getTotalPrice());
        }

        cart.setTotalItems(totalItems);
        cart.setTotalPrice(totalPrice);
    }

    private CartDTO mapToDTO(ShoppingCart cart) {
        List<CartItemDTO> items = cart.getItems().stream()
                .map(this::mapItemToDTO)
                .collect(Collectors.toList());

        return CartDTO.builder()
                .id(cart.getId())
                .totalItems(cart.getTotalItems())
                .totalPrice(cart.getTotalPrice())
                .items(items)
                .build();
    }

    private CartItemDTO mapItemToDTO(CartItem item) {
        return CartItemDTO.builder()
                .id(item.getId())
                .productId(item.getProduct() != null ? item.getProduct().getId() : null)
                .productName(item.getProduct() != null ? item.getProduct().getName() : "San pham")
                .productImage(MediaUrlUtil.productImageOrDefault(
                        item.getProduct() != null ? item.getProduct().getImageUrl() : null))
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .totalPrice(item.getTotalPrice())
                .build();
    }
}