package org.example.orders.boot.service;

import org.example.orders.boot.domain.Order;
import org.example.orders.boot.notification.NotificationSender;
import org.example.orders.boot.repository.OrderRepository;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final NotificationSender notificationSender;

    public OrderService(OrderRepository orderRepository, NotificationSender notificationSender) {
        this.orderRepository = orderRepository;
        this.notificationSender = notificationSender;
    }

    public Order placeOrder(long id, String customerEmail, String product, int quantity) {
        if (customerEmail == null || customerEmail.isBlank()) {
            throw new IllegalArgumentException("customerEmail is required");
        }
        if (product == null || product.isBlank()) {
            throw new IllegalArgumentException("product is required");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }

        Order order = new Order(id, customerEmail, product, quantity, "CREATED");
        orderRepository.save(order);

        String message = "Order " + order.id() + " created for " + order.product()
            + " x" + order.quantity() + " via " + notificationSender.type();
        notificationSender.send(order, message);
        return order;
    }

    public NotificationSender getNotificationSender() {
        return notificationSender;
    }
}
