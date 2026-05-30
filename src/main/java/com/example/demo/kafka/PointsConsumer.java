package com.example.demo.kafka;

import com.example.demo.dto.OrderEvent;
import com.example.demo.entity.OrderStatus;
import com.example.demo.mapper.OrderMapper;
import com.example.demo.service.PointsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class PointsConsumer {

    private static final Logger log = LoggerFactory.getLogger(PointsConsumer.class);

    private final PointsService pointsService;
    private final OrderMapper orderMapper;

    public PointsConsumer(PointsService pointsService, OrderMapper orderMapper) {
        this.pointsService = pointsService;
        this.orderMapper = orderMapper;
    }

    @KafkaListener(
            topics = "${app.kafka.topic.order-events}",
            groupId = "${app.kafka.consumer.points-group}",
            concurrency = "${app.kafka.listener.concurrency}")
    public void consume(OrderEvent event, Acknowledgment acknowledgment) {
        long consumeTime = System.currentTimeMillis();
        log.info("points consumer received, orderNo={}, consumeTime={}", event.getOrderNo(), consumeTime);

        String status = orderMapper.findStatusByOrderNo(event.getOrderNo());
        if (OrderStatus.STOCK_FAILED.equals(status)) {
            acknowledgment.acknowledge();
            log.info("points skipped because stock failed, orderNo={}", event.getOrderNo());
            return;
        }
        if (!OrderStatus.STOCK_DEDUCTED.equals(status)) {
            throw new IllegalStateException("stock result is not ready, orderNo=" + event.getOrderNo() + ", status=" + status);
        }

        boolean granted = pointsService.grantPoints(event);
        acknowledgment.acknowledge();
        log.info("points consumer finished, orderNo={}, granted={}", event.getOrderNo(), granted);
    }
}
