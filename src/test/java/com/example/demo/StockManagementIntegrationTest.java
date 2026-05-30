package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.alibaba.druid.pool.DruidDataSource;
import com.example.demo.dto.OutboundRequest;
import com.example.demo.dto.OutboundStatistics;
import com.example.demo.entity.OutboundRecord;
import com.example.demo.entity.Product;
import com.example.demo.mapper.OutboundRecordMapper;
import com.example.demo.mapper.OutboundReportMapper;
import com.example.demo.mapper.ProductMapper;
import com.example.demo.service.OutboundService;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@SpringBootTest
class StockManagementIntegrationTest {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private OutboundRecordMapper outboundRecordMapper;

    @Autowired
    private OutboundReportMapper outboundReportMapper;

    @Autowired
    private OutboundService outboundService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void resetData() {
        jdbcTemplate.update("DELETE FROM outbound_record");
        jdbcTemplate.update("DELETE FROM product");
        jdbcTemplate.update("DELETE FROM category");
        jdbcTemplate.update("INSERT INTO category (id, name, description) VALUES (1, '饮料', '各种饮品')");
        jdbcTemplate.update("INSERT INTO category (id, name, description) VALUES (2, '零食', '休闲食品')");
        jdbcTemplate.update("INSERT INTO product (id, name, stock, category_id) VALUES (1, '可乐', 100, 1)");
        jdbcTemplate.update("INSERT INTO product (id, name, stock, category_id) VALUES (2, '薯片', 50, 2)");
        jdbcTemplate.update("INSERT INTO product (id, name, stock, category_id) VALUES (3, '雪碧', 80, 1)");
        jdbcTemplate.update("""
                INSERT INTO outbound_record (id, product_id, quantity, out_time, operator)
                VALUES (1, 1, 10, '2025-04-01 10:00:00', '张三')
                """);
        jdbcTemplate.update("""
                INSERT INTO outbound_record (id, product_id, quantity, out_time, operator)
                VALUES (2, 1, 5, '2025-04-02 11:30:00', '李四')
                """);
        jdbcTemplate.update("""
                INSERT INTO outbound_record (id, product_id, quantity, out_time, operator)
                VALUES (3, 2, 8, '2025-04-03 09:15:00', '张三')
                """);
    }

    @Test
    void druidDataSourceIsConfigured() {
        assertThat(dataSource).isInstanceOf(DruidDataSource.class);
    }

    @Test
    void searchProductsSupportsDynamicConditionCombinations() {
        List<Product> byName = productMapper.searchProducts("可", null, null, null);
        assertThat(byName).extracting(Product::getName).containsExactly("可乐");

        List<Product> byStockRangeAndCategory = productMapper.searchProducts(null, 60, 100, 1);
        assertThat(byStockRangeAndCategory).extracting(Product::getName).containsExactly("可乐", "雪碧");
        assertThat(byStockRangeAndCategory).allSatisfy(product ->
                assertThat(product.getCategory().getName()).isEqualTo("饮料"));

        List<Product> byMaxStockAndCategory = productMapper.searchProducts(null, null, 60, 2);
        assertThat(byMaxStockAndCategory).extracting(Product::getName).containsExactly("薯片");
    }

    @Test
    void findProductWithCategoryByIdLoadsCategory() {
        Product product = productMapper.findProductWithCategoryById(1);

        assertThat(product.getName()).isEqualTo("可乐");
        assertThat(product.getCategory()).isNotNull();
        assertThat(product.getCategory().getName()).isEqualTo("饮料");
    }

    @Test
    void findProductWithOutboundRecordsLoadsRecordList() {
        Product product = productMapper.findProductWithOutboundRecords(1);

        assertThat(product.getCategory().getName()).isEqualTo("饮料");
        assertThat(product.getOutboundRecords())
                .extracting(OutboundRecord::getQuantity)
                .containsExactly(10, 5);
    }

    @Test
    void findRecordsByTimeRangeSupportsDynamicConditions() {
        List<OutboundRecord> records = outboundRecordMapper.findRecordsByTimeRange(
                "2025-04-02 00:00:00",
                "2025-04-03 23:59:59",
                null);

        assertThat(records).hasSize(2);
        assertThat(records).extracting(OutboundRecord::getOperator).containsExactly("李四", "张三");
        assertThat(records.get(0).getProduct().getCategory().getName()).isEqualTo("饮料");
    }

    @Test
    void outboundProductRollsBackStockWhenRecordInsertFails() {
        OutboundRequest request = new OutboundRequest();
        request.setProductId(1);
        request.setQuantity(5);
        request.setOperator("operator-name-that-is-longer-than-fifty-characters-and-breaks-insert");

        assertThatThrownBy(() -> outboundService.outboundProduct(request))
                .isInstanceOf(RuntimeException.class);

        Product product = productMapper.findById(1);
        assertThat(product.getStock()).isEqualTo(100);
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM outbound_record WHERE product_id = 1",
                Integer.class);
        assertThat(count).isEqualTo(2);
    }

    @Test
    void outboundStatisticsUsesDynamicJoinQuery() {
        List<OutboundStatistics> statistics = outboundReportMapper.searchStatistics(
                "饮料",
                "可",
                "2025-04-01 00:00:00",
                "2025-04-30 23:59:59",
                null);

        assertThat(statistics).hasSize(1);
        assertThat(statistics.get(0).getProductName()).isEqualTo("可乐");
        assertThat(statistics.get(0).getTotalOutQuantity()).isEqualTo(15L);
        assertThat(statistics.get(0).getOutCount()).isEqualTo(2L);
    }
}
