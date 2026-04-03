package com.ecommerce.controller;

import com.ecommerce.dto.CartDTO;
import com.ecommerce.dto.OrderDTO;
import com.ecommerce.dto.ProductDTO;
import com.ecommerce.dto.UserDTO;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.User;
import com.ecommerce.service.CartService;
import com.ecommerce.service.CategoryService;
import com.ecommerce.service.FileUploadService;
import com.ecommerce.service.OrderService;
import com.ecommerce.service.ProductService;
import com.ecommerce.service.StatisticsService;
import com.ecommerce.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class WebController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final CartService cartService;
    private final OrderService orderService;
    private final UserService userService;
    private final StatisticsService statisticsService;
    private final FileUploadService fileUploadService;

    @ModelAttribute
    public void populateCommon(Model model) {
        Optional<UserDTO> user = resolveAuthenticatedUser();
        model.addAttribute("currentDemoUser", user.orElse(null));
        model.addAttribute("demoUsername", user.map(UserDTO::getUsername).orElse(null));
    }

    @GetMapping("/")
    public String index(Model model) {
        List<ProductDTO> products = productService.getActiveProducts();
        model.addAttribute("featuredProducts", products.stream().limit(6).toList());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("title", "Trang chu");
        return "index";
    }

    @GetMapping("/products")
    public String productList(@RequestParam(required = false) String keyword,
                              @RequestParam(required = false) Long categoryId,
                              Model model) {
        List<ProductDTO> products;
        if (keyword != null && !keyword.isBlank()) {
            products = productService.searchProducts(keyword);
        } else if (categoryId != null) {
            products = productService.getProductsByCategory(categoryId);
        } else {
            products = productService.getAllProducts();
        }

        model.addAttribute("products", products);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("keyword", keyword);
        model.addAttribute("title", "Danh sach san pham");
        return "product-list";
    }

    @GetMapping("/products/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        ProductDTO product = productService.getProductById(id);
        model.addAttribute("product", product);
        model.addAttribute("relatedProducts", productService.getActiveProducts().stream()
                .filter(item -> !item.getId().equals(id))
                .limit(4)
                .toList());
        model.addAttribute("title", "Chi tiet san pham");
        return "product-detail";
    }

    @GetMapping("/login")
    public String login(Model model, @RequestParam(value = "error", required = false) String error) {
        model.addAttribute("title", "Dang nhap");
        model.addAttribute("loginError", error != null);
        return "login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("title", "Dang ky");
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(@RequestParam String username,
                                 @RequestParam String password,
                                 @RequestParam String email,
                                 @RequestParam String fullName,
                                 @RequestParam(required = false) String phone,
                                 @RequestParam(required = false) String address,
                                 @RequestParam(required = false) String avatarUrl,
                                 RedirectAttributes redirectAttributes) {
        try {
            userService.createUser(UserDTO.builder()
                    .username(username)
                    .password(password)
                    .email(email)
                    .fullName(fullName)
                    .phone(phone)
                    .address(address)
                    .avatarUrl(avatarUrl)
                    .role(User.UserRole.CUSTOMER)
                    .status(User.UserStatus.ACTIVE)
                    .build());
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            redirectAttributes.addFlashAttribute("registerUsername", username);
            redirectAttributes.addFlashAttribute("registerEmail", email);
            redirectAttributes.addFlashAttribute("registerFullName", fullName);
            redirectAttributes.addFlashAttribute("registerPhone", phone);
            redirectAttributes.addFlashAttribute("registerAddress", address);
            redirectAttributes.addFlashAttribute("registerAvatarUrl", avatarUrl);
            return "redirect:/register";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Dang ky thanh cong. Ban co the dang nhap ngay.");
        return "redirect:/login";
    }

    // ==================== CART ====================

    @GetMapping("/cart")
    public String cart(Model model) {
        CartDTO cart = cartService.getCart(requireUsername());
        model.addAttribute("cart", cart);
        model.addAttribute("title", "Gio hang");
        return "cart";
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long productId,
                            @RequestParam(defaultValue = "1") Integer quantity,
                            RedirectAttributes redirectAttributes) {
        cartService.addToCart(requireUsername(), productId, quantity);
        redirectAttributes.addFlashAttribute("successMessage", "Da them san pham vao gio hang");
        return "redirect:/cart";
    }

    @PostMapping("/cart/items/{cartItemId}/update")
    public String updateCartItem(@PathVariable Long cartItemId,
                                 @RequestParam Integer quantity,
                                 RedirectAttributes redirectAttributes) {
        cartService.updateCartItem(requireUsername(), cartItemId, quantity);
        redirectAttributes.addFlashAttribute("successMessage", "Da cap nhat gio hang");
        return "redirect:/cart";
    }

    @PostMapping("/cart/items/{cartItemId}/remove")
    public String removeCartItem(@PathVariable Long cartItemId,
                                 RedirectAttributes redirectAttributes) {
        cartService.removeFromCart(requireUsername(), cartItemId);
        redirectAttributes.addFlashAttribute("successMessage", "Da xoa san pham khoi gio hang");
        return "redirect:/cart";
    }

    @PostMapping("/cart/clear")
    public String clearCart(RedirectAttributes redirectAttributes) {
        cartService.clearCart(requireUsername());
        redirectAttributes.addFlashAttribute("successMessage", "Da xoa toan bo gio hang");
        return "redirect:/cart";
    }

    // ==================== ORDER ====================

    @GetMapping("/order")
    public String order(Model model) {
        String username = requireUsername();
        CartDTO cart = cartService.getCart(username);
        model.addAttribute("cart", cart);
        model.addAttribute("customer", userService.getUserByUsername(username));
        model.addAttribute("paymentMethods", Order.PaymentMethod.values());
        model.addAttribute("title", "Dat hang");
        return "order";
    }

    @GetMapping("/orders")
    public String myOrders(Model model) {
        model.addAttribute("orders", orderService.getUserOrders(requireUsername()));
        model.addAttribute("title", "Don hang cua toi");
        return "my-orders";
    }

    @PostMapping("/order")
    public String createOrder(@RequestParam String shippingAddress,
                              @RequestParam String shippingPhone,
                              @RequestParam String paymentMethod,
                              @RequestParam(required = false) String notes,
                              RedirectAttributes redirectAttributes) {
        OrderDTO created = orderService.createOrderFromCart(
                requireUsername(), shippingAddress, shippingPhone, paymentMethod, notes);
        redirectAttributes.addFlashAttribute("order", created);
        return "redirect:/order/success";
    }

    @GetMapping("/order/success")
    public String orderSuccess(Model model) {
        if (!model.containsAttribute("order")) {
            return "redirect:/";
        }
        model.addAttribute("title", "Dat hang thanh cong");
        return "order-success";
    }

    // ==================== PROFILE ====================

    @GetMapping("/profile")
    public String profile(Model model) {
        String username = requireUsername();
        model.addAttribute("orders", orderService.getUserOrders(username));
        model.addAttribute("title", "Ho so cua toi");
        return "profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam String fullName,
                                @RequestParam String email,
                                @RequestParam(required = false) String phone,
                                @RequestParam(required = false) String address,
                                RedirectAttributes redirectAttributes) {
        String username = requireUsername();
        UserDTO current = userService.getUserByUsername(username);
        try {
            userService.updateUser(current.getId(), UserDTO.builder()
                    .fullName(fullName)
                    .email(email)
                    .phone(phone)
                    .address(address)
                    .build());
            redirectAttributes.addFlashAttribute("successMessage", "Cap nhat thong tin thanh cong!");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/profile/change-password")
    public String changePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 RedirectAttributes redirectAttributes) {
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mat khau xac nhan khong khop!");
            return "redirect:/profile";
        }
        try {
            userService.changePassword(requireUsername(), currentPassword, newPassword);
            redirectAttributes.addFlashAttribute("successMessage", "Doi mat khau thanh cong!");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/profile";
    }

    // ==================== ADMIN ====================

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        Map<String, Object> stats = statisticsService.getDashboardStats();
        int totalProducts = productService.getAllProducts().size();
        int totalUsers = userService.getAllUsers().size();
        int totalOrders = orderService.getAllOrders().size();
        stats.put("totalProducts", totalProducts);
        stats.put("totalUsers", totalUsers);
        stats.put("totalOrders", totalOrders);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        model.addAttribute("adminName", auth != null ? auth.getName() : "");
        model.addAttribute("stats", stats);
        model.addAttribute("totalProducts", totalProducts);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("recentOrders", orderService.getAllOrders().stream().limit(8).toList());
        model.addAttribute("title", "Admin Dashboard");
        return "admin/dashboard";
    }

    @GetMapping("/admin/products")
    public String adminProducts(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("title", "Quan ly san pham");
        return "admin/products";
    }

    @GetMapping("/admin/products/new")
    public String adminProductNew(Model model) {
        model.addAttribute("product", ProductDTO.builder().quantityInStock(0).price(BigDecimal.ZERO).build());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("title", "Them san pham");
        return "admin/products-form";
    }

    @GetMapping("/admin/products/{id}/edit")
    public String adminProductEdit(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.getProductById(id));
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("title", "Cap nhat san pham");
        return "admin/products-form";
    }

    @PostMapping("/admin/products/save")
    public String saveProduct(@RequestParam(required = false) Long id,
                              @RequestParam Long categoryId,
                              @RequestParam String name,
                              @RequestParam String description,
                              @RequestParam BigDecimal price,
                              @RequestParam Integer quantityInStock,
                              @RequestParam(required = false) MultipartFile imageFile,
                              RedirectAttributes redirectAttributes) throws IOException {
        String imageUrl = null;
        if (imageFile != null && !imageFile.isEmpty()) {
            imageUrl = "/uploads/" + fileUploadService.uploadFile(imageFile);
        }

        ProductDTO payload = ProductDTO.builder()
                .categoryId(categoryId)
                .name(name)
                .description(description)
                .price(price)
                .quantityInStock(quantityInStock)
                .imageUrl(imageUrl)
                .build();

        if (id == null) {
            productService.createProduct(payload);
            redirectAttributes.addFlashAttribute("successMessage", "Da tao san pham moi");
        } else {
            productService.updateProduct(id, payload);
            redirectAttributes.addFlashAttribute("successMessage", "Da cap nhat san pham");
        }

        return "redirect:/admin/products";
    }

    @PostMapping("/admin/products/{id}/delete")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.deleteProduct(id);
        redirectAttributes.addFlashAttribute("successMessage", "Da xoa san pham");
        return "redirect:/admin/products";
    }

    @GetMapping("/admin/users")
    public String adminUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("title", "Quan ly nguoi dung");
        return "admin/users";
    }

    @GetMapping("/admin/orders")
    public String adminOrders(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        model.addAttribute("statuses", Order.OrderStatus.values());
        model.addAttribute("title", "Quan ly don hang");
        return "admin/orders";
    }

    @PostMapping("/admin/orders/{id}/status")
    public String updateOrderStatus(@PathVariable Long id,
                                    @RequestParam String status,
                                    RedirectAttributes redirectAttributes) {
        orderService.updateOrderStatus(id, status);
        redirectAttributes.addFlashAttribute("successMessage", "Da cap nhat trang thai don hang");
        return "redirect:/admin/orders";
    }

    @GetMapping("/access-denied")
    public String accessDenied(Model model) {
        model.addAttribute("title", "Khong co quyen");
        return "access-denied";
    }

    private Optional<UserDTO> resolveAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        try {
            return Optional.of(userService.getUserByUsername(authentication.getName()));
        } catch (RuntimeException ignored) {
            return Optional.empty();
        }
    }

    private String requireUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new IllegalStateException("Yeu cau dang nhap");
        }
        return authentication.getName();
    }
}