package com.example.demo.dto;

import java.io.Serializable;

public class OrderEvent implements Serializable {

    private String orderNo;
    private Integer productId;
    private Integer quantity;
    private Integer userId;
    private Long timestamp;

    public OrderEvent() {
    }

    public OrderEvent(String orderNo, Integer productId, Integer quantity, Integer userId, Long timestamp) {
        this.orderNo = orderNo;
        this.productId = productId;
        this.quantity = quantity;
        this.userId = userId;
        this.timestamp = timestamp;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }
}
