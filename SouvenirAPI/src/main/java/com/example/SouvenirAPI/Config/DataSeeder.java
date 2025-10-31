package com.example.SouvenirAPI.Config;

import com.example.SouvenirAPI.Enums.Role;
import com.example.SouvenirAPI.Models.Category;
import com.example.SouvenirAPI.Models.Product;
import com.example.SouvenirAPI.Models.User;
import com.example.SouvenirAPI.Repository.CategoryRepository;
import com.example.SouvenirAPI.Repository.ProductRepository;
import com.example.SouvenirAPI.Repository.UserRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class DataSeeder {
    private final UserRepository userRepo;
    private final CategoryRepository categoryRepo;
    private final ProductRepository productRepo;
    private final PasswordEncoder encoder;

    @Bean
    CommandLineRunner init() {
        return args -> {
            if (!userRepo.existsByUsername("admin")) {
                User u = new User();
                u.setUsername("admin");
                u.setEmail("tuantang@gmail.com");
                u.setName("TangTuan");
                u.setPhone("0365780987");
                u.setAddress("Thanh Xuân, Hà Nội");
                u.setPasswordHash(encoder.encode("1234"));
                u.setRole(Role.ADMIN);

                userRepo.save(u);
            }

            // Tạo categories mẫu
            if (categoryRepo.count() == 0) {
                Category category1 = new Category();
                category1.setName("Áo thun");
                category1.setDescription("Áo thun nam nữ chất lượng cao");
                categoryRepo.save(category1);

                Category category2 = new Category();
                category2.setName("Quần jeans");
                category2.setDescription("Quần jeans thời trang");
                categoryRepo.save(category2);

                Category category3 = new Category();
                category3.setName("Phụ kiện");
                category3.setDescription("Phụ kiện thời trang");
                categoryRepo.save(category3);
            }

            // Tạo products mẫu
            if (productRepo.count() == 0) {
                Category aoThun = categoryRepo.findByName("Áo thun").orElse(null);
                if (aoThun != null) {
                    Product product1 = new Product();
                    product1.setName("Áo thun basic trắng");
                    product1.setDescription("Áo thun basic màu trắng, chất liệu cotton 100%, thoáng mát và thoải mái");
                    product1.setPrice(new BigDecimal("299000"));
                    product1.setDiscountPrice(new BigDecimal("199000"));
                    product1.setStock(50);
                    product1.setCategory(aoThun);
                    product1.setImageUrl("/img/product-1.jpg");
                    product1.setEventTag("Sale 30%");
                    product1.setDeleted(false);
                    productRepo.save(product1);

                    Product product2 = new Product();
                    product2.setName("Áo thun polo nam");
                    product2.setDescription("Áo thun polo nam cao cấp, thiết kế hiện đại, phù hợp đi làm và dạo phố");
                    product2.setPrice(new BigDecimal("450000"));
                    product2.setStock(30);
                    product2.setCategory(aoThun);
                    product2.setImageUrl("/img/product-2.jpg");
                    product2.setDeleted(false);
                    productRepo.save(product2);
                }

                Category quanJeans = categoryRepo.findByName("Quần jeans").orElse(null);
                if (quanJeans != null) {
                    Product product3 = new Product();
                    product3.setName("Quần jeans skinny");
                    product3.setDescription("Quần jeans skinny form chuẩn, chất liệu denim cao cấp, bền đẹp theo thời gian");
                    product3.setPrice(new BigDecimal("599000"));
                    product3.setDiscountPrice(new BigDecimal("399000"));
                    product3.setStock(25);
                    product3.setCategory(quanJeans);
                    product3.setImageUrl("/img/product-3.jpg");
                    product3.setEventTag("Hot Sale");
                    product3.setDeleted(false);
                    productRepo.save(product3);
                }
            }
        };
    }

}
