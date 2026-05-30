package com.example.demo.entity;

public final class OrderStatus {

    public static final String PENDING = "PENDING";
    public static final String PROCESSED = "PROCESSED";
    public static final String STOCK_DEDUCTED = "STOCK_DEDUCTED";
    public static final String STOCK_FAILED = "STOCK_FAILED";

    private OrderStatus() {
    }
}
