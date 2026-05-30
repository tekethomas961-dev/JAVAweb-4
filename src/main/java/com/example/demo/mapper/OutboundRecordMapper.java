package com.example.demo.mapper;

import com.example.demo.entity.OutboundRecord;
import java.util.List;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.One;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface OutboundRecordMapper {

    @Insert("""
            INSERT INTO outbound_record (product_id, quantity, out_time, operator)
            VALUES (#{productId}, #{quantity}, #{outTime}, #{operator})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OutboundRecord outboundRecord);

    @Select("""
            SELECT id, product_id, quantity, out_time, operator
            FROM outbound_record
            WHERE product_id = #{productId}
            ORDER BY out_time, id
            """)
    @Results(id = "outboundRecordResult", value = {
            @Result(id = true, property = "id", column = "id"),
            @Result(property = "productId", column = "product_id"),
            @Result(property = "quantity", column = "quantity"),
            @Result(property = "outTime", column = "out_time"),
            @Result(property = "operator", column = "operator")
    })
    List<OutboundRecord> findByProductId(@Param("productId") Integer productId);

    @Select("""
            <script>
            SELECT id, product_id, quantity, out_time, operator
            FROM outbound_record
            <where>
                <if test="startTime != null and startTime != ''">
                    AND out_time &gt;= #{startTime}
                </if>
                <if test="endTime != null and endTime != ''">
                    AND out_time &lt;= #{endTime}
                </if>
                <if test="productId != null">
                    AND product_id = #{productId}
                </if>
            </where>
            ORDER BY out_time, id
            </script>
            """)
    @Results(value = {
            @Result(id = true, property = "id", column = "id"),
            @Result(property = "productId", column = "product_id"),
            @Result(property = "quantity", column = "quantity"),
            @Result(property = "outTime", column = "out_time"),
            @Result(property = "operator", column = "operator"),
            @Result(property = "product", column = "product_id",
                    one = @One(select = "com.example.demo.mapper.ProductMapper.findProductWithCategoryById"))
    })
    List<OutboundRecord> findRecordsByTimeRange(
            @Param("startTime") String startTime,
            @Param("endTime") String endTime,
            @Param("productId") Integer productId);
}

