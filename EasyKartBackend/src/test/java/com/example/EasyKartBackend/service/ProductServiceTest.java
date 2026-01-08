package com.example.EasyKartBackend.service;
import com.example.EasyKartBackend.dto.ProductDTO;
import com.example.EasyKartBackend.entity.Product;
import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.exception.UnauthorizedActionException;
import com.example.EasyKartBackend.repository.ProductRepository;
import org.junit.jupiter.api.*;
import org.mockito.*;
import org.springframework.mock.web.MockMultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class ProductServiceTest {
    @Mock private ProductRepository productRepository;
    @InjectMocks private ProductService productService;
    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }
    @Test
    void testGetAllProducts_returnsList() {
        List<Product> list = List.of(new Product());
        when(productRepository.findAll()).thenReturn(list);
        List<Product> result = productService.getAllProducts();
        assertThat(result).hasSize(1);
        verify(productRepository).findAll();
    }
    @Test
    void testCreateProduct_withImageUploadsProduct() throws IOException {
        ProductDTO dto = new ProductDTO();
        dto.setName("Test Product");
        dto.setPrice(99.0);
        dto.setQuantity(10);
        User seller = new User();
        seller.setId(100L);
        MockMultipartFile image = new MockMultipartFile("image", "image.jpg", "image/jpeg", "data".getBytes());
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        Product result = productService.createProduct(dto, image, seller);
        assertEquals("Test Product", result.getName());
        assertEquals(seller, result.getSeller());
        assertThat(result.getImageUrl()).isNotNull();
        verify(productRepository).save(any(Product.class));
        // Optionally check file exists and cleanup (not really needed for unit)
        Path path = Path.of("uploads/product-images").resolve(result.getImageUrl());
        assertTrue(Files.exists(path));
        Files.deleteIfExists(path);
    }
    @Test
    void testUpdateProductWithImage_authorizedUpdate() throws IOException {
        Long id = 1L;
        Product existing = new Product();
        existing.setId(id);
        User seller = new User();
        seller.setId(100L);
        existing.setSeller(seller);
        ProductDTO updatedDto = new ProductDTO();
        updatedDto.setName("Updated Product");
        updatedDto.setPrice(199.0);
        MockMultipartFile newImage = new MockMultipartFile("image", "new.jpg", "image/jpeg", "newdata".getBytes());
        when(productRepository.findById(id)).thenReturn(Optional.of(existing));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        // Update as the seller (authorized)
        Product updated = productService.updateProductWithImage(id, updatedDto, newImage, seller, false);
        assertEquals("Updated Product", updated.getName());
        assertThat(updated.getImageUrl()).isNotNull();
        verify(productRepository).save(existing);
    }
    @Test
    void testUpdateProductWithImage_unauthorizedThrows() throws IOException {
        Long id = 2L;
        User seller = new User();
        seller.setId(100L);
        User otherUser = new User();
        otherUser.setId(200L);
        Product existing = new Product();
        existing.setId(id);
        existing.setSeller(otherUser);
        ProductDTO updatedDto = new ProductDTO();
        when(productRepository.findById(id)).thenReturn(Optional.of(existing));
        UnauthorizedActionException ex = assertThrows(UnauthorizedActionException.class, () ->
                productService.updateProductWithImage(id, updatedDto, null, seller, false));
        assertEquals("You are not authorized to update this product", ex.getMessage());
    }
    @Test
    void testDeleteProduct_returnsProductId() {
        Long productId = 10L;
        doNothing().when(productRepository).deleteById(productId);
        Long deletedId = productService.deleteProduct(productId);
        assertEquals(productId, deletedId);
        verify(productRepository).deleteById(productId);
    }
    @Test
    void testFindById_exists() {
        Product product = new Product();
        product.setId(5L);
        when(productRepository.findById(5L)).thenReturn(Optional.of(product));
        Product found = productService.findById(5L);
        assertNotNull(found);
        assertEquals(5L, found.getId());
    }
    @Test
    void testFindById_notExists() {
        when(productRepository.findById(3L)).thenReturn(Optional.empty());
        Product found = productService.findById(3L);
        assertNull(found);
    }
    @Test
    void testFindBySeller() {
        User seller = new User();
        seller.setId(50L);
        List<Product> list = List.of(new Product());
        when(productRepository.findBySeller(seller)).thenReturn(list);
        List<Product> result = productService.findBySeller(seller);
        assertThat(result).hasSize(1);
    }
    @Test
    void testFindByCategory() {
        List<Product> list = List.of(new Product());
        when(productRepository.findByCategory("Electronics")).thenReturn(list);
        List<Product> result = productService.findByCategory("Electronics");
        assertThat(result).hasSize(1);
    }
    @Test
    void testFindByBrand() {
        List<Product> list = List.of(new Product());
        when(productRepository.findByBrand("Sony")).thenReturn(list);
        List<Product> result = productService.findByBrand("Sony");
        assertThat(result).hasSize(1);
    }
    @Test
    void testFindByNameContainingIgnoreCase() {
        List<Product> list = List.of(new Product());
        when(productRepository.findByNameContainingIgnoreCase("phone")).thenReturn(list);
        List<Product> result = productService.findByNameContainingIgnoreCase("phone");
        assertThat(result).hasSize(1);
    }
}