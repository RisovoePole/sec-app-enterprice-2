package org.example.orders.boot;

import static org.assertj.core.api.Assertions.assertThat;

import org.example.orders.boot.notification.ConsoleNotificationSender;
import org.example.orders.boot.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "app.demo.enabled=false")
class OrderApplicationTests {

    @Autowired
    private OrderService orderService;

    @Test
    void contextLoadsAndUsesConsoleNotificationByDefault() {
        assertThat(orderService).isNotNull();
        assertThat(orderService.getNotificationSender()).isInstanceOf(ConsoleNotificationSender.class);
    }
}
