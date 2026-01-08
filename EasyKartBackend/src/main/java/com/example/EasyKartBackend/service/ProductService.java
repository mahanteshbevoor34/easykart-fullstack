package com.example.EasyKartBackend.service;

import com.example.EasyKartBackend.dto.ProductDTO;
import com.example.EasyKartBackend.entity.Product;
import com.example.EasyKartBackend.entity.User;
import com.example.EasyKartBackend.exception.UnauthorizedActionException;
import com.example.EasyKartBackend.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;
/**
 * Service class responsible for managing product operations such as
 * creation, updating, deletion, searching, and image handling.
 */
@Service
public class ProductService {
    private static final Logger log = LoggerFactory.getLogger(ProductService.class);
    private final ProductRepository productRepository;
    public ProductService(@Autowired ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    /**
     * Fetches all products stored in the database.
     *
     * @return list of all products
     */
    public List<Product> getAllProducts() {
        log.info("Fetching all products");
        return productRepository.findAll();
    }
    /**
     * Creates a new product along with optional image upload.
     *
     * @param productDto product data transfer object
     * @param image      product image file (optional)
     * @param seller     seller user who is adding the product
     * @return saved Product entity
     * @throws IOException if image saving fails
     */
    public Product createProduct(ProductDTO productDto, MultipartFile image, User seller) throws IOException {
        log.info("Creating new product for seller: {}", seller.getUsername());
        Product product = new Product();
        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setPrice(productDto.getPrice());
        product.setQuantity(productDto.getQuantity());
        product.setCategory(productDto.getCategory());
        product.setBrand(productDto.getBrand());
        product.setSeller(seller);
        // Handle image upload
        if (image != null && !image.isEmpty()) {
            log.info("Uploading product image for: {}", productDto.getName());
            Path uploadsDir = Paths.get("uploads/product-images");
            if (!Files.exists(uploadsDir)) {
                Files.createDirectories(uploadsDir);
                log.info("Product image directory created at {}", uploadsDir.toAbsolutePath());
            }
            String filename = UUID.randomUUID() + "_" + image.getOriginalFilename();
            Path imagePath = uploadsDir.resolve(filename);
            Files.copy(image.getInputStream(), imagePath, StandardCopyOption.REPLACE_EXISTING);
            product.setImageUrl(filename);
            log.info("Image uploaded successfully: {}", filename);
        }
        Product savedProduct = productRepository.save(product);
        log.info("Product created successfully with ID: {}", savedProduct.getId());
        return savedProduct;
    }
    /**
     * Updates an existing product including optional replacement of image.
     * Only admin or the product's seller is allowed to update.
     *
     * @param id         product ID
     * @param productDto updated product data
     * @param image      new image (optional)
     * @param seller     current logged-in seller
     * @param isAdmin    whether the user is admin
     * @return updated Product entity
     * @throws IOException if image upload/delete fails
     */
    public Product updateProductWithImage(Long id, ProductDTO productDto, MultipartFile image,
                                          User seller, boolean isAdmin)
            throws IOException {
        log.info("Updating product with ID: {}", id);
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        // Authorization check
        if (!isAdmin && !existing.getSeller().getId().equals(seller.getId())) {
            log.warn("Unauthorized update attempt by user: {}", seller.getUsername());
            throw new UnauthorizedActionException("You are not authorized to update this product");
        }
        // Update fields
        existing.setName(productDto.getName());
        existing.setDescription(productDto.getDescription());
        existing.setPrice(productDto.getPrice());
        existing.setQuantity(productDto.getQuantity());
        existing.setCategory(productDto.getCategory());
        existing.setBrand(productDto.getBrand());
        if (productDto.getImageUrl() != null) {
            existing.setImageUrl(productDto.getImageUrl());
        }
        // Handle image update
        if (image != null && !image.isEmpty()) {
            Path uploadsDir = Paths.get("uploads/product-images");
            if (!Files.exists(uploadsDir)) {
                Files.createDirectories(uploadsDir);
                log.info("Created image directory: {}", uploadsDir.toAbsolutePath());
            }
            // Delete old image
            if (existing.getImageUrl() != null) {
                Path oldImagePath = uploadsDir.resolve(existing.getImageUrl());
                try {
                    Files.deleteIfExists(oldImagePath);
                    log.info("Old image deleted: {}", existing.getImageUrl());
                } catch (IOException e) {
                    log.warn("Failed to delete old image: {}", existing.getImageUrl());
                }
            }
            // Upload new image
            String filename = UUID.randomUUID() + "_" + image.getOriginalFilename();
            Path imagePath = uploadsDir.resolve(filename);
            Files.copy(image.getInputStream(), imagePath, StandardCopyOption.REPLACE_EXISTING);
            existing.setImageUrl(filename);
            log.info("New image uploaded: {}", filename);
        }
        Product updated = productRepository.save(existing);
        log.info("Product updated successfully: {}", updated.getId());
        return updated;
    }
    /**
     * Deletes a product by its ID.
     *
     * @param productId product ID
     * @return deleted product ID
     */
    public Long deleteProduct(Long productId) {
        log.info("Deleting product with ID: {}", productId);
        productRepository.deleteById(productId);
        return productId;
    }
    /**
     * Finds a product by its ID.
     *
     * @param productId product ID
     * @return product or null
     */
    public Product findById(Long productId) {
        log.info("Fetching product by ID: {}", productId);
        return productRepository.findById(productId).orElse(null);
    }
    public List<Product> findBySeller(User seller) {
        log.info("Fetching products for seller: {}", seller.getUsername());
        return productRepository.findBySeller(seller);
    }
    public List<Product> findByCategory(String category) {
        log.info("Fetching products for category: {}", category);
        return productRepository.findByCategory(category);
    }
    public List<Product> findByBrand(String brand) {
        log.info("Fetching products for brand: {}", brand);
        return productRepository.findByBrand(brand);
    }
    public List<Product> findByNameContainingIgnoreCase(String keyword) {
        log.info("Searching products with keyword: {}", keyword);
        return productRepository.findByNameContainingIgnoreCase(keyword);
    }
}