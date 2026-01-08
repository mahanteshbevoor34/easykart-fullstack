package com.example.EasyKartBackend.repository;

import com.example.EasyKartBackend.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
/**
 * Repository for managing CartItem entities.
 * Provides methods to fetch cart items by cart ID, product ID, and user ID.
 */
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    /**
     * Fetch all cart items belonging to a cart.
     * @param cartId ID of the cart
     * @return List of CartItem
     */
    List<CartItem> findByCartId(Long cartId);
    /**
     * Find a cart item by its ID.
     * @param id CartItem ID
     * @return Optional<CartItem>
     */
    Optional<CartItem> findById(Long id);
    /**
     * Find a cart item by product ID and user ID.
     * Useful to check if an item already exists in user’s cart.
     * @param productId product ID
     * @param userId user ID
     * @return Optional<CartItem>
     */
    Optional<CartItem> findByProductIdAndCart_User_Id(Long productId, Long userId);
}