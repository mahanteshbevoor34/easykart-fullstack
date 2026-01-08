package com.example.EasyKartBackend.controller;
import com.example.EasyKartBackend.repository.OrderRepository;
import com.example.EasyKartBackend.service.RazorpayService;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.*;
import java.time.LocalDateTime;
import java.util.Map;
/**
 * Handles payment operations using Razor-pay.
 * Supports order creation and payment verification.
 */
@RestController
@RequestMapping("/payment")
@PreAuthorize("isAuthenticated()")
@Tag(name = "6. Payment APIs", description = "Handles Razorpay payment operations")
public class PaymentController {
    private final RazorpayService razorpayService;
    private final OrderRepository orderRepository;
    public PaymentController(@Autowired RazorpayService razorpayService,
                             @Autowired OrderRepository orderRepository) {
        this.razorpayService = razorpayService;
        this.orderRepository = orderRepository;
    }
    /**
     * Creates a Razor-pay order for the given order amount & local orderId.
     *
     * @param amount  Amount in rupee's (converted to pais'e internally)
     * @param orderId Internal Order ID
     * @return JSON string from Razor-pay API containing order_id
     */
    @Operation(
            summary = "Create Razorpay order",
            description = "Generates a Razorpay order and stores the order_id in local DB with status PENDING.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Order created successfully",
                            content = @Content(mediaType = "application/json")),
                    @ApiResponse(responseCode = "500", description = "Server error while creating Razorpay order")
            }
    )
    @PostMapping("/create-order")
    public ResponseEntity<String> createOrder(
            @RequestParam int amount,
            @RequestParam Long orderId) {
        try {
            String orderJson = razorpayService.createOrder(amount);
            JSONObject json = new JSONObject(orderJson);
            String razorpayOrderId = json.getString("id");
            // Save the Razor-pay order reference
            orderRepository.findById(orderId).ifPresent(order -> {
                order.setRazorpayOrderId(razorpayOrderId);
                order.setPaymentStatus("PENDING");
                orderRepository.save(order);
            });
            return ResponseEntity.ok(orderJson);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating Razorpay order");
        }
    }
    /**
     * Verifies Razor-pay payment using signature validation.
     * Updates the order record with payment ID, signature, and status.
     *
     * @param paymentData Map containing razorpay_order_id, razorpay_payment_id, and razorpay_signature
     */
    @Operation(
            summary = "Verify Razorpay payment",
            description = "Validates the payment signature sent from Razorpay checkout and updates local order status.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Payment verified successfully"),
                    @ApiResponse(responseCode = "400", description = "Invalid signature / payment failed"),
                    @ApiResponse(responseCode = "500", description = "Server error during verification")
            }
    )
    @PostMapping("/verify")
    public ResponseEntity<String> verifyPayment(@RequestBody Map<String, String> paymentData) {
        try {
            JSONObject json = new JSONObject(paymentData);
            boolean isValid = Utils.verifyPaymentSignature(json, razorpayService.getKeySecret());
            String razorpayOrderId = paymentData.get("razorpay_order_id");
            if (isValid) {
                String razorpayPaymentId = paymentData.get("razorpay_payment_id");
                String razorpaySignature = paymentData.get("razorpay_signature");
                orderRepository.findByRazorpayOrderId(razorpayOrderId).ifPresent(order -> {
                    order.setRazorpayPaymentId(razorpayPaymentId);
                    order.setRazorpaySignature(razorpaySignature);
                    order.setPaymentStatus("SUCCESS");
                    order.setPaymentDate(LocalDateTime.now());
                    orderRepository.save(order);
                });
                return ResponseEntity.ok("✅ Payment Verified & Order Updated Successfully");
            }
            // ❌ Verification failed — mark order as FAILED
            orderRepository.findByRazorpayOrderId(razorpayOrderId).ifPresent(order -> {
                order.setPaymentStatus("FAILED");
                orderRepository.save(order);
            });
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("❌ Payment verification failed");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error verifying payment");
        }
    }
}