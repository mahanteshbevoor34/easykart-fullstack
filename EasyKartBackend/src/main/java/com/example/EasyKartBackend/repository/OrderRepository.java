package com.example.EasyKartBackend.repository;
import com.example.EasyKartBackend.entity.Order;
import com.example.EasyKartBackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
/**
 * Repository for managing Order records.
 */
public interface OrderRepository extends JpaRepository<Order, Long> {
    /**
     * Get all orders placed by a user.
     */
    List<Order> findByUser(User user);
    /**
     * Get orders by status.
     */
    List<Order> findByStatus(String status);
    /**
     * Get orders by pincode and status (useful for delivery assignment).
     */
    List<Order> findByPincodeAndStatus(String pincode, String status);
    /**
     * Get orders containing products from a specific seller.
     */
    List<Order> findByProducts_Seller(User seller);
    /**
     * Find delivered orders with rating given to delivery boy.
     */
    List<Order> findByDeliveryBoyAndDeliveryRatingIsNotNull(User deliveryBoy);
    /**
     * Find orders based on user ID directly.
     */
    List<Order> findByUserId(Long userId);
    /**
     * Find orders by status + pincode (delivery boy nearby orders).
     */
    List<Order> findByStatusAndPincode(String status, String pincode);
    /**
     * Find orders assigned to a delivery boy.
     */
    List<Order> findByDeliveryBoyId(Long deliveryBoyId);
    /**
     * Find order using Razorpay Order ID (during payment verification).
     */
    Optional<Order> findByRazorpayOrderId(String razorpayOrderId);
}