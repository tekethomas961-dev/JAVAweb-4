package com.example.demo.dto;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class OutboundStatistics {

    private String productName;
    private Long totalOutQuantity;
    private Long outCount;
    private LocalDateTime lastOutTime;
}
