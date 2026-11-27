package org.example.orders.boot.notification;

import org.example.orders.boot.domain.Order;

public interface NotificationSender {
    void send(Order order, String message);
    String type();
}
