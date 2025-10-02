package com.example.demo.Repository;

import com.example.demo.Entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Check if order number already exists (for uniqueness validation)
     */
    boolean existsByOrderNumber(String orderNumber);

    /**
     * Find orders by user ID using parameterized query (SQL injection safe)
     */
    @Query("SELECT o FROM Order o WHERE o.user.id = :userId")
    List<Order> findByUserId(@Param("userId") Long userId);

    /**
     * Find orders by order number (case insensitive, SQL injection safe)
     */
    @Query("SELECT o FROM Order o WHERE UPPER(o.orderNumber) = UPPER(:orderNumber)")
    List<Order> findByOrderNumberIgnoreCase(@Param("orderNumber") String orderNumber);
}
