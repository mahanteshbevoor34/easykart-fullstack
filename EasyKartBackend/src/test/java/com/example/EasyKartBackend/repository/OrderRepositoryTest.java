package com.example.EasyKartBackend.repository;
import com.example.EasyKartBackend.entity.Order;
import com.example.EasyKartBackend.entity.Product;
import com.example.EasyKartBackend.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import java.time.LocalDateTime;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;
@DataJpaTest
class OrderRepositoryTest {
    @Autowired private OrderRepository orderRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private ProductRepository productRepository;
    private User user;
    private Product product;
    private Order order;
    @BeforeEach
    void setup() {
        user = new User();
        user.setUsername("abc");
        user.setEmail("abc@mail.com");
        user.setPassword("pass");
        userRepository.save(user);
        product = new Product();
        product.setName("Mobile");
        product.setBrand("Samsung");
        product.setPrice(15000d);
        product.setQuantity(10);
        product.setSeller(user);
        productRepository.save(product);
        order = new Order();
        order.setUser(user);
        order.setProducts(List.of(product));
        order.setPincode("560001");
        order.setStatus("PLACED");
        order.setRazorpayOrderId("raz123");
        order.setCreatedAt(LocalDateTime.now());
        orderRepository.save(order);
    }
    @Test
    void testFindByUser() {
        List<Order> list = orderRepository.findByUser(user);
        assertThat(list).hasSize(1);
    }
    @Test
    void testFindByStatus() {
        List<Order> list = orderRepository.findByStatus("PLACED");
        assertThat(list).hasSize(1);
    }
    @Test
    void testFindByPincodeAndStatus() {
        List<Order> list = orderRepository.findByPincodeAndStatus("560001", "PLACED");
        assertThat(list).hasSize(1);
    }
    @Test
    void testFindByProductSeller() {
        List<Order> list = orderRepository.findByProducts_Seller(user);
        assertThat(list).hasSize(1);
    }
    @Test
    void testFindByRazorpayOrderId() {
        Optional<Order> result = orderRepository.findByRazorpayOrderId("raz123");
        assertThat(result).isPresent();
    }
}