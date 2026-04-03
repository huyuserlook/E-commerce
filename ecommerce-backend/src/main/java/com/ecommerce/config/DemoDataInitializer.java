package com.ecommerce.config;

import com.ecommerce.dto.CategoryDTO;
import com.ecommerce.dto.ProductDTO;
import com.ecommerce.dto.UserDTO;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.DailyStatistics;
import com.ecommerce.entity.Invoice;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.ProductStatistics;
import com.ecommerce.entity.ShoppingCart;
import com.ecommerce.entity.User;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.CartItemRepository;
import com.ecommerce.repository.DailyStatisticsRepository;
import com.ecommerce.repository.InvoiceRepository;
import com.ecommerce.repository.OrderItemRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.ProductStatisticsRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.CategoryService;
import com.ecommerce.service.ProductService;
import com.ecommerce.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DemoDataInitializer {

    private final CategoryService categoryService;
    private final ProductService productService;
    private final UserService userService;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ProductStatisticsRepository productStatisticsRepository;
    private final DailyStatisticsRepository dailyStatisticsRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final InvoiceRepository invoiceRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;

    @Bean
    CommandLineRunner initDemoData() {
        return args -> {
            seedUsers();
            seedCategoriesAndProducts();
            seedCart();
            seedSampleOrderAndStats();
        };
    }

    private void seedUsers() {
        if (userRepository.count() > 0) {
            return;
        }

        userService.createUser(UserDTO.builder()
                .username("customer1")
                .password("123456")
                .email("customer1@ecommerce.local")
                .fullName("Khach Hang Demo")
                .phone("0900000001")
                .address("123 Demo Street")
                .role(User.UserRole.CUSTOMER)
                .build());

        userService.createUser(UserDTO.builder()
                .username("staff1")
                .password("123456")
                .email("staff1@ecommerce.local")
                .fullName("Nhan Vien Demo")
                .phone("0900000002")
                .address("456 Staff Street")
                .role(User.UserRole.STAFF)
                .build());

        userService.createUser(UserDTO.builder()
                .username("admin")
                .password("123456")
                .email("admin@ecommerce.local")
                .fullName("Quan Tri Demo")
                .phone("0900000003")
                .address("789 Admin Street")
                .role(User.UserRole.ADMIN)
                .build());

        log.info("Seeded demo users");
    }

    private void seedCategoriesAndProducts() {
        if (productRepository.count() > 0) {
            return;
        }

        CategoryDTO electronics = categoryService.createCategory(CategoryDTO.builder()
                .name("Dien tu")
                .description("Laptop, chuot, ban phim va phu kien cong nghe")
                .iconUrl("https://images.unsplash.com/photo-1518770660439-4636190af475?w=1200")
                .status(Category.CategoryStatus.ACTIVE)
                .build());

        CategoryDTO fashion = categoryService.createCategory(CategoryDTO.builder()
                .name("Thoi trang")
                .description("Ao quan, giay dep va phu kien thoi trang")
                .iconUrl("https://images.unsplash.com/photo-1441986300917-64674bd600d8?w=1200")
                .status(Category.CategoryStatus.ACTIVE)
                .build());

        CategoryDTO home = categoryService.createCategory(CategoryDTO.builder()
                .name("Gia dung")
                .description("Do dung nha bep, phong khach va trang tri")
                .iconUrl("https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?w=1200")
                .status(Category.CategoryStatus.ACTIVE)
                .build());

        List<ProductDTO> products = List.of(
                ProductDTO.builder()
                        .categoryId(electronics.getId())
                        .name("Laptop Pro 14")
                        .description("Laptop phuc vu hoc tap va lam viec voi hieu nang on dinh.")
                        .price(BigDecimal.valueOf(25990000))
                        .quantityInStock(12)
                        .imageUrl("https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=1200")
                        .build(),
                ProductDTO.builder()
                        .categoryId(electronics.getId())
                        .name("Tai nghe Bluetooth")
                        .description("Tai nghe khong day, chat am can bang, pin su dung ca ngay.")
                        .price(BigDecimal.valueOf(1590000))
                        .quantityInStock(45)
                        .imageUrl("https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=1200")
                        .build(),
                ProductDTO.builder()
                        .categoryId(fashion.getId())
                        .name("Ao khoac denim")
                        .description("Phong cach tre trung, de phoi do trong nhieu hoan canh.")
                        .price(BigDecimal.valueOf(890000))
                        .quantityInStock(25)
                        .imageUrl("https://images.unsplash.com/photo-1521572267360-ee0c2909d518?w=1200")
                        .build(),
                ProductDTO.builder()
                        .categoryId(home.getId())
                        .name("Den ban toi gian")
                        .description("Den ban phong cach hien dai cho goc hoc tap va lam viec.")
                        .price(BigDecimal.valueOf(650000))
                        .quantityInStock(30)
                        .imageUrl("https://images.unsplash.com/photo-1513506003901-1e6a229e2d15?w=1200")
                        .build(),
                ProductDTO.builder()
                        .categoryId(home.getId())
                        .name("Bo chen su 6 mon")
                        .description("Thiet ke thanh lich, phu hop cho bua an gia dinh.")
                        .price(BigDecimal.valueOf(420000))
                        .quantityInStock(18)
                        .imageUrl("https://images.unsplash.com/photo-1464306076886-da185f6a9d05?w=1200")
                        .build()
        );

        products.forEach(productService::createProduct);
        log.info("Seeded demo categories and products");
    }

    private void seedCart() {
        User customer = userRepository.findByUsername("customer1").orElse(null);
        if (customer == null) {
            return;
        }

        ShoppingCart cart = cartRepository.findByUser(customer).orElse(null);
        if (cart == null) {
            return;
        }

        List<Product> products = productRepository.findAll();
        if (products.size() < 2) {
            return;
        }

        Product first = products.get(0);
        Product second = products.get(1);

        if (cartItemRepository.findByCartAndProductId(cart, first.getId()).isPresent()
                || cartItemRepository.findByCartAndProductId(cart, second.getId()).isPresent()) {
            log.info("Skip seed cart because demo cart items already exist");
            return;
        }

        cartItemRepository.save(com.ecommerce.entity.CartItem.builder()
                .cart(cart)
                .product(first)
                .quantity(1)
                .unitPrice(first.getPrice())
                .totalPrice(first.getPrice())
                .build());
        cartItemRepository.save(com.ecommerce.entity.CartItem.builder()
                .cart(cart)
                .product(second)
                .quantity(2)
                .unitPrice(second.getPrice())
                .totalPrice(second.getPrice().multiply(BigDecimal.valueOf(2)))
                .build());
        cart.setTotalItems(3);
        cart.setTotalPrice(first.getPrice().add(second.getPrice().multiply(BigDecimal.valueOf(2))));
        cartRepository.save(cart);
    }

    private void seedSampleOrderAndStats() {
        if (dailyStatisticsRepository.count() == 0) {
            LocalDate today = LocalDate.now();
            dailyStatisticsRepository.save(DailyStatistics.builder()
                    .statDate(today)
                    .totalOrders(4)
                    .newCustomers(2)
                    .totalRevenue(BigDecimal.valueOf(32890000))
                    .build());
            dailyStatisticsRepository.save(DailyStatistics.builder()
                    .statDate(today.minusDays(1))
                    .totalOrders(3)
                    .newCustomers(1)
                    .totalRevenue(BigDecimal.valueOf(12650000))
                    .build());
            dailyStatisticsRepository.save(DailyStatistics.builder()
                    .statDate(today.minusDays(2))
                    .totalOrders(5)
                    .newCustomers(3)
                    .totalRevenue(BigDecimal.valueOf(41800000))
                    .build());
        }

        if (orderRepository.count() == 0) {
            User customer = userRepository.findByUsername("customer1").orElse(null);
            List<Product> products = productRepository.findAll();
            if (customer != null && products.size() >= 2) {
                Order order = orderRepository.save(Order.builder()
                        .orderCode("ORD-DEMO-001")
                        .user(customer)
                        .shippingAddress("123 Demo Street")
                        .shippingPhone("0900000001")
                        .paymentMethod(Order.PaymentMethod.CASH)
                        .paymentStatus(Order.PaymentStatus.UNPAID)
                        .orderStatus(Order.OrderStatus.CONFIRMED)
                        .totalPrice(products.get(0).getPrice().add(products.get(1).getPrice()))
                        .discount(BigDecimal.ZERO)
                        .shippingFee(BigDecimal.valueOf(30000))
                        .finalPrice(products.get(0).getPrice().add(products.get(1).getPrice()).add(BigDecimal.valueOf(30000)))
                        .notes("Don hang mau cho do an")
                        .build());

                OrderItem itemOne = orderItemRepository.save(OrderItem.builder()
                        .order(order)
                        .product(products.get(0))
                        .productName(products.get(0).getName())
                        .quantity(1)
                        .unitPrice(products.get(0).getPrice())
                        .totalPrice(products.get(0).getPrice())
                        .build());
                OrderItem itemTwo = orderItemRepository.save(OrderItem.builder()
                        .order(order)
                        .product(products.get(1))
                        .productName(products.get(1).getName())
                        .quantity(1)
                        .unitPrice(products.get(1).getPrice())
                        .totalPrice(products.get(1).getPrice())
                        .build());
                order.setItems(List.of(itemOne, itemTwo));
                orderRepository.save(order);

                invoiceRepository.save(Invoice.builder()
                        .order(order)
                        .invoiceCode("INV-DEMO-001")
                        .build());
            }
        }

        if (productStatisticsRepository.count() == 0) {
            for (Product product : productRepository.findAll()) {
                productStatisticsRepository.save(ProductStatistics.builder()
                        .product(product)
                        .views(50)
                        .purchases(10)
                        .revenue(product.getPrice().multiply(BigDecimal.TEN))
                        .build());
            }
        }
    }
}
