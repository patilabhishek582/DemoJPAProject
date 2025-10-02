package com.example.demo.Services;

import com.example.demo.Entities.Product;
import com.example.demo.Repository.ProductRepository;
import com.example.demo.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SecurityUtil securityUtil;

    public Product saveProduct(@Valid Product product) {
        // Validate and sanitize product name
        if (product.getName() != null) {
            String sanitizedName = securityUtil.validateAndSanitizeProductName(product.getName());
            product.setName(sanitizedName);
        }

        // Validate price
        if (product.getPrice() != null) {
            BigDecimal validatedPrice = securityUtil.validatePrice(product.getPrice());
            product.setPrice(validatedPrice);
        }

        return productRepository.save(product);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> getProductById(Long id) {
        // Validate ID to prevent injection
        Long validatedId = securityUtil.validateId(id);
        return productRepository.findById(validatedId);
    }

    public void deleteProduct(Long id) {
        Long validatedId = securityUtil.validateId(id);
        if (!productRepository.existsById(validatedId)) {
            throw new RuntimeException("Product not found with id: " + validatedId);
        }
        productRepository.deleteById(validatedId);
    }

    public Product updateProduct(Long id, @Valid Product productUpdate) {
        Long validatedId = securityUtil.validateId(id);

        Product existingProduct = productRepository.findById(validatedId)
            .orElseThrow(() -> new RuntimeException("Product not found with id: " + validatedId));

        // Validate and sanitize updated fields
        if (productUpdate.getName() != null) {
            String sanitizedName = securityUtil.validateAndSanitizeProductName(productUpdate.getName());
            existingProduct.setName(sanitizedName);
        }

        if (productUpdate.getPrice() != null) {
            BigDecimal validatedPrice = securityUtil.validatePrice(productUpdate.getPrice());
            existingProduct.setPrice(validatedPrice);
        }

        return productRepository.save(existingProduct);
    }
}
