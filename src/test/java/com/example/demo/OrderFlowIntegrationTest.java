package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.example.demo.dto.OrderCreateRequest;
import com.example.demo.dto.OrderCreateResponse;
import com.example.demo.dto.OrderEvent;
import com.example.demo.entity.OrderStatus;
import com.example.demo.mapper.OrderMapper;
import com.example.demo.mapper.PointsRecordMapper;
import com.example.demo.mapper.StockMapper;
import com.example.demo.service.OrderService;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

@DirtiesContext
@ActiveProfiles("test")
@SpringBootTest
@EmbeddedKafka(
        partitions = 2,
        topics = "order-events",
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class OrderFlowIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private KafkaTemplate<String, OrderEvent> kafkaTemplate;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private StockMapper stockMapper;

    @Autowired
    private PointsRecordMapper pointsRecordMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void resetData() {
        jdbcTemplate.update("DELETE FROM points_record");
        jdbcTemplate.update("DELETE FROM processed_stock_order");
        jdbcTemplate.update("DELETE FROM orders");
        jdbcTemplate.update("DELETE FROM product_stock");
        jdbcTemplate.update("INSERT INTO product_stock (product_id, stock, version) VALUES (1, 100, 0)");
    }

    @Test
    void normalOrderDeductsStockAndGrantsPoints() {
        OrderCreateResponse response = orderService.createOrder(orderRequest(1, 2, 100));

        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
            assertThat(stockMapper.findStockByProductId(1)).isEqualTo(98);
            assertThat(pointsRecordMapper.findPointsByOrderNo(response.getOrderNo())).isEqualTo(20);
            assertThat(orderMapper.findStatusByOrderNo(response.getOrderNo())).isEqualTo(OrderStatus.STOCK_DEDUCTED);
        });
    }

    @Test
    void insufficientStockDoesNotDeductStockOrGrantPoints() {
        OrderCreateResponse response = orderService.createOrder(orderRequest(1, 200, 100));

        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
            assertThat(stockMapper.findStockByProductId(1)).isEqualTo(100);
            assertThat(pointsRecordMapper.countByOrderNo(response.getOrderNo())).isZero();
            assertThat(orderMapper.findStatusByOrderNo(response.getOrderNo())).isEqualTo(OrderStatus.STOCK_FAILED);
        });
    }

    @Test
    void duplicateOrderEventOnlyTakesEffectOnce() throws Exception {
        OrderCreateResponse response = orderService.createOrder(orderRequest(1, 2, 100));

        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
            assertThat(stockMapper.findStockByProductId(1)).isEqualTo(98);
            assertThat(pointsRecordMapper.countByOrderNo(response.getOrderNo())).isEqualTo(1);
        });

        OrderEvent duplicate = new OrderEvent(response.getOrderNo(), 1, 2, 100, System.currentTimeMillis());
        kafkaTemplate.send("order-events", "1", duplicate).get(5, TimeUnit.SECONDS);
        kafkaTemplate.send("order-events", "1", duplicate).get(5, TimeUnit.SECONDS);

        await().during(Duration.ofSeconds(2)).atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
            assertThat(stockMapper.findStockByProductId(1)).isEqualTo(98);
            assertThat(pointsRecordMapper.countByOrderNo(response.getOrderNo())).isEqualTo(1);
        });
    }

    private OrderCreateRequest orderRequest(int productId, int quantity, int userId) {
        OrderCreateRequest request = new OrderCreateRequest();
        request.setProductId(productId);
        request.setQuantity(quantity);
        request.setUserId(userId);
        return request;
    }
}
