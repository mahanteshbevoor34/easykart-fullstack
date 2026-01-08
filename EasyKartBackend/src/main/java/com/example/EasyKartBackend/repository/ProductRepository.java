package com.example.EasyKartBackend.repository;
import com.example.EasyKartBackend.entity.Product;
import com.example.EasyKartBackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
/**
 * Repository for Product entity.
 * Provides custom search and filtering support.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByCategory(String category);
    List<Product> findByBrand(String brand);
    List<Product> findByNameContainingIgnoreCase(String name);
    /**
     * Get products listed by a seller.
     */
    List<Product> findBySeller(User seller);
    /**
     * Products with low inventory.
     */
    List<Product> findByQuantityLessThan(Integer quantity);
    /**
     * Get products based on seller ID.
     */
    List<Product> findBySellerId(Long sellerId);
}