package com.example.EasyKartBackend.controller;

import com.example.EasyKartBackend.dto.OrderDTO;
import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.service.OrderService;
import com.example.EasyKartBackend.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import java.nio.file.AccessDeniedException;
import java.security.Principal;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
class DeliveryBoyControllerTest {
    @Mock private OrderService orderService;
    @Mock private UserService userService;
    @InjectMocks private DeliveryBoyController deliveryBoyController;
    private User deliveryBoy;
    private Principal principal;
    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        deliveryBoy = new User();
        deliveryBoy.setId(1L);
        deliveryBoy.setUsername("deliveryboy");
        deliveryBoy.setPincode("123456");
        principal = () -> deliveryBoy.getUsername();
    }
    @Test
    void getNearbyOrders_success() {
        List<OrderDTO> orderList = List.of(new OrderDTO());
        when(userService.findByUsername("deliveryboy")).thenReturn(Optional.of(deliveryBoy));
        when(orderService.findNearbyOrders("123456")).thenReturn(orderList);
        ResponseEntity<List<OrderDTO>> response = deliveryBoyController.getNearbyOrders(principal);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(orderList, response.getBody());
    }
    @Test
    void acceptOrder_success() {
        OrderDTO orderDto = new OrderDTO();
        when(userService.findByUsername("deliveryboy")).thenReturn(Optional.of(deliveryBoy));
        when(orderService.assignOrderToDeliveryBoy(10L, deliveryBoy)).thenReturn(orderDto);
        ResponseEntity<OrderDTO> response = deliveryBoyController.acceptOrder(10L, principal);
        assertEquals(200, response.getStatusCodeValue());
        assertSame(orderDto, response.getBody());
    }
    @Test
    void rejectOrder_success() {
        ResponseEntity<?> response = deliveryBoyController.rejectOrder(10L);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Order rejected", response.getBody());
    }
    @Test
    void updateOrderStatus_success() throws AccessDeniedException {
        OrderDTO updatedOrder = new OrderDTO();
        when(userService.findByUsername("deliveryboy")).thenReturn(Optional.of(deliveryBoy));
        when(orderService.updateOrderStatusByDeliveryBoy(22L, deliveryBoy, "DELIVERED")).thenReturn(updatedOrder);
        ResponseEntity<OrderDTO> response = deliveryBoyController.updateOrderStatus(22L, "DELIVERED", principal);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(updatedOrder, response.getBody());
    }
    @Test
    void myDeliveries_success() {
        List<OrderDTO> orders = List.of(new OrderDTO());
        when(userService.findByUsername("deliveryboy")).thenReturn(Optional.of(deliveryBoy));
        when(orderService.findDeliveriesByDeliveryBoy(deliveryBoy.getId())).thenReturn(orders);
        ResponseEntity<List<OrderDTO>> response = deliveryBoyController.myDeliveries(principal);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(orders, response.getBody());
    }
}