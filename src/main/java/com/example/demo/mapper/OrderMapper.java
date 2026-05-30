package com.example.demo.mapper;

import com.example.demo.entity.Order;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface OrderMapper {

    @Insert("""
            INSERT INTO orders (order_no, product_id, quantity, user_id, status)
            VALUES (#{orderNo}, #{productId}, #{quantity}, #{userId}, #{status})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Order order);

    @Update("UPDATE orders SET status = #{status} WHERE order_no = #{orderNo}")
    int updateStatus(@Param("orderNo") String orderNo, @Param("status") String status);

    @Select("""
            SELECT id, order_no, product_id, quantity, user_id, status, create_time
            FROM orders
            WHERE order_no = #{orderNo}
            """)
    Order findByOrderNo(@Param("orderNo") String orderNo);

    @Select("SELECT status FROM orders WHERE order_no = #{orderNo}")
    String findStatusByOrderNo(@Param("orderNo") String orderNo);
}
