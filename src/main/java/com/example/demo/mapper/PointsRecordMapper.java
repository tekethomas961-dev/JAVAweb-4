package com.example.demo.mapper;

import com.example.demo.entity.PointsRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface PointsRecordMapper {

    @Insert("""
            INSERT INTO points_record (order_no, user_id, points)
            VALUES (#{orderNo}, #{userId}, #{points})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PointsRecord record);

    @Select("SELECT COUNT(1) FROM points_record WHERE order_no = #{orderNo}")
    int countByOrderNo(@Param("orderNo") String orderNo);

    @Select("SELECT points FROM points_record WHERE order_no = #{orderNo}")
    Integer findPointsByOrderNo(@Param("orderNo") String orderNo);
}
