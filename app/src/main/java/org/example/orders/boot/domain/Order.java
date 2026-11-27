package org.example.orders.boot.domain;

public record Order(
    long id,
    String customerEmail,
    String product,
    int quantity,
    String status
) {}
