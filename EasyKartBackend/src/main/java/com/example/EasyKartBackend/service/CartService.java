package com.example.EasyKartBackend.service;
import com.example.EasyKartBackend.entity.Cart;
import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.repository.CartRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Collections;
import java.util.Optional;
/**
 * Service responsible for handling Cart logic — fetching and creating carts per user.
 */
@Service
public class CartService {
    private static final Logger log = LoggerFactory.getLogger(CartService.class);
    private final CartRepository cartRepository;
    public CartService(@Autowired CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    }
    /**
     * Find cart linked to the given user.
     */
    public Optional<Cart> getCartByUser(User user) {
        log.info("Fetching cart for user {}", user.getUsername());
        return cartRepository.findByUserId(user.getId());
    }
    /**
     * Fetch or create a cart for the user automatically.
     */
    public Cart getOrCreateCart(User user) {
        log.info("Getting or creating cart for user {}", user.getUsername());
        return cartRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    log.info("No cart found — creating new cart for {}", user.getUsername());
                    Cart cart = new Cart();
                    cart.setUser(user);
                    cart.setCartItems(Collections.emptySet());
                    return cartRepository.save(cart);
                });
    }
}