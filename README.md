# OrderAsyncKafkaDemo

## 作业要求摘要

本作业要求实现一个基于 Spring Boot + Kafka 的电商订单异步处理系统。用户调用下单接口后，订单服务先保存订单，再发送 `OrderEvent` 到 Kafka 主题 `order-events`；库存消费者和积分消费者分别用独立消费者组消费同一条消息，完成库存扣减和积分赠送。

必须包含的内容：

1. Maven 项目，JDK 17，YAML 配置。
2. 依赖：Spring Web、Spring Kafka、MyBatis、MySQL Driver、Lombok 可选。
3. MySQL 初始化脚本 `schema.sql`，包含 `orders`、`product_stock`、`points_record`，并补充库存幂等表 `processed_stock_order`。
4. `POST /orders` 接口，保存订单、发送 Kafka 消息、发送成功后更新订单状态。
5. `StockConsumer` 监听 `order-events`，扣减库存，库存不足时记录日志并停止处理，重复订单不能重复扣库存。
6. `PointsConsumer` 使用独立消费者组 `points-group`，手动提交 offset，积分记录按 `order_no` 唯一约束保证幂等。
7. Kafka 使用 JSON 序列化/反序列化，消费者关闭自动提交，并配置可信包。
8. 创建 `application-dev.yaml`、`application-prod.yaml`，主配置激活 `dev`。
9. 消费者并发为 2，关键流程打印日志。
10. 至少完成一个扩展挑战。本项目实现“顺序消费与分区策略”：生产者使用 `ProductIdPartitioner`，同一 `productId` 进入同一分区。
11. 单元测试使用 `@SpringBootTest` 和 `@EmbeddedKafka` 验证正常下单、库存不足、幂等消费。

## 技术栈

- JDK 17
- Spring Boot 3.3.5
- Spring Web
- Spring Kafka
- MyBatis Spring Boot Starter
- MySQL 8
- H2 + Embedded Kafka，用于集成测试

## Kafka 主题

- 主题名称：`order-events`
- 建议分区数：2
- 创建命令：

```bash
kafka-topics.bat --create --topic order-events --bootstrap-server localhost:9092 --partitions 2 --replication-factor 1
```

生产端使用订单商品 ID 作为消息 key，并配置 `ProductIdPartitioner`。因此相同 `productId` 的订单会进入同一分区，Kafka 可以保证同一分区内的消费顺序。

## 消费者组

- `stock-group`：库存扣减消费者组，负责从 `product_stock` 扣减库存，并使用 `processed_stock_order.order_no` 唯一约束保证库存幂等。
- `points-group`：积分赠送消费者组，负责向 `points_record` 插入积分明细，使用 `points_record.order_no` 唯一约束保证积分幂等，并在业务成功后手动提交 offset。

## 核心代码说明

- `OrderController`：提供 `POST /orders` 接口。
- `OrderService`：生成订单号，保存 `orders`，发送 `OrderEvent`，发送成功后把订单状态改为 `PROCESSED`。
- `StockConsumer`：消费订单事件并调用 `StockService` 扣减库存。扣减成功后订单状态为 `STOCK_DEDUCTED`；库存不足时订单状态为 `STOCK_FAILED`。
- `PointsConsumer`：只有当订单状态为 `STOCK_DEDUCTED` 时才赠送积分；如果状态还是 `PROCESSED`，会抛出异常交给 Kafka 错误处理器重试。
- `KafkaConsumerConfig`：设置手动确认和错误重试，失败后最多处理 3 次，每次间隔 2 秒，仍失败则记录日志并丢弃。
- `ProductIdPartitioner`：扩展挑战实现，同一商品 ID 的消息进入同一分区。

## 本地运行步骤

1. 启动 MySQL，执行 `src/main/resources/schema.sql`。
2. 修改 `src/main/resources/application.yaml` 中的数据库账号密码。
3. 启动 ZooKeeper 和 Kafka。
4. 创建 Kafka 主题 `order-events`。
5. 启动项目：

```bash
mvn spring-boot:run
```

6. 调用接口：

```bash
curl -X POST http://localhost:8080/orders ^
  -H "Content-Type: application/json" ^
  -d "{\"productId\":1,\"quantity\":2,\"userId\":100}"
```

7. 查看日志，确认生产者发送、库存消费者扣减、积分消费者赠送积分。
8. 查询数据库：

```sql
SELECT * FROM orders;
SELECT * FROM product_stock;
SELECT * FROM points_record;
SELECT * FROM processed_stock_order;
```

## 单元测试

测试类：`src/test/java/com/example/demo/OrderFlowIntegrationTest.java`

测试覆盖：

- 正常下单 -> 库存扣减 -> 积分增加
- 库存不足 -> 库存不扣减 -> 积分不增加
- 幂等性 -> 重复发送同一订单消息只生效一次

运行命令：

```bash
mvn test
```

测试使用嵌入式 Kafka 和 H2 内存数据库，不需要本机启动 MySQL 或 Kafka。

## 扩展挑战实现说明

本项目实现“顺序消费与分区策略”：

- 生产者发送消息时使用 `productId` 作为 key。
- Kafka 生产者配置 `partitioner.class=com.example.demo.kafka.ProductIdPartitioner`。
- 分区器根据 `productId` 计算分区，保证同一商品的订单进入同一分区。
- Kafka 天然保证同一分区内消息顺序，因此同一商品的库存扣减会按发送顺序执行。
