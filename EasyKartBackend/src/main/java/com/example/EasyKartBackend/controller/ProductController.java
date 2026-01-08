package com.example.EasyKartBackend.controller;

import com.example.EasyKartBackend.dto.ProductDTO;
import com.example.EasyKartBackend.entity.Product;
import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.service.ProductService;
import com.example.EasyKartBackend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import java.io.IOException;
import java.security.Principal;
import java.util.*;
/**
 * Controller responsible for handling product-related operations such as
 * listing, searching, creating, updating, and deleting products.
 */
@RestController
@RequestMapping("/products")
@Tag(name = "3. Products", description = "Manage and browse products")
public class ProductController {
    private final ProductService productService;
    private final UserService userService;
    public ProductController(@Autowired ProductService productService,
                             @Autowired UserService userService) {
        this.productService = productService;
        this.userService = userService;
    }
    /**
     * Fetch all available products.
     *
     * @return List of all products.
     */
    @Operation(
            summary = "Get all products",
            description = "Returns a list of all products available in the platform."
    )
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }
    /**
     * Fetch a product by its ID.
     *
     * @param id Product ID
     * @return Product details if found, otherwise 404
     */
    @Operation(
            summary = "Get product by ID",
            description = "Returns a single product based on the provided ID."
    )
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable Long id) {
        Optional<Product> product = Optional.ofNullable(productService.findById(id));
        return product.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
    /**
     * Search for products by name (case-insensitive).
     *
     * @param q Search query
     * @return Matching products
     */
    @Operation(
            summary = "Search products",
            description = "Search products by name using a case-insensitive query."
    )
    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam String q) {
        return ResponseEntity.ok(productService.findByNameContainingIgnoreCase(q));
    }
    /**
     * Allows Seller/Ad-min to add a new product with image upload.
     *
     * @param productDto Product info
     * @param image Optional product image
     * @param principal Logged-in user
     * @return Newly created product
     */
    @Operation(
            summary = "Add a product (Seller/Admin)",
            description = "Allows approved sellers or admin to add new products.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Product added successfully",
                            content = @Content(mediaType = "application/json")),
                    @ApiResponse(responseCode = "403", description = "Seller not approved")
            }
    )
    @PostMapping(value = "/seller/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    public ResponseEntity<Product> addProduct(
            @RequestPart("product") ProductDTO productDto,
            @RequestPart(value = "image", required = false) MultipartFile image,
            Principal principal) throws IOException {
        User seller = userService.findByUsername(principal.getName()).orElseThrow();
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        if (!isAdmin && !Boolean.TRUE.equals(seller.getSellerApproved())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        }
        Product newProduct = productService.createProduct(productDto, image, seller);
        return ResponseEntity.ok(newProduct);
    }
    /**
     * Gets all products created by a specific seller.
     *
     * @param username Seller user-name
     * @return List of seller's products
     */
    @Operation(
            summary = "Get seller's products",
            description = "Returns all products uploaded by a particular seller."
    )
    @PreAuthorize("hasAnyRole('ADMIN','SELLER')")
    @GetMapping("/seller/{username}")
    public ResponseEntity<List<Product>> getSellerProducts(@PathVariable String username) {
        List<Product> all = productService.getAllProducts();
        List<Product> sellerProducts = all.stream()
                .filter(p -> p.getSeller().getUsername().equals(username))
                .toList();
        return ResponseEntity.ok(sellerProducts);
    }
    /**
     * Updates an existing product.
     *
     * @param id Product ID
     * @param productDto Updated product data
     * @param image Optional new image
     * @param principal Logged-in user
     * @return Updated product
     */
    @Operation(
            summary = "Update product",
            description = "Allows sellers or admin to update a product."
    )
    @PutMapping(value = "/update/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @RequestPart("product") ProductDTO productDto,
            @RequestPart(value = "image", required = false) MultipartFile image,
            Principal principal) throws IOException {
        User seller = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        Product updatedProduct = productService.updateProductWithImage(id, productDto, image, seller, isAdmin);
        return ResponseEntity.ok(updatedProduct);
    }
    /**
     * Deletes a product by ID.
     *
     * @param id Product ID
     * @return Deleted product ID
     */
    @Operation(
            summary = "Delete product",
            description = "Allows admin or seller to delete a product."
    )
    @PreAuthorize("hasAnyRole('ADMIN','SELLER')")
    @DeleteMapping("/{id}/delete")
    public ResponseEntity<Long> deleteProduct(@PathVariable Long id) {
        return ResponseEntity.ok(productService.deleteProduct(id));
    }
}