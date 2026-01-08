package com.example.EasyKartBackend.controller;
import java.security.Principal;
import java.util.List;

import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
/**
 * Controller for ADMIN-only operations:
 * - Approving seller/delivery boy requests
 * - Fetching pending users
 * - Managing users
 */
@RestController
@RequestMapping("/admin")
@Tag(name = "7. Admin Management", description = "Operations for admin role such as approving sellers, delivery boys, and user management.")
public class AdminController {
    private static final Logger log = LoggerFactory.getLogger(AdminController.class);
    private final UserService userService;
    public AdminController(@Autowired UserService userService) {
        this.userService = userService;
    }
    // -----------------------------------------------------------
    // 📌 Fetch Pending Sellers
    // -----------------------------------------------------------
    /**
     * Get all users who have requested seller access but not yet approved.
     *
     * @return List of pending seller accounts
     */
    @Operation(
            summary = "Get pending seller requests",
            description = "Returns a list of users who requested seller role but are not yet approved."
    )
    @ApiResponse(responseCode = "200", description = "List fetched successfully")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/pending-sellers")
    public ResponseEntity<List<User>> getPendingSellers() {
        log.info("Fetching all pending seller requests from database");
        return ResponseEntity.ok(userService.getPendingSellers());
    }
    // -----------------------------------------------------------
    // 📌 Fetch Pending Delivery Boys
    // -----------------------------------------------------------
    /**
     * Get all pending delivery boy requests.
     *
     * @return List of pending delivery role requests
     */
    @Operation(
            summary = "Get pending delivery boy requests",
            description = "Returns a list of users who requested delivery boy role but are not yet approved."
    )
    @ApiResponse(responseCode = "200", description = "List fetched successfully")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/pending-deliveryboys")
    public ResponseEntity<List<User>> getPendingDeliveryBoys() {
        log.info("Fetching all pending delivery-boy requests from database");
        return ResponseEntity.ok(userService.getPendingDeliveryBoys());
    }
    // -----------------------------------------------------------
    // 📌 User Requests Seller Access
    // -----------------------------------------------------------
    /**
     * Allows a USER to request seller access.
     *
     * @param principal Authenticated user
     * @param username User-name requesting role
     * @return Status message
     */
    @Operation(
            summary = "Request Seller Role",
            description = "Allows a USER to request seller role. Admin must approve separately."
    )
    @ApiResponse(responseCode = "200", description = "Seller request submitted")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @PreAuthorize("hasRole('USER')")
    @PostMapping("/users/request-seller/{username}")
    public ResponseEntity<String> requestSeller(Principal principal, @PathVariable String username) {
        if (!principal.getName().equals(username)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You can only request seller role for your own account.");
        }
        User user = userService.findByUsername(username).orElseThrow();
        if (Boolean.TRUE.equals(user.getSellerApproved())) {
            return ResponseEntity.badRequest().body("You are already an approved seller.");
        }
        if (Boolean.TRUE.equals(user.getSellerRequested())) {
            return ResponseEntity.badRequest().body("Seller request already submitted.");
        }
        user.setSellerRequested(true);
        user.setSellerApproved(false);
        userService.save(user);
        log.info("User sent seller request, user name:{}", username);
        return ResponseEntity.ok("Seller request submitted for admin approval.");
    }
    // -----------------------------------------------------------
    // 📌 User Requests Delivery Boy Role
    // -----------------------------------------------------------
    /**
     * Allows a USER to request delivery boy access.
     *
     * @param principal Authenticated user
     * @param username User-name requesting delivery role
     * @return Status message
     */
    @Operation(
            summary = "Request Delivery Boy Role",
            description = "Allows a USER to request delivery boy role. Admin must approve separately."
    )
    @ApiResponse(responseCode = "200", description = "Delivery request submitted")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @PreAuthorize("hasRole('USER')")
    @PostMapping("/users/request-deliveryboy/{username}")
    public ResponseEntity<String> requestDeliveryBoy(Principal principal, @PathVariable String username) {
        if (!principal.getName().equals(username)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You can only request delivery role for your own account.");
        }
        User user = userService.findByUsername(username).orElseThrow();
        if (Boolean.TRUE.equals(user.getDeliveryBoy())) {
            return ResponseEntity.badRequest().body("You are already an approved delivery boy.");
        }
        if (Boolean.TRUE.equals(user.getDeliveryRequested())) {
            return ResponseEntity.badRequest().body("Delivery request already submitted.");
        }
        user.setDeliveryRequested(true);
        user.setDeliveryBoy(false);
        userService.save(user);
        log.info("User sent delivery request, user name:{}", username);
        return ResponseEntity.ok("Delivery Boy request submitted for admin approval.");
    }
    // -----------------------------------------------------------
    // 📌 Approve Seller
    // -----------------------------------------------------------
    /**
     * Approves a pending seller request.
     *
     * @param userId ID of user requesting seller role
     * @return Updated user
     */
    @Operation(
            summary = "Approve Seller",
            description = "Admin approves the seller request of a specific user."
    )
    @ApiResponse(responseCode = "200", description = "Seller approved successfully")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/approve-seller/{userId}")
    public ResponseEntity<User> approveSeller(@PathVariable Long userId) {
        log.info("Approving seller request, user id:{}", userId);
        return ResponseEntity.ok(userService.approveSeller(userId));
    }
    // -----------------------------------------------------------
    // 📌 Decline Seller
    // -----------------------------------------------------------
    @Operation(
            summary = "Decline Seller",
            description = "Admin declines the seller role request."
    )
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/decline-seller/{userId}")
    public ResponseEntity<User> declineSeller(@PathVariable Long userId) {
        log.info("Rejecting seller request, user id:{}", userId);
        return ResponseEntity.ok(userService.declineSeller(userId));
    }
    // -----------------------------------------------------------
    // 📌 Decline Delivery Boy
    // -----------------------------------------------------------
    @Operation(summary = "Decline Delivery Boy Request")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/decline-deliveryboy/{userId}")
    public ResponseEntity<User> declineDeliveryBoy(@PathVariable Long userId) {
        log.info("Rejecting delivery request, user id:{}", userId);
        return ResponseEntity.ok(userService.declineDeliveryBoy(userId));
    }
    // -----------------------------------------------------------
    // 📌 Approve Delivery Boy
    // -----------------------------------------------------------
    @Operation(summary = "Approve Delivery Boy Request")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/approve-deliveryboy/{userId}")
    public ResponseEntity<User> approveDeliveryBoy(@PathVariable Long userId) {
        log.info("Approving delivery boy request, user id:{}", userId);
        return ResponseEntity.ok(userService.approveDeliveryBoy(userId));
    }
    // -----------------------------------------------------------
    // 📌 Remove User
    // -----------------------------------------------------------
    @Operation(summary = "Delete a User", description = "Admin permanently removes a user.")
    @ApiResponse(responseCode = "204", description = "User removed successfully")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/user/{userId}")
    public ResponseEntity<Void> removeUser(@PathVariable Long userId) {
        userService.removeUser(userId);
        log.info("Removing user, user id:{}", userId);
        return ResponseEntity.noContent().build();
    }
    // -----------------------------------------------------------
    // 📌 Get All Users
    // -----------------------------------------------------------
    @Operation(summary = "Fetch All Users", description = "Admin retrieves all users from the system.")
    @ApiResponse(responseCode = "200", description = "Users fetched successfully")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        log.info("Fetching all users from database");
        return ResponseEntity.ok(userService.findAllUsers());
    }
}