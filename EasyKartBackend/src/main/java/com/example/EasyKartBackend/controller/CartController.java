package com.example.EasyKartBackend.controller;

import com.example.EasyKartBackend.dto.CartDTO;
import com.example.EasyKartBackend.dto.CartItemDTO;
import com.example.EasyKartBackend.entity.Cart;
import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.service.CartItemService;
import com.example.EasyKartBackend.service.CartService;
import com.example.EasyKartBackend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.*;
/**
 * Controller responsible for handling cart operations:
 * - Get user cart
 * - Add item to cart
 * - Update item quantity
 * - Remove item from cart
 */
@RestController
@RequestMapping("/cart")
@Tag(name = "4. Cart", description = "Manages shopping cart operations for users.")
public class CartController {
    private final CartService cartService;
    private final CartItemService cartItemService;
    private final UserService userService;
    public CartController(
            @Autowired CartService cartService,
            @Autowired CartItemService cartItemService,
            @Autowired UserService userService
    ) {
        this.cartService = cartService;
        this.cartItemService = cartItemService;
        this.userService = userService;
    }
    // -------------------------------------------------------------------------
    // 🛒 GET CART ITEMS
    // -------------------------------------------------------------------------
    /**
     * Retrieves the current authenticated user's cart.
     *
     * @param principal Authenticated user principal
     * @return List of cart items wrapped in CartDTO
     */
    @Operation(
            summary = "Get current user's cart",
            description = "Fetches all items present in the authenticated user's shopping cart."
    )
    @ApiResponse(responseCode = "200", description = "Cart items fetched successfully")
    @ApiResponse(responseCode = "401", description = "User not authenticated")
    @PreAuthorize("hasRole('USER')")
    @GetMapping
    public ResponseEntity<CartDTO> getCart(Principal principal) {
        User user = userService.findByUsername(principal.getName()).orElse(null);
        if (user == null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        Optional<Cart> cartOpt = cartService.getCartByUser(user);
        if (cartOpt.isEmpty())
            return ResponseEntity.ok(new CartDTO(Collections.emptyList()));
        Cart cart = cartOpt.get();
        List<CartItemDTO> items = cart.getCartItems()
                .stream()
                .map(CartItemDTO::fromEntity)
                .toList();
        return ResponseEntity.ok(new CartDTO(items));
    }
    // -------------------------------------------------------------------------
    // 🛒 ADD ITEM TO CART
    // -------------------------------------------------------------------------
    /**
     * Adds a product to the authenticated user's cart.
     *
     * @param dto Data containing productId and quantity
     * @param principal Authenticated user principal
     * @return CREATED status if item added successfully
     */
    @Operation(
            summary = "Add product to cart",
            description = "Adds the specified product to the user's cart. If already present, quantity increases."
    )
    @ApiResponse(responseCode = "201", description = "Item added to cart successfully")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @PreAuthorize("hasAnyRole('USER','SELLER','ADMIN')")
    @PostMapping
    public ResponseEntity<HttpStatus> addToCart(@RequestBody CartItemDTO dto, Principal principal) {
        User user = userService.findByUsername(principal.getName()).orElse(null);
        if (user == null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        cartItemService.addItemToCart(dto.getProductId(), dto.getQuantity(), user);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
    // -------------------------------------------------------------------------
    // 🛒 UPDATE CART ITEM QUANTITY
    // -------------------------------------------------------------------------
    /**
     * Updates quantity of a cart item.
     *
     * @param cartItemId ID of cart item to update
     * @param dto Contains new quantity
     * @param principal Authenticated user
     * @return OK status after updating
     */
    @Operation(
            summary = "Update cart item quantity",
            description = "Updates the quantity of an existing cart item."
    )
    @ApiResponse(responseCode = "200", description = "Quantity updated successfully")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @PreAuthorize("hasAnyRole('USER','SELLER','ADMIN')")
    @PutMapping("/update/{cartItemId}")
    public ResponseEntity<HttpStatus> updateCartItem(
            @PathVariable Long cartItemId,
            @RequestBody CartItemDTO dto,
            Principal principal) {
        User user = userService.findByUsername(principal.getName()).orElse(null);
        if (user == null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        cartItemService.updateCartItemQuantity(cartItemId, dto.getQuantity(), user);
        return ResponseEntity.ok().build();
    }
    // -------------------------------------------------------------------------
    // 🛒 REMOVE ITEM FROM CART
    // -------------------------------------------------------------------------
    /**
     * Removes a specific item from the user's cart.
     *
     * @param cartItemId ID of the item to remove
     * @param principal Authenticated user
     * @return OK status after removal
     */
    @Operation(
            summary = "Remove item from cart",
            description = "Deletes an item from the authenticated user's cart."
    )
    @ApiResponse(responseCode = "200", description = "Item removed successfully")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @PreAuthorize("hasAnyRole('USER','SELLER','ADMIN')")
    @DeleteMapping("/remove/{cartItemId}")
    public ResponseEntity<HttpStatus> removeCartItem(
            @PathVariable Long cartItemId,
            Principal principal) {
        User user = userService.findByUsername(principal.getName()).orElse(null);
        if (user == null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        cartItemService.removeItemFromCart(cartItemId, user);
        return ResponseEntity.ok().build();
    }
}