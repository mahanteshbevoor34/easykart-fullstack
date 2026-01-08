package com.example.EasyKartBackend.controller;
import com.example.EasyKartBackend.entity.Order;
import com.example.EasyKartBackend.service.RazorpayService;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class PaymentControllerTest {
    @Mock private RazorpayService razorpayService;
    @Mock private OrderRepository orderRepository;
    @InjectMocks private PaymentController paymentController;
    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }
    @Test
    void createOrder_success() throws Exception {
        String razorpayJson = "{\"id\":\"order_xyz123\",\"status\":\"created\"}";
        Long orderId = 100L;
        Order order = new Order();
        order.setId(orderId);
        when(razorpayService.createOrder(1100)).thenReturn(razorpayJson);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        ResponseEntity<String> response = paymentController.createOrder(1100, orderId);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().contains("order_xyz123"));
    }
    @Test
    void createOrder_serverError() throws Exception {
        when(razorpayService.createOrder(anyInt())).thenThrow(new RuntimeException("API down!"));
        ResponseEntity<String> response = paymentController.createOrder(123, 1L);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().contains("Error creating Razorpay order"));
    }
    @Test
    void verifyPayment_success() throws Exception {
        // Mock Utils.verifyPaymentSignature to return true
        try (MockedStatic<Utils> utilsMock = Mockito.mockStatic(Utils.class)) {
            Map<String, String> paymentData = new HashMap<>();
            paymentData.put("razorpay_order_id", "order_xyz");
            paymentData.put("razorpay_payment_id", "pay_abc");
            paymentData.put("razorpay_signature", "sig_456");
            utilsMock.when(() -> Utils.verifyPaymentSignature(any(JSONObject.class), anyString()))
                    .thenReturn(true);
            Order order = new Order();
            order.setId(11L);
            when(orderRepository.findByRazorpayOrderId("order_xyz")).thenReturn(Optional.of(order));
            when(orderRepository.save(any(Order.class))).thenReturn(order);
            when(razorpayService.getKeySecret()).thenReturn("test_secret");
            ResponseEntity<String> response = paymentController.verifyPayment(paymentData);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertTrue(response.getBody().toLowerCase().contains("verified"));
        }
    }
    @Test
    void verifyPayment_fail_signature() throws Exception {
        try (MockedStatic<Utils> utilsMock = Mockito.mockStatic(Utils.class)) {
            Map<String, String> paymentData = new HashMap<>();
            paymentData.put("razorpay_order_id", "order_xyz");
            paymentData.put("razorpay_payment_id", "pay_abc");
            paymentData.put("razorpay_signature", "sig_456");
            utilsMock.when(() -> Utils.verifyPaymentSignature(any(JSONObject.class), anyString()))
                    .thenReturn(false);
            Order order = new Order();
            order.setId(12L);
            when(orderRepository.findByRazorpayOrderId("order_xyz")).thenReturn(Optional.of(order));
            when(orderRepository.save(any(Order.class))).thenReturn(order);
            when(razorpayService.getKeySecret()).thenReturn("test_secret");
            ResponseEntity<String> response = paymentController.verifyPayment(paymentData);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertTrue(response.getBody().toLowerCase().contains("verification failed"));
        }
    }
    @Test
    void verifyPayment_serverError() {
        Map<String, String> paymentData = new HashMap<>();
        paymentData.put("razorpay_order_id", "order_xyz");
        // Make Razorpay Utils throw
        try (MockedStatic<Utils> utilsMock = Mockito.mockStatic(Utils.class)) {
            utilsMock.when(() -> Utils.verifyPaymentSignature(any(JSONObject.class), anyString()))
                    .thenThrow(new RuntimeException("bad json"));
            when(razorpayService.getKeySecret()).thenReturn("test_secret");
            ResponseEntity<String> response = paymentController.verifyPayment(paymentData);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().toLowerCase().contains("error verifying payment"));
        }
    }
}