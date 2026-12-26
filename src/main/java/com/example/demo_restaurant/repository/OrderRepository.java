package com.example.demo_restaurant.repository;

import com.example.demo_restaurant.model.Order;
import com.example.demo_restaurant.model.enums.OrderStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, Long> {
    @EntityGraph(attributePaths = {"customer", "items", "items.dish"})
    List<Order> findAllByOrderByIdDesc();

    List<Order> findByStatus(OrderStatus status);

    Optional<Order> findByIdAndTrackingToken(Long id, UUID trackingToken);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.id = :id")
    Optional<Order> findForUpdate(@Param("id") Long id);
}