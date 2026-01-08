package com.example.EasyKartBackend.service;
import com.example.EasyKartBackend.entity.Cart;
import com.example.EasyKartBackend.entity.CartItem;
import com.example.EasyKartBackend.entity.Product;
import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.exception.UnauthorizedActionException;
import com.example.EasyKartBackend.repository.CartItemRepository;
import com.example.EasyKartBackend.repository.CartRepository;
import com.example.EasyKartBackend.repository.ProductRepository;
import org.junit.jupiter.api.*;
import org.mockito.*;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class CartItemServiceTest {
    @Mock private CartService cartService;
    @Mock private CartItemRepository cartItemRepository;
    @Mock private CartRepository cartRepository;
    @Mock private ProductRepository productRepository;
    @InjectMocks private CartItemService cartItemService;
    private User user;
    private Cart cart;
    private Product product;
    private CartItem cartItem;
    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        cart = new Cart();
        cart.setId(10L);
        cart.setUser(user);
        cart.getCartItems().clear();   // always clear between runs
        product = new Product();
        product.setId(200L);
        product.setName("Test Product");
        product.setImageUrl("img.png");
        cartItem = new CartItem();
        cartItem.setId(333L);
        cartItem.setProduct(product);
        cartItem.setCart(cart);
        cartItem.setQuantity(2);
        cartItem.setImageUrl(product.getImageUrl());
    }
    @Test
    void addItemToCart_addsNewIfAbsent() {
        when(cartService.getOrCreateCart(user)).thenReturn(cart);
        when(productRepository.findById(product.getId())).thenReturn(Optional.of(product));
        when(cartItemRepository.save(any(CartItem.class))).thenAnswer(inv -> {
            CartItem item = inv.getArgument(0);
            item.setId(777L); // simulate DB id
            return item;
        });
        when(cartRepository.save(cart)).thenReturn(cart);
        cartItemService.addItemToCart(product.getId(), 5, user);
        assertThat(cart.getCartItems())
                .anyMatch(ci -> ci.getProduct().getId().equals(product.getId()) && ci.getQuantity() == 5);
        verify(cartItemRepository).save(any(CartItem.class));
        verify(cartRepository).save(cart);
    }
    @Test
    void addItemToCart_incrementsQuantityIfExists() {
        // add existing item
        cart.getCartItems().add(cartItem);
        when(cartService.getOrCreateCart(user)).thenReturn(cart);
        when(productRepository.findById(product.getId())).thenReturn(Optional.of(product));
        when(cartItemRepository.save(cartItem)).thenReturn(cartItem);
        when(cartRepository.save(cart)).thenReturn(cart);
        cartItemService.addItemToCart(product.getId(), 3, user);
        assertEquals(5, cartItem.getQuantity());
        verify(cartItemRepository).save(cartItem);
        verify(cartRepository).save(cart);
    }
    @Test
    void updateCartItemQuantity_authorized() {
        cart.getCartItems().add(cartItem);
        when(cartService.getOrCreateCart(user)).thenReturn(cart);
        when(cartItemRepository.findById(cartItem.getId())).thenReturn(Optional.of(cartItem));
        when(cartItemRepository.save(cartItem)).thenReturn(cartItem);
        cartItemService.updateCartItemQuantity(cartItem.getId(), 8, user);
        assertEquals(8, cartItem.getQuantity());
        verify(cartItemRepository).save(cartItem);
    }
    @Test
    void updateCartItemQuantity_unauthorized() {
        Cart otherCart = new Cart();
        otherCart.setId(999L);
        cartItem.setCart(otherCart);
        when(cartService.getOrCreateCart(user)).thenReturn(cart);
        when(cartItemRepository.findById(cartItem.getId())).thenReturn(Optional.of(cartItem));
        UnauthorizedActionException ex = assertThrows(UnauthorizedActionException.class, () ->
                cartItemService.updateCartItemQuantity(cartItem.getId(), 1, user)
        );
        assertEquals("Unauthorized action", ex.getMessage());
    }
    @Test
    void removeItemFromCart_authorized() {
        cart.getCartItems().add(cartItem);
        when(cartService.getOrCreateCart(user)).thenReturn(cart);
        when(cartItemRepository.findById(cartItem.getId())).thenReturn(Optional.of(cartItem));
        doNothing().when(cartItemRepository).delete(cartItem);
        when(cartRepository.save(cart)).thenReturn(cart);
        cartItemService.removeItemFromCart(cartItem.getId(), user);
        verify(cartItemRepository).delete(cartItem);
        verify(cartRepository).save(cart);
        assertThat(cart.getCartItems()).doesNotContain(cartItem);
    }
    @Test
    void removeItemFromCart_unauthorized() {
        Cart otherCart = new Cart();
        otherCart.setId(222L);
        cartItem.setCart(otherCart);
        when(cartService.getOrCreateCart(user)).thenReturn(cart);
        when(cartItemRepository.findById(cartItem.getId())).thenReturn(Optional.of(cartItem));
        UnauthorizedActionException ex = assertThrows(UnauthorizedActionException.class, () ->
                cartItemService.removeItemFromCart(cartItem.getId(), user)
        );
        assertEquals("Unauthorized action", ex.getMessage());
    }
}