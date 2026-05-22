package com.farmerisland.repository;

import com.farmerisland.domain.entity.Order;
import com.farmerisland.domain.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    Optional<Order> findByOrderNumber(String orderNumber);

    @Query("SELECT DISTINCT o FROM Order o JOIN o.items oi WHERE oi.farmer.id = :farmerId ORDER BY o.createdAt DESC")
    Page<Order> findByFarmerId(@Param("farmerId") Long farmerId, Pageable pageable);

    long countByStatus(OrderStatus status);
    List<Order> findTop10ByOrderByCreatedAtDesc();
}
