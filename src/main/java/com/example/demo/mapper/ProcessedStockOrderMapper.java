package com.example.demo.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ProcessedStockOrderMapper {

    @Insert("INSERT INTO processed_stock_order (order_no) VALUES (#{orderNo})")
    int insert(@Param("orderNo") String orderNo);

    @Select("SELECT COUNT(1) FROM processed_stock_order WHERE order_no = #{orderNo}")
    int countByOrderNo(@Param("orderNo") String orderNo);
}
