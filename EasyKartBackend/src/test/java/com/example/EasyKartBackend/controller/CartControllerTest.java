package com.example.EasyKartBackend.controller;
import com.example.EasyKartBackend.dto.CartDTO;
import com.example.EasyKartBackend.dto.CartItemDTO;
import com.example.EasyKartBackend.entity.Cart;
import com.example.EasyKartBackend.entity.CartItem;
import com.example.EasyKartBackend.entity.Product;
import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.service.CartItemService;
import com.example.EasyKartBackend.service.CartService;
import com.example.EasyKartBackend.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.security.Principal;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class CartControllerTest {
    @Mock private CartService cartService;
    @Mock private CartItemService cartItemService;
    @Mock private UserService userService;
    @InjectMocks private CartController cartController;
    private User user;
    private Cart cart;
    private CartItem cartItem;
    private Principal principal;
    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        cart = new Cart();
        cart.setId(5L);
        cart.setUser(user);
        cart.getCartItems().clear();
        Product product = new Product();
        product.setId(100L);
        product.setName("Sample Product");
        cartItem = new CartItem();
        cartItem.setId(200L);
        cartItem.setProduct(product);
        cartItem.setQuantity(3);
        cartItem.setCart(cart);
        cart.getCartItems().add(cartItem);
        principal = () -> "testuser";
    }
    @Test
    void getCart_userFound_returnsCartDTO() {
        when(userService.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(cartService.getCartByUser(user)).thenReturn(Optional.of(cart));
        ResponseEntity<CartDTO> response = cartController.getCart(principal);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        CartDTO dto = response.getBody();
        assertNotNull(dto);
        assertFalse(dto.getItems().isEmpty());
    }
    @Test
    void getCart_userNotFound_returns401() {
        when(userService.findByUsername("testuser")).thenReturn(Optional.empty());
        ResponseEntity<CartDTO> response = cartController.getCart(principal);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNull(response.getBody());
    }
    @Test
    void getCart_noCart_returnsEmptyList() {
        when(userService.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(cartService.getCartByUser(user)).thenReturn(Optional.empty());
        ResponseEntity<CartDTO> response = cartController.getCart(principal);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().getItems().isEmpty());
    }
    @Test
    void addToCart_userFound_returnsCreated() {
        CartItemDTO dto = new CartItemDTO();
        dto.setProductId(100L);
        dto.setQuantity(3);
        when(userService.findByUsername("testuser")).thenReturn(Optional.of(user));
        ResponseEntity<HttpStatus> response = cartController.addToCart(dto, principal);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(cartItemService).addItemToCart(100L, 3, user);
    }
    @Test
    void addToCart_userNotFound_returns401() {
        CartItemDTO dto = new CartItemDTO();
        when(userService.findByUsername("testuser")).thenReturn(Optional.empty());
        ResponseEntity<HttpStatus> response = cartController.addToCart(dto, principal);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }
    @Test
    void updateCartItem_userFound_returnsOk() {
        CartItemDTO dto = new CartItemDTO();
        dto.setQuantity(5);
        when(userService.findByUsername("testuser")).thenReturn(Optional.of(user));
        ResponseEntity<HttpStatus> response = cartController.updateCartItem(200L, dto, principal);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(cartItemService).updateCartItemQuantity(200L, 5, user);
    }
    @Test
    void updateCartItem_userNotFound_returns401() {
        CartItemDTO dto = new CartItemDTO();
        when(userService.findByUsername("testuser")).thenReturn(Optional.empty());
        ResponseEntity<HttpStatus> response = cartController.updateCartItem(200L, dto, principal);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }
    @Test
    void removeCartItem_userFound_returnsOk() {
        when(userService.findByUsername("testuser")).thenReturn(Optional.of(user));
        ResponseEntity<HttpStatus> response = cartController.removeCartItem(200L, principal);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(cartItemService).removeItemFromCart(200L, user);
    }
    @Test
    void removeCartItem_userNotFound_returns401() {
        when(userService.findByUsername("testuser")).thenReturn(Optional.empty());
        ResponseEntity<HttpStatus> response = cartController.removeCartItem(200L, principal);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }
}