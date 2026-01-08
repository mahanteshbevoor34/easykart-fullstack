package com.example.EasyKartBackend.repository;
import com.example.EasyKartBackend.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
/**
 * Repository for Cart entity.
 * Provides method to find cart by user ID.
 */
public interface CartRepository extends JpaRepository<Cart, Long> {
    /**
     * Get a cart associated with a user.
     * @param userId User ID
     * @return Optional<Cart>
     */
    Optional<Cart> findByUserId(Long userId);
}