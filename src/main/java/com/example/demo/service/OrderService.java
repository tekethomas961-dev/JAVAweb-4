package com.example.demo.service;

import com.example.demo.dto.OrderCreateRequest;
import com.example.demo.dto.OrderCreateResponse;
import com.example.demo.dto.OrderEvent;
import com.example.demo.entity.Order;
import com.example.demo.entity.OrderStatus;
import com.example.demo.mapper.OrderMapper;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderMapper orderMapper;
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;
    private final String orderEventsTopic;

    public OrderService(
            OrderMapper orderMapper,
            KafkaTemplate<String, OrderEvent> kafkaTemplate,
            @Value("${app.kafka.topic.order-events}") String orderEventsTopic) {
        this.orderMapper = orderMapper;
        this.kafkaTemplate = kafkaTemplate;
        this.orderEventsTopic = orderEventsTopic;
    }

    public OrderCreateResponse createOrder(OrderCreateRequest request) {
        validate(request);

        String orderNo = OrderNoGenerator.next();
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setProductId(request.getProductId());
        order.setQuantity(request.getQuantity());
        order.setUserId(request.getUserId());
        order.setStatus(OrderStatus.PENDING);
        orderMapper.insert(order);

        OrderEvent event = new OrderEvent(
                orderNo,
                request.getProductId(),
                request.getQuantity(),
                request.getUserId(),
                System.currentTimeMillis());

        try {
            String key = String.valueOf(event.getProductId());
            kafkaTemplate.send(orderEventsTopic, key, event).get(5, TimeUnit.SECONDS);
            orderMapper.updateStatus(orderNo, OrderStatus.PROCESSED);
            log.info("order event sent, orderNo={}, productId={}, sendTime={}", orderNo, event.getProductId(), event.getTimestamp());
            return new OrderCreateResponse(orderNo, OrderStatus.PROCESSED);
        } catch (Exception ex) {
            log.error("failed to send order event, orderNo={}", orderNo, ex);
            throw new IllegalStateException("Failed to send order event: " + orderNo, ex);
        }
    }

    private void validate(OrderCreateRequest request) {
        Assert.notNull(request, "request must not be null");
        Assert.notNull(request.getProductId(), "productId must not be null");
        Assert.notNull(request.getQuantity(), "quantity must not be null");
        Assert.notNull(request.getUserId(), "userId must not be null");
        Assert.isTrue(request.getQuantity() > 0, "quantity must be greater than 0");
    }
}
