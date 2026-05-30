package com.example.demo.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class OutboundRecord {

    private Integer id;
    private Integer productId;
    private Integer quantity;
    private LocalDateTime outTime;
    private String operator;
    private Product product;
}

