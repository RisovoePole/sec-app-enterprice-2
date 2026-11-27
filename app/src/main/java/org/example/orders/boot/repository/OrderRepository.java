package org.example.orders.boot.repository;

import org.example.orders.boot.domain.Order;

public interface OrderRepository {
    void save(Order order);
}
