package com.djamware.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.djamware.order.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
