package com.quickbox.repository;

import com.quickbox.model.Order;
import com.quickbox.model.OrderStatus;
import com.quickbox.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByTrackingCode(String trackingCode);
    List<Order> findByStatus(OrderStatus status);
    List<Order> findByClient(User client);
    List<Order> findByRider(User rider);
    List<Order> findByClientAndStatus(User client, OrderStatus status);
    List<Order> findByRiderAndStatus(User rider, OrderStatus status);
    List<Order> findByCreatedAtBetween(LocalDateTime from, LocalDateTime to);
    List<Order> findByStatusIn(List<OrderStatus> statuses);
    long countByStatus(OrderStatus status);
    long countByStatusIn(List<OrderStatus> statuses);
}

