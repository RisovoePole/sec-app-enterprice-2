package org.example.orders.boot.notification;

import org.example.orders.boot.domain.Order;

public class EmailNotificationSender implements NotificationSender {

    @Override
    public void send(Order order, String message) {
        System.out.println("[EMAIL] to=" + order.customerEmail() + " | " + message);
    }

    @Override
    public String type() {
        return "EMAIL";
    }
}
