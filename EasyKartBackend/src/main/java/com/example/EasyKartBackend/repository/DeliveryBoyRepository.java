package com.example.EasyKartBackend.repository;

import com.example.EasyKartBackend.entity.DeliveryBoy;
import com.example.EasyKartBackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
/**
 * Repository for DeliveryBoy entity.
 */
public interface DeliveryBoyRepository extends JpaRepository<DeliveryBoy, Long> {
    /**
     * Find delivery boy details using associated user.
     * @param user User entity
     * @return Optional<DeliveryBoy>
     */
    Optional<DeliveryBoy> findByUser(User user);
    /**
     * Find all available delivery boys in a pincode with specific status.
     * @param pincode pincode
     * @param status working/available
     * @return List of DeliveryBoy
     */
    List<DeliveryBoy> findByPincodeAndStatus(String pincode, String status);
}