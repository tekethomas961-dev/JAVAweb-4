package com.example.demo.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface StockMapper {

    @Update("""
            UPDATE product_stock
            SET stock = stock - #{quantity}, version = version + 1
            WHERE product_id = #{productId}
              AND stock >= #{quantity}
            """)
    int deductIfEnough(@Param("productId") Integer productId, @Param("quantity") Integer quantity);

    @Select("SELECT stock FROM product_stock WHERE product_id = #{productId}")
    Integer findStockByProductId(@Param("productId") Integer productId);
}
