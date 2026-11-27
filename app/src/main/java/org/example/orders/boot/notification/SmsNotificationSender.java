package org.example.orders.boot.notification;

import org.example.orders.boot.domain.Order;

public class SmsNotificationSender implements NotificationSender {

    @Override
    public void send(Order order, String message) {
        System.out.println("[SMS] to=" + order.customerEmail() + " | " + message);
    }

    @Override
    public String type() {
        return "SMS";
    }
}
