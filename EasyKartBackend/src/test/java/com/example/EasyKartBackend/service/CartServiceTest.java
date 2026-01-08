package com.example.EasyKartBackend.service;

import com.example.EasyKartBackend.entity.Cart;
import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.repository.CartRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.util.Collections;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class CartServiceTest {
    @Mock
    private CartRepository cartRepository;
    @InjectMocks
    private CartService cartService;
    private User user;
    private Cart cart;
    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        cart = new Cart();
        cart.setId(100L);
        cart.setUser(user);
        cart.setCartItems(Collections.emptySet());
    }
    @Test
    void getCartByUser_returnsCartOptional() {
        when(cartRepository.findByUserId(user.getId())).thenReturn(Optional.of(cart));
        Optional<Cart> result = cartService.getCartByUser(user);
        assertTrue(result.isPresent());
        assertEquals(user.getId(), result.get().getUser().getId());
        verify(cartRepository).findByUserId(user.getId());
    }
    @Test
    void getCartByUser_returnsEmptyOptional() {
        when(cartRepository.findByUserId(user.getId())).thenReturn(Optional.empty());
        Optional<Cart> result = cartService.getCartByUser(user);
        assertFalse(result.isPresent());
        verify(cartRepository).findByUserId(user.getId());
    }
    @Test
    void getOrCreateCart_existingCart_returned() {
        when(cartRepository.findByUserId(user.getId())).thenReturn(Optional.of(cart));
        Cart result = cartService.getOrCreateCart(user);
        assertEquals(cart.getId(), result.getId());
        verify(cartRepository, never()).save(any(Cart.class));
    }
    @Test
    void getOrCreateCart_noCart_createdAndSaved() {
        when(cartRepository.findByUserId(user.getId())).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> {
            Cart c = inv.getArgument(0);
            c.setId(101L);
            return c;
        });
        Cart result = cartService.getOrCreateCart(user);
        assertEquals(101L, result.getId());
        assertEquals(user.getId(), result.getUser().getId());
        verify(cartRepository).save(any(Cart.class));
    }
}