package com.example.EasyKartBackend.service;
import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
/**
 * Service for managing delivery boy data and operations.
 * Includes fetching available delivery agents and assigning orders.
 */
@Service
public class DeliveryBoyService {
    private static final Logger log = LoggerFactory.getLogger(DeliveryBoyService.class);
    private final UserRepository userRepository;
    public DeliveryBoyService(@Autowired UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    /**
     * Saves or updates a delivery boy user.
     *
     * @param deliveryBoy the user entity representing delivery boy
     * @return saved User entity
     */
    public User saveDeliveryBoy(User deliveryBoy) {
        log.info("Saving delivery boy with username: {}", deliveryBoy.getUsername());
        return userRepository.save(deliveryBoy);
    }
    /**
     * Finds delivery boys who operate in specified pincode.
     *
     * @param pincode delivery area pincode
     * @return list of delivery boys found
     */
    public List<User> findAvailableByPincode(String pincode) {
        log.info("Fetching delivery boys for pincode: {}", pincode);
        return userRepository.findByRoles_NameAndPincode("ROLE_DELIVERY", pincode);
    }
    /**
     * Finds a user by ID.
     *
     * @param id user ID
     * @return Optional containing user if found
     */
    public Optional<User> findById(Long id) {
        log.info("Fetching delivery boy with ID: {}", id);
        return userRepository.findById(id);
    }
}