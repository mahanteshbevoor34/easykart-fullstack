package com.example.EasyKartBackend.service;

import com.example.EasyKartBackend.entity.Cart;
import com.example.EasyKartBackend.entity.CartItem;
import com.example.EasyKartBackend.entity.Product;
import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.exception.UnauthorizedActionException;
import com.example.EasyKartBackend.repository.CartItemRepository;
import com.example.EasyKartBackend.repository.CartRepository;
import com.example.EasyKartBackend.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;
/**
 * Service responsible for managing cart items — adding, updating quantity
 * and removing items for a user's cart.
 */
@Service
public class CartItemService {
    private static final Logger log = LoggerFactory.getLogger(CartItemService.class);
    private final CartService cartService;
    private final CartItemRepository cartItemRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    public CartItemService(
            @Autowired CartService cartService,
            @Autowired CartItemRepository cartItemRepository,
            @Autowired CartRepository cartRepository,
            @Autowired ProductRepository productRepository
    ) {
        this.cartService = cartService;
        this.cartItemRepository = cartItemRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }
    /**
     * Add a product to the user's cart.
     * If item exists → quantity is increased.
     */
    public void addItemToCart(Long productId, int quantity, User user) {
        log.info("Adding product {} (qty={}) to cart for user {}", productId, quantity, user.getUsername());
        Cart cart = cartService.getOrCreateCart(user);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        Optional<CartItem> existingItemOpt = cart.getCartItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst();
        if (existingItemOpt.isPresent()) {
            CartItem item = existingItemOpt.get();
            item.setQuantity(item.getQuantity() + quantity);
            cartItemRepository.save(item);
            log.info("Updated cart item {} new quantity={}", item.getId(), item.getQuantity());
        } else {
            CartItem newItem = new CartItem();
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            newItem.setCart(cart);
            newItem.setImageUrl(product.getImageUrl());
            CartItem savedItem = cartItemRepository.save(newItem);
            cart.getCartItems().add(savedItem);
            log.info("Created new cart item {} for user {}", savedItem.getId(), user.getUsername());
        }
        cartRepository.save(cart);
        log.info("Cart saved successfully for user {}", user.getUsername());
    }
    /**
     * Update quantity of a cart item — user must own the cart item.
     */
    public void updateCartItemQuantity(Long cartItemId, int quantity, User user) {
        log.info("Updating cart item {} quantity to {} for user {}", cartItemId, quantity, user.getUsername());
        Cart cart = cartService.getOrCreateCart(user);
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));
        if (!item.getCart().getId().equals(cart.getId())) {
            log.warn("Unauthorized cart update attempt by {}", user.getUsername());
            throw new UnauthorizedActionException("Unauthorized action");
        }
        item.setQuantity(quantity);
        cartItemRepository.save(item);
        log.info("Cart item {} updated successfully", cartItemId);
    }
    /**
     * Remove a cart item — user must own it.
     */
    public void removeItemFromCart(Long cartItemId, User user) {
        log.info("Removing cart item {} for user {}", cartItemId, user.getUsername());
        Cart cart = cartService.getOrCreateCart(user);
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));
        if (!item.getCart().getId().equals(cart.getId())) {
            log.warn("Unauthorized cart item removal attempt by {}", user.getUsername());
            throw new UnauthorizedActionException("Unauthorized action");
        }
        cartItemRepository.delete(item);
        cart.getCartItems().removeIf(i -> i.getId().equals(cartItemId));
        cartRepository.save(cart);
        log.info("Cart item {} removed successfully", cartItemId);
    }
}