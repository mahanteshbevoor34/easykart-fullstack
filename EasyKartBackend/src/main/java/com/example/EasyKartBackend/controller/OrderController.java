package com.example.EasyKartBackend.controller;

import com.example.EasyKartBackend.dto.OrderDTO;
import com.example.EasyKartBackend.dto.PlaceOrderDTO;
import com.example.EasyKartBackend.entity.CartItem;
import com.example.EasyKartBackend.entity.Order;
import com.example.EasyKartBackend.entity.Product;
import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.exception.ResourceNotFoundException;
import com.example.EasyKartBackend.repository.ProductRepository;
import com.example.EasyKartBackend.service.OrderService;
import com.example.EasyKartBackend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.security.Principal;
import java.util.*;
/**
 * Controller for managing customer, ad-min, and delivery actions on Orders.
 * This includes placing orders, viewing orders, delivery actions, and more.
 */
@RestController
@RequestMapping("/orders")
@Tag(name = "5. Order Management", description = "APIs for placing, viewing and managing orders")
public class OrderController {
    private final OrderService orderService;
    private final UserService userService;
    private final ProductRepository productRepository;
    public OrderController(@Autowired OrderService orderService,
                           @Autowired UserService userService,
                           @Autowired ProductRepository productRepository) {
        this.orderService = orderService;
        this.userService = userService;
        this.productRepository = productRepository;
    }
    /**
     * Place a new order (product list comes from React cart checkout).
     */
    @Operation(
            summary = "Place a new order",
            description = "Creates an order for the authenticated user before payment.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Order created successfully",
                            content = @Content(schema = @Schema(implementation = OrderDTO.class))),
                    @ApiResponse(responseCode = "401", description = "Unauthorized user"),
                    @ApiResponse(responseCode = "404", description = "Product not found")
            }
    )
    @PostMapping("/place")
    @PreAuthorize("hasAnyRole('USER','ADMIN','SELLER')")
    public ResponseEntity<OrderDTO> placeOrder(@RequestBody PlaceOrderDTO dto, Principal principal) {
        User user = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User Not Found!"));
        List<CartItem> cartItems = dto.getProducts().stream().map(prod -> {
            Product product = productRepository.findById(prod.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
            CartItem ci = new CartItem();
            ci.setProduct(product);
            ci.setQuantity(prod.getQuantity());
            return ci;
        }).toList();
        Order order = orderService.placeOrder(user, cartItems, dto.getAddress(), dto.getPincode());
        return ResponseEntity.ok(OrderDTO.fromEntity(order));
    }
    /**
     * Cancel an existing order by user, ad-min, or seller.
     */
    @Operation(
            summary = "Cancel an order",
            description = "Cancels an order for the authenticated user",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Order cancelled",
                            content = @Content(schema = @Schema(implementation = OrderDTO.class))),
                    @ApiResponse(responseCode = "404", description = "Order not found")
            }
    )
    @PostMapping("/cancel/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN','SELLER')")
    public ResponseEntity<OrderDTO> cancelOrder(@PathVariable Long id, Principal principal) {
        User user = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User Not Found!"));
        Order order = orderService.cancelOrder(id, user);
        return ResponseEntity.ok(OrderDTO.fromEntity(order));
    }

    /**
     * Get all orders for the current user.
     */
    @Operation(
            summary = "Get my orders",
            description = "Returns all orders placed by the authenticated user."
    )
    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('USER','ADMIN','SELLER')")
    public ResponseEntity<List<OrderDTO>> getMyOrders(Principal principal) {
        User user = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User Not Found!"));
        List<Order> orders = orderService.getOrdersByUser(user);
        List<OrderDTO> dtos = orders.stream().map(OrderDTO::fromEntity).toList();
        return ResponseEntity.ok(dtos);
    }
    /**
     * Get full order details by order ID.
     */
    @Operation(
            summary = "Get order by ID",
            description = "Fetch detailed order info including items, delivery, and payment status."
    )
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN','SELLER')")
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable Long id, Principal principal) {
        OrderDTO dto = orderService.getOrderDetailsById(id, principal.getName());
        return ResponseEntity.ok(dto);
    }
    /**
     * Ad-min - Get list of all orders.
     */
    @Operation(summary = "Get all orders", description = "Admin only")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OrderDTO>> getAllOrders() {
        List<Order> orders = orderService.getAllOrders();
        List<OrderDTO> dtos = orders.stream().map(OrderDTO::fromEntity).toList();
        return ResponseEntity.ok(dtos);
    }
    /**
     * Delivery boy - Get nearby orders matching pin-code.
     */
    @Operation(
            summary = "Get delivery orders",
            description = "Fetch pending orders based on delivery boy’s pincode."
    )
    @GetMapping("/delivery")
    @PreAuthorize("hasRole('DELIVERY')")
    public ResponseEntity<List<OrderDTO>> getOrdersForDelivery(Principal principal) {
        User deliveryBoy = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User Not Found!"));
        List<Order> orders = orderService.getOrdersByPincode(deliveryBoy.getPincode());
        List<OrderDTO> dtos = orders.stream().map(OrderDTO::fromEntity).toList();
        return ResponseEntity.ok(dtos);
    }
    /**
     * Delivery boy accepts an order.
     */
    @Operation(summary = "Accept order", description = "Delivery boy accepts the assigned order")
    @PostMapping("/accept/{id}")
    @PreAuthorize("hasRole('DELIVERY')")
    public ResponseEntity<OrderDTO> acceptOrder(@PathVariable Long id, Principal principal) {
        User deliveryBoy = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User Not Found!"));
        Order order = orderService.acceptOrder(id, deliveryBoy);
        return ResponseEntity.ok(OrderDTO.fromEntity(order));
    }
    /**
     * Delivery boy cancels acceptance.
     */
    @Operation(summary = "Cancel accepted order", description = "Delivery boy cancels the previously accepted order")
    @PostMapping("/cancel-delivery/{id}")
    @PreAuthorize("hasRole('DELIVERY')")
    public ResponseEntity<OrderDTO> cancelAcceptedOrder(@PathVariable Long id, Principal principal) {
        User deliveryBoy = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User Not Found!"));
        Order order = orderService.cancelAcceptedOrder(id, deliveryBoy);
        return ResponseEntity.ok(OrderDTO.fromEntity(order));
    }
}