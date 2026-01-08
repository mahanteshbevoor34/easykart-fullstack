package com.example.EasyKartBackend.controller;
import com.example.EasyKartBackend.dto.ProductDTO;
import com.example.EasyKartBackend.entity.Product;
import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.service.ProductService;
import com.example.EasyKartBackend.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import java.io.IOException;
import java.security.Principal;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class ProductControllerTest {
    @Mock private ProductService productService;
    @Mock private UserService userService;
    @InjectMocks private ProductController productController;
    private User user;
    private Principal principal;
    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        user = new User();
        user.setId(1L);
        user.setUsername("sellerUser");
        user.setSellerApproved(true);
        principal = () -> user.getUsername();
        // Setup Authentication with ROLE_ADMIN for tests needing admin
        SecurityContext securityContext = mock(SecurityContext.class);
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(mock(Authentication.class));
    }
    @Test
    void getAllProducts_returnsList() {
        List<Product> products = List.of(new Product());
        when(productService.getAllProducts()).thenReturn(products);
        ResponseEntity<List<Product>> response = productController.getAllProducts();
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(products, response.getBody());
    }
    @Test
    void getProduct_found_returnsProduct() {
        Product product = new Product();
        product.setId(5L);
        when(productService.findById(5L)).thenReturn(product);
        ResponseEntity<Product> response = productController.getProduct(5L);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(product, response.getBody());
    }
    @Test
    void getProduct_notFound_returns404() {
        when(productService.findById(10L)).thenReturn(null);
        ResponseEntity<Product> response = productController.getProduct(10L);
        assertEquals(404, response.getStatusCodeValue());
        assertNull(response.getBody());
    }
    @Test
    void searchProducts_returnsResults() {
        List<Product> products = List.of(new Product());
        when(productService.findByNameContainingIgnoreCase("phone")).thenReturn(products);
        ResponseEntity<List<Product>> response = productController.searchProducts("phone");
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(products, response.getBody());
    }
    @Test
    void addProduct_authorized_returnsProduct() throws IOException {
        // Set up SecurityContext to have ROLE_SELLER to pass authorization check
        Authentication auth = mock(Authentication.class);
        when(auth.getAuthorities()).thenReturn((Collection)Set.of(new SimpleGrantedAuthority("ROLE_SELLER")));
        SecurityContextHolder.getContext().setAuthentication(auth);
        ProductDTO dto = new ProductDTO();
        dto.setName("New Product");
        MockMultipartFile image = new MockMultipartFile("image", "image.jpg", "image/jpeg", "data".getBytes());
        when(userService.findByUsername(user.getUsername())).thenReturn(Optional.of(user));
        Product savedProduct = new Product();
        savedProduct.setId(10L);
        savedProduct.setName("New Product");
        when(productService.createProduct(dto, image, user)).thenReturn(savedProduct);
        ResponseEntity<Product> response = productController.addProduct(dto, image, principal);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(savedProduct, response.getBody());
    }
    @Test
    void addProduct_notApproved_returns403() throws IOException {
        User notApproved = new User();
        notApproved.setUsername("notapproved");
        notApproved.setSellerApproved(false);
        when(userService.findByUsername(notApproved.getUsername())).thenReturn(Optional.of(notApproved));
        Principal badPrincipal = () -> notApproved.getUsername();
        ProductDTO dto = new ProductDTO();
        ResponseEntity<Product> response = productController.addProduct(dto, null, badPrincipal);
        assertEquals(403, response.getStatusCodeValue());
        assertNull(response.getBody());
    }
    @Test
    void getSellerProducts_filtersByUsername() {
        User seller = new User();
        seller.setUsername("sellerUser");
        Product p1 = new Product();
        p1.setSeller(seller);
        // The "other" user must also have a non-null username!
        User anotherSeller = new User();
        anotherSeller.setUsername("other");
        Product p2 = new Product();
        p2.setSeller(anotherSeller);
        List<Product> allProducts = List.of(p1, p2);
        when(productService.getAllProducts()).thenReturn(allProducts);
        ResponseEntity<List<Product>> response = productController.getSellerProducts("sellerUser");
        assertEquals(200, response.getStatusCodeValue());
        assertThat(response.getBody()).contains(p1);
        assertThat(response.getBody()).doesNotContain(p2);
    }
    @Test
    void updateProduct_success() throws IOException {
        // Arrange correct authority in SecurityContextHolder
        Authentication auth = mock(Authentication.class);
        when(auth.getAuthorities()).thenReturn((Collection)
                Collections.singleton(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );
        SecurityContext ctx = mock(SecurityContext.class);
        when(ctx.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(ctx);
        // Arrange user
        User user = new User();
        user.setUsername("admin");
        user.setId(1L);
        Principal principal = () -> "admin";
        // Arrange mocks
        ProductDTO dto = new ProductDTO();
        Product updated = new Product();
        updated.setId(100L);
        when(userService.findByUsername("admin")).thenReturn(Optional.of(user));
        when(productService.updateProductWithImage(
                eq(100L), any(ProductDTO.class), any(), eq(user), eq(true)
        )).thenReturn(updated);
        // Act
        ResponseEntity<Product> response = productController.updateProduct(100L, dto, null, principal);
        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(updated, response.getBody());
    }
    @Test
    void deleteProduct_success() {
        when(productService.deleteProduct(15L)).thenReturn(15L);
        ResponseEntity<Long> response = productController.deleteProduct(15L);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(15L, response.getBody());
    }
}