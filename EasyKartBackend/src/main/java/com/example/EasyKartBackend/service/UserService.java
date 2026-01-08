package com.example.EasyKartBackend.service;

import com.example.EasyKartBackend.dto.UserDTO;
import com.example.EasyKartBackend.entity.Cart;
import com.example.EasyKartBackend.entity.Order;
import com.example.EasyKartBackend.entity.Role;
import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.exception.ResourceNotFoundException;
import com.example.EasyKartBackend.repository.CartRepository;
import com.example.EasyKartBackend.repository.OrderRepository;
import com.example.EasyKartBackend.repository.RoleRepository;
import com.example.EasyKartBackend.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.*;
/**
 * Service layer for handling all User-related operations such as registration,
 * profile updates, role approvals (Seller / Delivery Boy), and user deletion.
 */
@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    public UserService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder,
                       CartRepository cartRepository,
                       OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
    }
    /**
     * Fetches all users from the database.
     *
     * @return List of all users
     */
    public List<User> findAllUsers() {
        log.info("Fetching all users from database");
        return userRepository.findAll();
    }
    /**
     * Fetches a user by user-name.
     *
     * @param username user-name to search for
     * @return Optional<User>
     */
    public Optional<User> findByUsername(String username) {
        log.info("Fetching user with username: {}", username);
        return userRepository.findByUsername(username);
    }
    /**
     * Updates user profile fields such as email, address, and pin-code.
     *
     * @param username Logged-in user's user-name
     * @param dto Updated profile data
     * @return Updated User object
     */
    public User updateUserProfile(String username, UserDTO dto) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setEmail(dto.getEmail());
        user.setAddress(dto.getAddress());
        user.setPincode(dto.getPincode());
        log.info("Profile updated for user: {}", username);
        return userRepository.save(user);
    }
    /**
     * Registers a new user with the given roles.
     *
     * @param user User object
     * @param roleNames Set of role names to assign
     * @return Saved User
     */
    public User registerUser(User user, Set<String> roleNames) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        Set<Role> roles = new HashSet<>();
        for (String roleName : roleNames) {
            Role role = roleRepository.findByName(roleName)
                    .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));
            roles.add(role);
        }
        user.setRoles(roles);
        log.info("User Registered Successfully: {}", user.getUsername());
        return userRepository.save(user);
    }
    /**
     * Validates the user's login password.
     *
     * @param user Stored user object
     * @param rawPassword Raw password entered by user
     * @return true if password matches, false otherwise
     */
    public boolean isPasswordValid(User user, String rawPassword) {
        return passwordEncoder.matches(rawPassword, user.getPassword());
    }
    /**
     * Deletes a user and related cart + orders.
     *
     * @param userId ID of the user to delete
     */
    @Transactional
    public void removeUser(Long userId) {
        log.info("Attempting to delete user with ID: {}", userId);
        Optional<Cart> cart = cartRepository.findByUserId(userId);
        List<Order> orders = orderRepository.findByUserId(userId);
        if (!orders.isEmpty()) {
            log.info("Deleting {} orders for user {}", orders.size(), userId);
            orders.forEach(o -> orderRepository.deleteById(o.getId()));
        }
        cart.ifPresent(c -> {
            log.info("Deleting cart with ID: {}", c.getId());
            cartRepository.deleteById(c.getId());
        });
        userRepository.deleteById(userId);
        log.info("User deleted successfully: {}", userId);
    }
    /**
     * Fetches all seller requests pending ad-min approval.
     *
     * @return List of users requesting seller access
     */
    @Transactional
    public List<User> getPendingSellers() {
        log.info("Fetching pending seller requests");
        return userRepository.findBySellerRequestedTrueAndSellerApprovedFalse();
    }
    /**
     * Approves a user's seller access request.
     *
     * @param userId ID of user to approve
     * @return Updated user
     */
    @Transactional
    public User approveSeller(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (Boolean.TRUE.equals(user.getSellerApproved())) {
            log.warn("Seller is already approved for user: {}", userId);
            return user;
        }
        Role sellerRole = roleRepository.findByName("ROLE_SELLER")
                .orElseThrow(() -> new RuntimeException("ROLE_SELLER not found"));
        boolean hasRole = user.getRoles().stream()
                .anyMatch(r -> r.getName().equals(sellerRole.getName()));
        if (!hasRole) {
            user.getRoles().add(sellerRole);
        }
        user.setSellerApproved(true);
        user.setSellerRequested(false);
        log.info("Seller approved for user: {}", userId);
        return userRepository.save(user);
    }
    /**
     * Fetch delivery boy approval requests.
     *
     * @return List of users requesting delivery boy access
     */
    public List<User> getPendingDeliveryBoys() {
        log.info("Fetching pending delivery boy requests");
        return userRepository.findByDeliveryRequestedTrueAndDeliveryBoyFalse();
    }
    /**
     * Approves a user's delivery boy access.
     *
     * @param userId ID of user
     * @return Updated user
     */
    @Transactional
    public User approveDeliveryBoy(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (Boolean.TRUE.equals(user.getDeliveryBoy())) {
            log.warn("Delivery Boy already approved for user {}", userId);
            return user;
        }
        Role deliveryRole = roleRepository.findByName("ROLE_DELIVERY")
                .orElseThrow(() -> new RuntimeException("ROLE_DELIVERY not found"));
        boolean hasRole = user.getRoles().stream()
                .anyMatch(r -> r.getName().equals(deliveryRole.getName()));
        if (!hasRole) {
            user.getRoles().add(deliveryRole);
        }
        user.setDeliveryBoy(true);
        user.setDeliveryRequested(false);
        log.info("Delivery Boy approved for user: {}", userId);
        return userRepository.save(user);
    }
    /**
     * Declines a user's seller request.
     *
     * @param userId user ID
     * @return updated user
     */
    @Transactional
    public User declineSeller(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setSellerRequested(false);
        user.setSellerApproved(false);
        log.info("Seller request declined for user: {}", userId);
        return userRepository.save(user);
    }
    /**
     * Declines a delivery boy request.
     *
     * @param userId ID of the user
     * @return Updated User
     */
    @Transactional
    public User declineDeliveryBoy(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setDeliveryRequested(false);
        user.setDeliveryBoy(false);
        log.info("Delivery Boy request declined for user: {}", userId);
        return userRepository.save(user);
    }
    /**
     * Saves or updates a user entity.
     *
     * @param user User object
     * @return saved User
     */
    @Transactional
    public User save(User user) {
        log.info("Saving user: {}", user.getUsername());
        return userRepository.save(user);
    }
}