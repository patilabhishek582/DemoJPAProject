package com.example.demo.util;

import com.example.demo.Entities.Address;
import com.example.demo.Entities.Product;
import com.example.demo.Entities.User;
import com.example.demo.Repository.UserRepository;
import com.example.demo.Repository.ProductRepository;
import com.example.demo.Services.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderService orderService;

    @Override
    public void run(String... args) throws Exception {
        // Create sample addresses and users
        Address address1 = new Address();
        address1.setStreet("123 Main St");
        address1.setCity("New York");
        address1.setState("NY");
        address1.setZip("10001");

        Address address2 = new Address();
        address2.setStreet("456 Oak Ave");
        address2.setCity("Los Angeles");
        address2.setState("CA");
        address2.setZip("90210");

        // Create users with addresses (OneToOne relationship)
        User user1 = new User();
        user1.setName("John Doe");
        user1.setAddress(address1);

        User user2 = new User();
        user2.setName("Jane Smith");
        user2.setAddress(address2);

        userRepository.save(user1);
        userRepository.save(user2);

        // Create sample products
        Product product1 = new Product();
        product1.setName("Laptop");
        product1.setPrice(new BigDecimal("999.99"));

        Product product2 = new Product();
        product2.setName("Mouse");
        product2.setPrice(new BigDecimal("29.99"));

        Product product3 = new Product();
        product3.setName("Keyboard");
        product3.setPrice(new BigDecimal("79.99"));

        Product product4 = new Product();
        product4.setName("Monitor");
        product4.setPrice(new BigDecimal("299.99"));

        productRepository.save(product1);
        productRepository.save(product2);
        productRepository.save(product3);
        productRepository.save(product4);

        // Create orders using OrderService (demonstrates OneToMany and ManyToMany relationships)
        orderService.createOrder(
            user1.getId(),
            Arrays.asList(product1.getId() ,product2.getId()),
            "ORD-001"
        );

        orderService.createOrder(
            user1.getId(),
            Arrays.asList(product3.getId()),
            "ORD-002"
        );

        orderService.createOrder(
            user2.getId(),
            Arrays.asList(product4.getId(), product3.getId()),
            "ORD-003"
        );

        System.out.println("Sample data initialized successfully!");
        System.out.println("Users created: " + userRepository.count());
        System.out.println("Products created: " + productRepository.count());
        System.out.println("Orders created: " + orderService.getAllOrders().size());
    }
}
