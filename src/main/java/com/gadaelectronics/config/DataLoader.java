package com.gadaelectronics.config;

import com.gadaelectronics.entity.Cart;
import com.gadaelectronics.entity.Product;
import com.gadaelectronics.entity.Role;
import com.gadaelectronics.entity.User;
import com.gadaelectronics.repository.CartRepository;
import com.gadaelectronics.repository.ProductRepository;
import com.gadaelectronics.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        seedAdmin();
        seedProducts();
    }

    private void seedAdmin() {
        String adminEmail = "admin@gadaelectronics.com";
        if (userRepository.existsByEmail(adminEmail)) return;

        User admin = User.builder()
                .name("Admin")
                .email(adminEmail)
                .password(passwordEncoder.encode("Admin@123"))
                .phone("0000000000")
                .age(30)
                .role(Role.ADMIN)
                .build();
        User saved = userRepository.save(admin);
        cartRepository.save(Cart.builder().user(saved).build());
    }

    private void seedProducts() {
        if (productRepository.count() > 0) return;

        List<Product> products = List.of(
                Product.builder()
                        .name("Gada Smart TV 55\" 4K")
                        .brand("Gada")
                        .price(new BigDecimal("49999.00"))
                        .category("TV")
                        .imageUrl("https://example.com/images/tv.jpg")
                        .description("55-inch 4K UHD Smart TV with HDR.")
                        .build(),
                Product.builder()
                        .name("Noise-Canceling Headphones Pro")
                        .brand("SonicX")
                        .price(new BigDecimal("8999.00"))
                        .category("Audio")
                        .imageUrl("https://example.com/images/headphones.jpg")
                        .description("Over-ear ANC headphones with 40h battery.")
                        .build(),
                Product.builder()
                        .name("Laptop 14\" i7 16GB")
                        .brand("ByteBook")
                        .price(new BigDecimal("74999.00"))
                        .category("Laptop")
                        .imageUrl("https://example.com/images/laptop.jpg")
                        .description("14-inch lightweight laptop for productivity.")
                        .build()
        );

        productRepository.saveAll(products);
    }
}

