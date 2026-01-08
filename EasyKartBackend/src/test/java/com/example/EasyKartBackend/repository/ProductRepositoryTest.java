package com.easykart.repository;
import com.example.EasyKartBackend.entity.Product;
import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.repository.ProductRepository;
import com.example.EasyKartBackend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
@DataJpaTest
class ProductRepositoryTest {
    @Autowired private ProductRepository productRepository;
    @Autowired private UserRepository userRepository;
    private User seller;
    @BeforeEach
    void setup() {
        seller = new User();
        seller.setUsername("seller");
        seller.setEmail("seller@mail.com");
        seller.setPassword("123");
        userRepository.save(seller);
        Product p1 = new Product();
        p1.setName("Laptop");
        p1.setBrand("HP");
        p1.setCategory("Electronics");
        p1.setPrice(50000d);
        p1.setSeller(seller);
        productRepository.save(p1);
        Product p2 = new Product();
        p2.setName("Laptop Bag");
        p2.setBrand("Wildcraft");
        p2.setCategory("Accessories");
        p2.setPrice(1500d);
        p2.setSeller(seller);
        productRepository.save(p2);
    }
    @Test
    void testFindByCategory() {
        List<Product> list = productRepository.findByCategory("Electronics");
        assertThat(list).hasSize(1);
    }
    @Test
    void testFindByBrand() {
        List<Product> list = productRepository.findByBrand("HP");
        assertThat(list).hasSize(1);
    }
    @Test
    void testFindByNameIgnoreCase() {
        List<Product> list = productRepository.findByNameContainingIgnoreCase("lap");
        assertThat(list).hasSize(2);
    }
    @Test
    void testFindBySeller() {
        List<Product> list = productRepository.findBySeller(seller);
        assertThat(list).hasSize(2);
    }
}