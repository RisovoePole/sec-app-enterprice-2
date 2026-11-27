package org.example.orders.boot.repository;

import org.example.orders.boot.domain.Order;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("prod")
public class DatabaseOrderRepository implements OrderRepository {

    @Override
    public void save(Order order) {
        System.out.println("[PROD][DB] INSERT INTO orders -> " + order);
    }
}
