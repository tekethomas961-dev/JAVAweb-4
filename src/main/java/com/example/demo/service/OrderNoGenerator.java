package com.example.demo.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class OrderNoGenerator {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
    private static final SecureRandom RANDOM = new SecureRandom();

    private OrderNoGenerator() {
    }

    public static String next() {
        return "OD" + LocalDateTime.now().format(FORMATTER) + RANDOM.nextInt(1000, 9999);
    }
}
