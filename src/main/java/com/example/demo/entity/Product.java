package com.example.demo.entity;

import java.util.List;
import lombok.Data;

@Data
public class Product {

    private Integer id;
    private String name;
    private Integer stock;
    private Integer categoryId;
    private Category category;
    private List<OutboundRecord> outboundRecords;
}

