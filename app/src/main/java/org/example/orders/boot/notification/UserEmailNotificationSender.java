package org.example.orders.boot.notification;

import org.example.orders.boot.domain.Order;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("user-sender")
public class UserEmailNotificationSender implements NotificationSender {

    @Override
    public void send(Order order, String message) {
        System.out.println("[USER-EMAIL] to=" + order.customerEmail() + " | " + message);
    }

    @Override
    public String type() {
        return "USER-EMAIL";
    }
}
