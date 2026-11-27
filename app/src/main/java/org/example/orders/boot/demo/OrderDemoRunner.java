package org.example.orders.boot.demo;

import org.example.orders.boot.domain.Order;
import org.example.orders.boot.service.OrderService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class OrderDemoRunner implements CommandLineRunner {

    private final OrderService orderService;
    private final DemoProperties demoProperties;

    public OrderDemoRunner(OrderService orderService, DemoProperties demoProperties) {
        this.orderService = orderService;
        this.demoProperties = demoProperties;
    }

    @Override
    public void run(String... args) {
        System.out.println("[RUNNER] app.demo.enabled=" + demoProperties.isEnabled());
        System.out.println("[RUNNER] notificationSender=" + orderService.getNotificationSender().type());

        if (!demoProperties.isEnabled()) {
            System.out.println("[RUNNER] Demo disabled - no business action executed.");
            return;
        }

        Order order = orderService.placeOrder(
            1L,
            demoProperties.getEmail(),
            demoProperties.getProduct(),
            demoProperties.getQuantity()
        );
        System.out.println("[RUNNER] Demo order created: " + order);
    }
}
