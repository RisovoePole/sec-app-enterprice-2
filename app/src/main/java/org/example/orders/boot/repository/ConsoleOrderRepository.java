package org.example.orders.boot.repository;

import org.example.orders.boot.domain.Order;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("dev")
public class ConsoleOrderRepository implements OrderRepository {

    @Override
    public void save(Order order) {
        System.out.println("[DEV][REPO] Saved order: " + order);
    }
}
