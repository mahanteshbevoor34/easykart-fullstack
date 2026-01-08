package com.example.EasyKartBackend.service;

import com.example.EasyKartBackend.entity.*;
import com.example.EasyKartBackend.entity.Order;
import com.example.EasyKartBackend.repository.CartRepository;
import com.example.EasyKartBackend.repository.OrderRepository;
import com.example.EasyKartBackend.repository.ProductRepository;
import com.example.EasyKartBackend.repository.UserRepository;
import org.junit.jupiter.api.*;

import org.mockito.*;

import java.time.LocalDateTime;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class OrderServiceTest {
    @Mock private OrderRepository orderRepository;
    @Mock private ProductRepository productRepository;
    @Mock private CartRepository cartRepository;
    @Mock private UserRepository userRepository;
    @InjectMocks private OrderService orderService;
    private User user;
    private Product product;
    private CartItem cartItem;
    private Order order;
    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        product = new Product();
        product.setId(10L);
        product.setName("TestProduct");
        product.setQuantity(5);
        product.setPrice(100d);
        cartItem = new CartItem();
        cartItem.setProduct(product);
        cartItem.setQuantity(2);
        order = new Order();
        order.setId(100L);
        order.setUser(user);
        order.setStatus("PLACED");
        order.setPaymentStatus("PAID");
        order.setOrderItems(List.of(new OrderItem(order, product, 2)));
        order.setProducts(List.of(product));
        order.setDeliveryAddress("Address");
        order.setPincode("123456");
        order.setCreatedAt(LocalDateTime.now());
    }
    @Test
    void testPlaceOrder_success() {
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(cartRepository.findByUserId(user.getId())).thenReturn(Optional.of(new Cart()));
        Order saved = orderService.placeOrder(user, List.of(cartItem), "Address", "123456");
        assertNotNull(saved);
        assertEquals("PLACED", saved.getStatus());
        assertEquals("PAID", saved.getPaymentStatus());
        verify(productRepository, times(1)).save(any(Product.class));
        verify(cartRepository).save(any(Cart.class));
        verify(orderRepository).save(any(Order.class));
    }
    @Test
    void testPlaceOrder_outOfStock_throws() {
        product.setQuantity(1); // less than cartItem qty 2
        Exception ex = assertThrows(RuntimeException.class, () -> {
            orderService.placeOrder(user, List.of(cartItem), "Addr", "123456");
        });
        assertTrue(ex.getMessage().contains("out of stock"));
    }
    @Test
    void testCancelOrder_authorized() {
        order.setUser(user);
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        Order cancelled = orderService.cancelOrder(order.getId(), user);
        assertEquals("CANCELLED", cancelled.getStatus());
    }
    @Test
    void testCancelOrder_unauthorized_throws() {
        User otherUser = new User();
        otherUser.setId(99L);
        order.setUser(otherUser);
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            orderService.cancelOrder(order.getId(), user);
        });
        assertEquals("Unauthorized cancellation", ex.getMessage());
    }
    @Test
    void testGetAllOrders() {
        when(orderRepository.findAll()).thenReturn(List.of(order));
        var orders = orderService.getAllOrders();
        assertThat(orders).hasSize(1);
    }
    @Test
    void testGetOrdersByUser() {
        when(orderRepository.findByUser(user)).thenReturn(List.of(order));
        var orders = orderService.getOrdersByUser(user);
        assertThat(orders).hasSize(1);
    }
    @Test
    void testAcceptOrder() {
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        Order accepted = orderService.acceptOrder(order.getId(), user);
        assertEquals("ACCEPTED", accepted.getStatus());
        assertEquals(user, accepted.getDeliveryBoy());
    }
    @Test
    void testCancelAcceptedOrder_authorized() {
        order.setStatus("ACCEPTED");
        order.setDeliveryBoy(user);
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        Order updated = orderService.cancelAcceptedOrder(order.getId(), user);
        assertEquals("PLACED", updated.getStatus());
        assertNull(updated.getDeliveryBoy());
    }
    @Test
    void testCancelAcceptedOrder_unauthorized_throws() {
        User other = new User();
        order.setStatus("PLACED");
        order.setDeliveryBoy(other);
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            orderService.cancelAcceptedOrder(order.getId(), user);
        });
        assertEquals("Not allowed", ex.getMessage());
    }
    // Add more tests for stock update, refund, getOrderDetailsById etc similarly as needed
}