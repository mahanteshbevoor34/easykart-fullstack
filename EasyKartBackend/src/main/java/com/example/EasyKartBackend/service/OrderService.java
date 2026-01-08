package com.example.EasyKartBackend.service;

import com.example.EasyKartBackend.dto.OrderDTO;
import com.example.EasyKartBackend.entity.*;
import com.example.EasyKartBackend.exception.UnauthorizedActionException;
import com.example.EasyKartBackend.repository.CartRepository;
import com.example.EasyKartBackend.repository.OrderRepository;
import com.example.EasyKartBackend.repository.ProductRepository;
import com.example.EasyKartBackend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.nio.file.AccessDeniedException;
import java.time.LocalDateTime;
import java.util.List;
/**
 * Service class responsible for managing order creation, delivery assignment,
 * cancellation, status updates, stock adjustments and user/admin/delivery operations.
 */
@Service
public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    public OrderService(
            @Autowired OrderRepository orderRepository,
            @Autowired ProductRepository productRepository,
            @Autowired CartRepository cartRepository,
            @Autowired UserRepository userRepository
    ) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
    }
    /**
     * Places a fully paid order after successful Razorpay payment.
     * Clears the user's cart after placing.
     *
     * @param user      logged-in user
     * @param cartItems cart items to convert into order
     * @param address   delivery address
     * @param pincode   delivery pincode
     * @return saved Order entity
     */
    public Order placeOrder(User user, List<CartItem> cartItems, String address, String pincode) {
        log.info("Placing order for user: {}", user.getUsername());
        double total = cartItems.stream()
                .mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity())
                .sum();
        Order order = new Order();
        order.setUser(user);
        order.setDeliveryAddress(address);
        order.setPincode(pincode);
        order.setStatus("PLACED");
        order.setPaymentStatus("PAID");
        order.setCreatedAt(LocalDateTime.now());
        order.setTotalAmount(total);

        for (CartItem item : cartItems) {
            Product product = item.getProduct();
            int newQty = product.getQuantity() - item.getQuantity();
            if (newQty < 0) {
                throw new RuntimeException("Product " + product.getName() + " is out of stock");
            }
            product.setQuantity(newQty);
            productRepository.save(product);
            log.info("Reduced stock of product {} to {}", product.getName(), newQty);
        }
        //Set products
        List<Product> products = cartItems.stream().map(CartItem::getProduct).toList();
        order.setProducts(products);

        //Set order items
        List<OrderItem> orderItems = cartItems.stream()
                .map(item -> new OrderItem(order, item.getProduct(), item.getQuantity()))
                .toList();
        order.setOrderItems(orderItems);
        Order saved = orderRepository.save(order);
        log.info("Order placed successfully with ID: {}", saved.getId());

        //clear cart
        cartRepository.findByUserId(user.getId()).ifPresent(cart -> {
            cart.getCartItems().clear();
            cartRepository.save(cart);
            log.info("Cleared cart for user: {}", user.getUsername());
        });
        return saved;
    }
    /**
     * Cancels the order if it belongs to the logged-in user.
     */
    public Order cancelOrder(Long orderId, User user) {
        log.info("Attempting to cancel order: {}", orderId);
        Order order = orderRepository.findById(orderId).orElseThrow();
        if (!order.getUser().equals(user)) {
            log.warn("Unauthorized cancellation attempt by: {}", user.getUsername());
            throw new IllegalStateException("Unauthorized cancellation");
        }
        order.setStatus("CANCELLED");
        Order saved = orderRepository.save(order);
        log.info("Order cancelled successfully: {}", orderId);
        return saved;
    }
    /**
     * Admin: Fetch all orders in the system.
     */
    public List<Order> getAllOrders() {
        log.info("Fetching all orders for admin");
        return orderRepository.findAll();
    }
    /**
     * Fetch orders belonging to a specific user.
     */
    public List<Order> getOrdersByUser(User user) {
        log.info("Fetching orders for user: {}", user.getUsername());
        return orderRepository.findByUser(user);
    }
    /**
     * Fetch all orders by a particular status (e.g., DELIVERED, CANCELLED).
     */
    public List<Order> getOrdersByStatus(String status) {
        log.info("Fetching orders with status: {}", status);
        return orderRepository.findByStatus(status);
    }
    /**
     * Delivery boy: Get all unassigned orders in the same pincode.
     */
    public List<Order> getOrdersByPincode(String pincode) {
        log.info("Fetching orders for pincode: {}", pincode);
        return orderRepository.findByPincodeAndStatus(pincode, "PLACED");
    }
    /**
     * Assign an order to a delivery boy.
     */
    public Order acceptOrder(Long orderId, User deliveryBoy) {
        log.info("Delivery boy {} accepting order {}", deliveryBoy.getUsername(), orderId);
        Order order = orderRepository.findById(orderId).orElseThrow();
        order.setDeliveryBoy(deliveryBoy);
        order.setStatus("ACCEPTED");
        Order saved = orderRepository.save(order);
        log.info("Order {} accepted by delivery boy {}", orderId, deliveryBoy.getUsername());
        return saved;
    }
    /**
     * Cancel an accepted delivery by the delivery boy.
     */
    public Order cancelAcceptedOrder(Long orderId, User deliveryBoy) {
        log.info("Delivery boy {} attempting to cancel accepted order {}", deliveryBoy.getUsername(), orderId);
        Order order = orderRepository.findById(orderId).orElseThrow();
        if (!"ACCEPTED".equals(order.getStatus()) || !deliveryBoy.equals(order.getDeliveryBoy())) {
            log.warn("Unauthorized attempt to cancel delivery assignment by {}", deliveryBoy.getUsername());
            throw new IllegalStateException("Not allowed");
        }
        order.setStatus("PLACED");
        order.setDeliveryBoy(null);
        Order saved = orderRepository.save(order);
        log.info("Delivery assignment cancelled for order {}", orderId);
        return saved;
    }
    /**
     * Reduces stock of products after delivery.
     */
    public void updateStockOnDelivery(Order order) {
        log.info("Updating stock for delivered order: {}", order.getId());
        for (Product product : order.getProducts()) {
            product.setQuantity(product.getQuantity() - 1);
            productRepository.save(product);
        }
    }
    /**
     * Restores stock on cancellation.
     */
    public void refundStockOnCancel(Order order) {
        log.info("Refunding stock for cancelled order: {}", order.getId());
        for (Product product : order.getProducts()) {
            product.setQuantity(product.getQuantity() + 1);
            productRepository.save(product);
        }
    }
    /**
     * Get order details only if user is allowed to see it.
     */
    public OrderDTO getOrderDetailsById(Long orderId, String username) {
        log.info("Fetching order {} for user {}", orderId, username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        boolean isAdminOrSeller = user.getRoles().stream()
                .anyMatch(role -> role.getName().equals("ROLE_ADMIN") || role.getName().equals("ROLE_SELLER"));
        if (!isAdminOrSeller && !order.getUser().getId().equals(user.getId())) {
            log.warn("Unauthorized access to order {} by {}", orderId, username);
            throw new UnauthorizedActionException("Access denied — not your order");
        }
        return OrderDTO.fromEntity(order);
    }
    /**
     * Delivery boy: find all unassigned orders nearby.
     */
    public List<OrderDTO> findNearbyOrders(String pincode) {
        log.info("Finding unassigned nearby orders for pincode: {}", pincode);
        return orderRepository.findByStatusAndPincode("PLACED", pincode).stream()
                .filter(order -> order.getDeliveryBoy() == null)
                .map(OrderDTO::fromEntity)
                .toList();
    }
    /**
     * Assign an order to a delivery boy.
     */
    public OrderDTO assignOrderToDeliveryBoy(Long orderId, User deliveryBoy) {
        log.info("Assigning order {} to delivery boy {}", orderId, deliveryBoy.getUsername());
        Order order = orderRepository.findById(orderId).orElseThrow();
        order.setDeliveryBoy(deliveryBoy);
        order.setStatus("ASSIGNED");
        orderRepository.save(order);
        return OrderDTO.fromEntity(order);
    }
    /**
     * Delivery boy updates an order status like PICKED or DELIVERED.
     */
    public OrderDTO updateOrderStatusByDeliveryBoy(Long orderId, User deliveryBoy, String status)
            throws AccessDeniedException {
        log.info("Delivery boy {} updating order {} status to {}", deliveryBoy.getUsername(), orderId, status);
        Order order = orderRepository.findById(orderId).orElseThrow();
        if (!deliveryBoy.equals(order.getDeliveryBoy())) {
            log.warn("Unauthorized status update attempt by {}", deliveryBoy.getUsername());
            throw new AccessDeniedException("Not your order");
        }
        order.setStatus(status.toUpperCase());
        orderRepository.save(order);
        log.info("Order {} updated to {}", orderId, status);
        return OrderDTO.fromEntity(order);
    }
    /**
     * Delivery boy: fetch orders assigned to them.
     */
    public List<OrderDTO> findDeliveriesByDeliveryBoy(Long deliveryBoyId) {
        log.info("Fetching deliveries for delivery boy ID: {}", deliveryBoyId);
        return orderRepository.findByDeliveryBoyId(deliveryBoyId)
                .stream()
                .map(OrderDTO::fromEntity)
                .toList();
    }
}