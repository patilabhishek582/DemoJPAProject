package com.example.demo.Controllers;

import com.example.demo.Entities.Order;
import com.example.demo.Services.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/orders")
@Validated
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public ResponseEntity<?> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        try {
            Order order = orderService.createOrder(
                request.getUserId(),
                request.getProductIds(),
                request.getOrderNumber()
            );
            return ResponseEntity.ok(order);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Validation Error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Business Rule Error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new ErrorResponse("Server Error", "An error occurred while creating the order"));
        }
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        try {
            List<Order> orders = orderService.getAllOrders();
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(@PathVariable @Min(value = 1, message = "ID must be positive") Long id) {
        try {
            Optional<Order> order = orderService.getOrderById(id);
            if (order.isPresent()) {
                return ResponseEntity.ok(order.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Validation Error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new ErrorResponse("Server Error", "An error occurred while retrieving the order"));
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getOrdersByUserId(@PathVariable @Min(value = 1, message = "User ID must be positive") Long userId) {
        try {
            List<Order> orders = orderService.getOrdersByUserId(userId);
            return ResponseEntity.ok(orders);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Validation Error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(new ErrorResponse("Not Found", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new ErrorResponse("Server Error", "An error occurred while retrieving orders"));
        }
    }

    @GetMapping("/{id}/total")
    public ResponseEntity<?> calculateOrderTotal(@PathVariable @Min(value = 1, message = "ID must be positive") Long id) {
        try {
            BigDecimal total = orderService.calculateOrderTotal(id);
            return ResponseEntity.ok(new OrderTotalResponse(id, total));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Validation Error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(new ErrorResponse("Not Found", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new ErrorResponse("Server Error", "An error occurred while calculating order total"));
        }
    }

    @PostMapping("/{orderId}/products/{productId}")
    public ResponseEntity<?> addProductToOrder(
            @PathVariable @Min(value = 1, message = "Order ID must be positive") Long orderId,
            @PathVariable @Min(value = 1, message = "Product ID must be positive") Long productId) {
        try {
            Order order = orderService.addProductToOrder(orderId, productId);
            return ResponseEntity.ok(order);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Validation Error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Business Rule Error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new ErrorResponse("Server Error", "An error occurred while adding product to order"));
        }
    }

    @DeleteMapping("/{orderId}/products/{productId}")
    public ResponseEntity<?> removeProductFromOrder(
            @PathVariable @Min(value = 1, message = "Order ID must be positive") Long orderId,
            @PathVariable @Min(value = 1, message = "Product ID must be positive") Long productId) {
        try {
            Order order = orderService.removeProductFromOrder(orderId, productId);
            return ResponseEntity.ok(order);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Validation Error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Business Rule Error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new ErrorResponse("Server Error", "An error occurred while removing product from order"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOrder(@PathVariable @Min(value = 1, message = "ID must be positive") Long id) {
        try {
            orderService.deleteOrder(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(new ErrorResponse("Not Found", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new ErrorResponse("Server Error", "An error occurred while deleting the order"));
        }
    }

    // Request DTO with validation
    public static class CreateOrderRequest {
        @Min(value = 1, message = "User ID must be positive")
        private Long userId;

        @NotEmpty(message = "Product IDs cannot be empty")
        @Size(min = 1, max = 50, message = "Order must contain between 1 and 50 products")
        private List<@Min(value = 1, message = "Product ID must be positive") Long> productIds;

        @jakarta.validation.constraints.Pattern(regexp = "^[A-Z0-9\\-]{3,20}$", message = "Order number must be 3-20 characters, uppercase letters, numbers, and hyphens only")
        private String orderNumber;

        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }

        public List<Long> getProductIds() { return productIds; }
        public void setProductIds(List<Long> productIds) { this.productIds = productIds; }

        public String getOrderNumber() { return orderNumber; }
        public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    }

    // Response DTOs
    public static class OrderTotalResponse {
        private Long orderId;
        private BigDecimal total;

        public OrderTotalResponse(Long orderId, BigDecimal total) {
            this.orderId = orderId;
            this.total = total;
        }

        public Long getOrderId() { return orderId; }
        public void setOrderId(Long orderId) { this.orderId = orderId; }

        public BigDecimal getTotal() { return total; }
        public void setTotal(BigDecimal total) { this.total = total; }
    }

    public static class ErrorResponse {
        private String error;
        private String message;

        public ErrorResponse(String error, String message) {
            this.error = error;
            this.message = message;
        }

        public String getError() { return error; }
        public void setError(String error) { this.error = error; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}
