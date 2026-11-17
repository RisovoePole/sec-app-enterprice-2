package org.example.orders.boot;

public class OrderApplication {

    public String getGreeting() {
        return "Hello World!";
    }

    public static void main(String[] args) {
        System.out.println(new OrderApplication().getGreeting());
    }
}
