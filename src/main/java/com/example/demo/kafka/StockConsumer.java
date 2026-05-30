package com.example.demo.kafka;

import com.example.demo.dto.OrderEvent;
import com.example.demo.service.StockProcessResult;
import com.example.demo.service.StockService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class StockConsumer {

    private static final Logger log = LoggerFactory.getLogger(StockConsumer.class);

    private final StockService stockService;

    public StockConsumer(StockService stockService) {
        this.stockService = stockService;
    }

    @KafkaListener(
            topics = "${app.kafka.topic.order-events}",
            groupId = "${app.kafka.consumer.stock-group}",
            concurrency = "${app.kafka.listener.concurrency}")
    public void consume(OrderEvent event, Acknowledgment acknowledgment) {
        long consumeTime = System.currentTimeMillis();
        log.info("stock consumer received, orderNo={}, consumeTime={}", event.getOrderNo(), consumeTime);

        StockProcessResult result = stockService.deduct(event);
        acknowledgment.acknowledge();
        log.info("stock consumer finished, orderNo={}, result={}", event.getOrderNo(), result);
    }
}
