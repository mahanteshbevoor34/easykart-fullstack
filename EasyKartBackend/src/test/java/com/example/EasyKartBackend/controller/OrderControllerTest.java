package com.example.EasyKartBackend.controller;
import com.example.EasyKartBackend.dto.OrderDTO;
import com.example.EasyKartBackend.dto.PlaceOrderDTO;
import com.example.EasyKartBackend.entity.Order;
import com.example.EasyKartBackend.entity.OrderItem;
import com.example.EasyKartBackend.entity.Product;
import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.exception.ResourceNotFoundException;
import com.example.EasyKartBackend.service.OrderService;
import com.example.EasyKartBackend.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
class OrderControllerTest {
    @Mock private OrderService orderService;
    @Mock private UserService userService;
    @Mock private ProductRepository productRepository;
    @InjectMocks private OrderController orderController;
    private User user;
    private Principal principal;
    /** Utility: Always create a fully initialized Order for test safety. */
    private Order mockOrder(Long id) {
        Order o = new Order();
        o.setId(id);
        o.setStatus("PLACED");
        o.setTotalAmount(99.99);
        o.setDeliveryAddress("Addr");
        o.setPincode("123456");
        o.setCreatedAt(LocalDateTime.now());
        o.setProducts(new ArrayList<>());
        o.setOrderItems(new ArrayList<>());
        // Fill product summaries for DTO mapping if needed
        Product prod = new Product();
        prod.setId(99L);
        prod.setName("prod");
        prod.setPrice(19.99);
        o.getProducts().add(prod);
        // Add OrderItem if DTO needs it
        OrderItem item = new OrderItem();
        item.setId(1L);
        item.setQuantity(1);
        item.setProduct(prod);
        item.setOrder(o);
        o.getOrderItems().add(item);
        return o;
    }
    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        user = new User();
        user.setId(1L);
        user.setUsername("johndoe");
        principal = () -> user.getUsername();
    }
    @Test
    void placeOrder_success() {
        PlaceOrderDTO dto = new PlaceOrderDTO();
        PlaceOrderDTO.ProductWithQty item = new PlaceOrderDTO.ProductWithQty();
        item.setProductId(101L);
        item.setQuantity(2);
        dto.setProducts(List.of(item));
        dto.setAddress("Home");
        dto.setPincode("123456");
        Product product = new Product();
        product.setId(101L);
        Order order = mockOrder(1L);
        when(userService.findByUsername("johndoe")).thenReturn(Optional.of(user));
        when(productRepository.findById(101L)).thenReturn(Optional.of(product));
        when(orderService.placeOrder(eq(user), anyList(), eq("Home"), eq("123456"))).thenReturn(order);
        ResponseEntity<OrderDTO> response = orderController.placeOrder(dto, principal);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals("PLACED", response.getBody().getStatus());
    }
    @Test
    void placeOrder_userNotFound_throws() {
        PlaceOrderDTO dto = new PlaceOrderDTO();
        Principal badPrincipal = () -> "someone";
        when(userService.findByUsername("someone")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> orderController.placeOrder(dto, badPrincipal));
    }
    @Test
    void cancelOrder_success() {
        Order order = mockOrder(2L);
        when(userService.findByUsername("johndoe")).thenReturn(Optional.of(user));
        when(orderService.cancelOrder(2L, user)).thenReturn(order);
        ResponseEntity<OrderDTO> response = orderController.cancelOrder(2L, principal);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(2L, response.getBody().getId());
        assertEquals("PLACED", response.getBody().getStatus());
    }
    @Test
    void getMyOrders_success() {
        Order order1 = mockOrder(3L);
        Order order2 = mockOrder(4L);
        when(userService.findByUsername("johndoe")).thenReturn(Optional.of(user));
        when(orderService.getOrdersByUser(user)).thenReturn(List.of(order1, order2));
        ResponseEntity<List<OrderDTO>> response = orderController.getMyOrders(principal);
        assertEquals(200, response.getStatusCodeValue());
        assertThat(response.getBody()).hasSize(2);
        assertThat(response.getBody()).extracting(OrderDTO::getId).containsExactly(3L, 4L);
    }
    @Test
    void getOrderById_success() {
        OrderDTO dto = new OrderDTO();
        dto.setId(5L);
        dto.setStatus("PLACED");
        when(orderService.getOrderDetailsById(5L, "johndoe")).thenReturn(dto);
        ResponseEntity<OrderDTO> response = orderController.getOrderById(5L, principal);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(5L, response.getBody().getId());
        assertEquals("PLACED", response.getBody().getStatus());
    }
    @Test
    void getAllOrders_success() {
        Order order1 = mockOrder(6L);
        when(orderService.getAllOrders()).thenReturn(List.of(order1));
        ResponseEntity<List<OrderDTO>> response = orderController.getAllOrders();
        assertEquals(200, response.getStatusCodeValue());
        assertThat(response.getBody()).extracting(OrderDTO::getId).containsExactly(6L);
    }
    @Test
    void getOrdersForDelivery_success() {
        User deliveryBoy = new User();
        deliveryBoy.setUsername("deliveryboy");
        deliveryBoy.setPincode("999");
        Principal deliveryPrincipal = () -> "deliveryboy";
        Order order = mockOrder(7L);
        when(userService.findByUsername("deliveryboy")).thenReturn(Optional.of(deliveryBoy));
        when(orderService.getOrdersByPincode("999")).thenReturn(List.of(order));
        ResponseEntity<List<OrderDTO>> response = orderController.getOrdersForDelivery(deliveryPrincipal);
        assertEquals(200, response.getStatusCodeValue());
        assertThat(response.getBody()).extracting(OrderDTO::getId).containsExactly(7L);
    }
    @Test
    void acceptOrder_success() {
        User deliveryBoy = new User();
        deliveryBoy.setUsername("delivery");
        Principal deliveryPrincipal = () -> "delivery";
        Order order = mockOrder(8L);
        when(userService.findByUsername("delivery")).thenReturn(Optional.of(deliveryBoy));
        when(orderService.acceptOrder(8L, deliveryBoy)).thenReturn(order);
        ResponseEntity<OrderDTO> response = orderController.acceptOrder(8L, deliveryPrincipal);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(8L, response.getBody().getId());
        assertEquals("PLACED", response.getBody().getStatus());
    }
    @Test
    void cancelAcceptedOrder_success() {
        User deliveryBoy = new User();
        deliveryBoy.setUsername("delivery");
        Principal deliveryPrincipal = () -> "delivery";
        Order order = mockOrder(9L);
        when(userService.findByUsername("delivery")).thenReturn(Optional.of(deliveryBoy));
        when(orderService.cancelAcceptedOrder(9L, deliveryBoy)).thenReturn(order);
        ResponseEntity<OrderDTO> response = orderController.cancelAcceptedOrder(9L, deliveryPrincipal);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(9L, response.getBody().getId());
        assertEquals("PLACED", response.getBody().getStatus());
    }
}