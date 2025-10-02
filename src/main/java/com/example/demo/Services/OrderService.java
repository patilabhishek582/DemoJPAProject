package com.example.demo.Services;

import com.example.demo.Entities.Order;
import com.example.demo.Entities.Product;
import com.example.demo.Entities.User;
import com.example.demo.Repository.OrderRepository;
import com.example.demo.Repository.UserRepository;
import com.example.demo.Repository.ProductRepository;
import com.example.demo.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import java.math.BigDecimal;

@Service
@Transactional
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SecurityUtil securityUtil;

    public Order createOrder(@Valid Long userId, @Valid List<Long> productIds, @Valid String orderNumber) {
        // Validate and sanitize inputs
        Long validatedUserId = securityUtil.validateId(userId);
        String sanitizedOrderNumber = securityUtil.validateAndSanitizeOrderNumber(orderNumber);

        // Validate product IDs
        if (productIds == null || productIds.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one product");
        }

        if (productIds.size() > 50) {
            throw new IllegalArgumentException("Order cannot contain more than 50 products");
        }

        // Check for duplicate order number to prevent conflicts
        if (orderRepository.existsByOrderNumber(sanitizedOrderNumber)) {
            throw new IllegalArgumentException("Order number already exists: " + sanitizedOrderNumber);
        }

        // Fetch and validate user
        User user = userRepository.findById(validatedUserId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + validatedUserId));

        // Fetch and validate products
        List<Product> products = new ArrayList<>();
        for (Long productId : productIds) {
            Long validatedProductId = securityUtil.validateId(productId);
            Product product = productRepository.findById(validatedProductId)
                    .orElseThrow(() -> new RuntimeException("Product not found with id: " + validatedProductId));

            // Prevent duplicate products in the same order
            if (!products.contains(product)) {
                products.add(product);
            }
        }

        if (products.isEmpty()) {
            throw new IllegalArgumentException("No valid products found for the order");
        }

        // Create and save order
        Order order = new Order();
        order.setOrderNumber(sanitizedOrderNumber);
        order.setUser(user);
        order.setProducts(products);

        return orderRepository.save(order);
    }

    public Optional<Order> getOrderById(Long orderId) {
        Long validatedId = securityUtil.validateId(orderId);
        return orderRepository.findById(validatedId);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public List<Order> getOrdersByUserId(Long userId) {
        Long validatedUserId = securityUtil.validateId(userId);
        User user = userRepository.findById(validatedUserId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + validatedUserId));
        return user.getOrders();
    }

    public void deleteOrder(Long orderId) {
        Long validatedId = securityUtil.validateId(orderId);
        if (!orderRepository.existsById(validatedId)) {
            throw new RuntimeException("Order not found with id: " + validatedId);
        }
        orderRepository.deleteById(validatedId);
    }

    public Order addProductToOrder(Long orderId, Long productId) {
        Long validatedOrderId = securityUtil.validateId(orderId);
        Long validatedProductId = securityUtil.validateId(productId);

        Order order = orderRepository.findById(validatedOrderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + validatedOrderId));

        Product product = productRepository.findById(validatedProductId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + validatedProductId));

        List<Product> products = order.getProducts();
        if (products == null) {
            products = new ArrayList<>();
        }

        // Check if product already exists in order
        if (products.contains(product)) {
            throw new IllegalArgumentException("Product is already in the order");
        }

        // Check maximum products limit
        if (products.size() >= 50) {
            throw new IllegalArgumentException("Order cannot contain more than 50 products");
        }

        products.add(product);
        order.setProducts(products);

        return orderRepository.save(order);
    }

    public Order removeProductFromOrder(Long orderId, Long productId) {
        Long validatedOrderId = securityUtil.validateId(orderId);
        Long validatedProductId = securityUtil.validateId(productId);

        Order order = orderRepository.findById(validatedOrderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + validatedOrderId));

        List<Product> products = order.getProducts();
        if (products == null || products.isEmpty()) {
            throw new IllegalArgumentException("Order has no products to remove");
        }

        boolean removed = products.removeIf(product -> product.getId().equals(validatedProductId));

        if (!removed) {
            throw new IllegalArgumentException("Product not found in order");
        }

        if (products.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one product");
        }

        order.setProducts(products);
        return orderRepository.save(order);
    }

    public BigDecimal calculateOrderTotal(Long orderId) {
        Long validatedId = securityUtil.validateId(orderId);

        Order order = orderRepository.findById(validatedId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + validatedId));

        List<Product> products = order.getProducts();
        if (products == null || products.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return products.stream()
                .map(product -> product.getPrice() != null ? product.getPrice() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
