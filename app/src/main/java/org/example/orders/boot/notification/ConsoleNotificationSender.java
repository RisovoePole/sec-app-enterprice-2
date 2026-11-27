package org.example.orders.boot.notification;

import org.example.orders.boot.domain.Order;

public class ConsoleNotificationSender implements NotificationSender {

    @Override
    public void send(Order order, String message) {
        System.out.println("[CONSOLE] order=" + order.id() + " | " + message);
    }

    @Override
    public String type() {
        return "CONSOLE";
    }
}
