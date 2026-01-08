package com.example.EasyKartBackend.controller;
import com.example.EasyKartBackend.dto.OrderDTO;
import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.service.OrderService;
import com.example.EasyKartBackend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Content;
import java.nio.file.AccessDeniedException;
import java.security.Principal;
import java.util.List;
/**
 * Controller for all Delivery Boy related operations:
 * - Viewing nearby orders
 * - Accepting orders
 * - Updating order delivery status
 * - Viewing assigned deliveries
 */
@RestController
@RequestMapping("/delivery")
@PreAuthorize("hasRole('DELIVERY')")
@Tag(name = "8. Delivery Boy APIs", description = "Endpoints for delivery boy actions")
public class DeliveryBoyController {
    private final OrderService orderService;
    private final UserService userService;
    public DeliveryBoyController(@Autowired OrderService orderService,
                                 @Autowired UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }
    /**
     * Fetches nearby orders available for delivery,
     * based on the delivery boy's pin-code.
     */
    @Operation(
            summary = "Get nearby orders",
            description = "Returns unassigned orders located in the delivery boy's pincode.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Orders fetched successfully"),
                    @ApiResponse(responseCode = "401", description = "Unauthorized access")
            }
    )
    @GetMapping("/nearby")
    public ResponseEntity<List<OrderDTO>> getNearbyOrders(Principal principal) {
        User deliveryBoy = userService.findByUsername(principal.getName()).orElseThrow();
        List<OrderDTO> orders = orderService.findNearbyOrders(deliveryBoy.getPincode());
        return ResponseEntity.ok(orders);
    }
    /**
     * Allows a delivery boy to accept an order for assignment.
     *
     * @param orderId ID of the order to accept
     */
    @Operation(
            summary = "Accept an order",
            description = "Assigns the order to the authenticated delivery boy.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Order accepted",
                            content = @Content(schema = @Schema(implementation = OrderDTO.class))),
                    @ApiResponse(responseCode = "404", description = "Order not found")
            }
    )
    @PostMapping("/accept/{orderId}")
    public ResponseEntity<OrderDTO> acceptOrder(@PathVariable Long orderId, Principal principal) {
        User deliveryBoy = userService.findByUsername(principal.getName()).orElseThrow();
        OrderDTO order = orderService.assignOrderToDeliveryBoy(orderId, deliveryBoy);
        return ResponseEntity.ok(order);
    }
    /**
     * Allows a delivery boy to reject an order offer.
     * No state change—just returns acknowledgment.
     */
    @Operation(
            summary = "Reject an order",
            description = "Delivery boy rejects the offered order (no changes made)."
    )
    @PostMapping("/reject/{orderId}")
    public ResponseEntity<?> rejectOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok("Order rejected");
    }
    /**
     * Update delivery status (PICKED, OUT_FOR_DELIVERY, DELIVERED).
     *
     * @param orderId ID of the order
     * @param status New status string
     */
    @Operation(
            summary = "Update order status",
            description = "Delivery boy updates the status of an assigned order.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Status updated successfully",
                            content = @Content(schema = @Schema(implementation = OrderDTO.class))),
                    @ApiResponse(responseCode = "403", description = "Not allowed to update"),
                    @ApiResponse(responseCode = "404", description = "Order not found")
            }
    )
    @PostMapping("/status/{orderId}")
    public ResponseEntity<OrderDTO> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam String status,
            Principal principal) throws AccessDeniedException {
        User deliveryBoy = userService.findByUsername(principal.getName()).orElseThrow();
        OrderDTO order = orderService.updateOrderStatusByDeliveryBoy(orderId, deliveryBoy, status);
        return ResponseEntity.ok(order);
    }
    /**
     * Fetches all deliveries assigned to the current delivery boy.
     */
    @Operation(
            summary = "Get my deliveries",
            description = "Returns all orders assigned to the authenticated delivery boy."
    )
    @GetMapping("/my-deliveries")
    public ResponseEntity<List<OrderDTO>> myDeliveries(Principal principal) {
        User deliveryBoy = userService.findByUsername(principal.getName()).orElseThrow();
        List<OrderDTO> orders = orderService.findDeliveriesByDeliveryBoy(deliveryBoy.getId());
        return ResponseEntity.ok(orders);
    }
}