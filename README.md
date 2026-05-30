# StockManagementDemo

基于 Spring Boot 3.3.5 + MyBatis 注解方式实现的商品库存管理系统，覆盖“联表查询与动态 SQL”作业要求。

## 数据库表结构

数据库：`stock_db`

- `category`：商品分类表，字段为 `id`、`name`、`description`。
- `product`：商品表，字段为 `id`、`name`、`stock`、`category_id`，通过 `category_id` 关联 `category.id`。
- `outbound_record`：出库记录表，字段为 `id`、`product_id`、`quantity`、`out_time`、`operator`，通过 `product_id` 关联 `product.id`。

初始化脚本位于 `src/main/resources/schema.sql`，包含分类、商品和出库记录初始数据。

## 核心接口

- `GET /products/{id}/detail`：查询商品详情、分类信息、出库记录列表。
- `GET /products/search?name=可&minStock=60&maxStock=100&categoryId=1`：动态多条件查询商品。
- `POST /outbound`：出库操作。

```json
{
  "productId": 1,
  "quantity": 5,
  "operator": "张三"
}
```

- `GET /reports/outbound-statistics`：扩展挑战 A，多表动态 SQL 联查统计出库数量、次数和最后出库时间。

## 联表查询实现

商品与分类是一对一关系，使用 `@Results` + `@One`：

```java
@Result(property = "category", column = "category_id",
        one = @One(select = "com.example.demo.mapper.CategoryMapper.findById"))
```

商品与出库记录是一对多关系，使用 `@Results` + `@Many`：

```java
@Result(property = "outboundRecords", column = "id",
        many = @Many(select = "com.example.demo.mapper.OutboundRecordMapper.findByProductId"))
```

完整实现见：

- `src/main/java/com/example/demo/mapper/ProductMapper.java`
- `src/main/java/com/example/demo/mapper/OutboundRecordMapper.java`

## 动态 SQL

`ProductMapper.searchProducts` 使用 `<script>`、`<where>`、`<if>` 实现商品名称、库存范围、分类 ID 的组合查询：

```java
@Select("""
        <script>
        SELECT id, name, stock, category_id
        FROM product
        <where>
            <if test="name != null and name != ''">
                AND name LIKE CONCAT('%', #{name}, '%')
            </if>
            <if test="minStock != null">
                AND stock &gt;= #{minStock}
            </if>
            <if test="maxStock != null">
                AND stock &lt;= #{maxStock}
            </if>
            <if test="categoryId != null">
                AND category_id = #{categoryId}
            </if>
        </where>
        ORDER BY id
        </script>
        """)
```

测试覆盖的条件组合：

- `name = "可"`：按商品名称模糊查询。
- `minStock = 60, maxStock = 100, categoryId = 1`：库存范围 + 分类。
- `maxStock = 60, categoryId = 2`：库存上限 + 分类。

`OutboundRecordMapper.findRecordsByTimeRange` 也使用动态 SQL 支持时间区间和商品 ID 组合查询。

## 事务回滚验证

`OutboundService.outboundProduct` 使用 `@Transactional`：

1. 查询商品并检查库存。
2. 调用 `productMapper.updateStock` 扣减库存。
3. 调用 `outboundRecordMapper.insert` 写入出库记录。

测试 `outboundProductRollsBackStockWhenRecordInsertFails` 使用超长 `operator` 触发出库记录插入失败，验证库存仍保持 100，出库记录数量仍为 2。

## 多环境配置与 Druid

主配置 `application.yaml` 激活 `dev`：

```yaml
spring:
  profiles:
    active: dev
```

开发和生产环境分别位于：

- `src/main/resources/application-dev.yaml`
- `src/main/resources/application-prod.yaml`

项目使用 Druid 替换默认 HikariCP，配置类为 `DruidConfig`：

```java
@Bean(initMethod = "init", destroyMethod = "close")
@ConfigurationProperties(prefix = "spring.datasource.druid")
public DataSource dataSource() {
    return new DruidDataSource();
}
```

MyBatis SQL 日志已在 `application.yaml` 中开启：

```yaml
logging:
  level:
    com.example.demo.mapper: DEBUG
    org.mybatis: DEBUG
```

## 扩展挑战 A

已实现 `GET /reports/outbound-statistics`，支持按分类名称、商品名称、出库时间范围、操作人模糊查询，使用 `product`、`category`、`outbound_record` 三表 JOIN 和动态 SQL 聚合返回：

```json
{
  "productName": "可乐",
  "totalOutQuantity": 15,
  "outCount": 2,
  "lastOutTime": "2025-04-02T11:30:00"
}
```

实现位置：`src/main/java/com/example/demo/mapper/OutboundReportMapper.java`。

## 测试

运行：

```bash
mvn test
```

测试类：`src/test/java/com/example/demo/StockManagementIntegrationTest.java`

覆盖内容：

- Druid 数据源生效。
- `searchProducts` 至少 3 种动态查询组合。
- `findProductWithCategoryById` 成功加载分类对象。
- `findProductWithOutboundRecords` 成功加载出库记录列表。
- `findRecordsByTimeRange` 动态时间段查询。
- 出库业务异常时事务回滚。
- 扩展挑战 A 的多表动态统计查询。
