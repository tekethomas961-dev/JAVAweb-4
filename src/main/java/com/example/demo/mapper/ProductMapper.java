package com.example.demo.mapper;

import com.example.demo.entity.Product;
import java.util.List;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.One;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProductMapper {

    @Select("SELECT id, name, stock, category_id FROM product ORDER BY id")
    @Results(id = "productResult", value = {
            @Result(id = true, property = "id", column = "id"),
            @Result(property = "name", column = "name"),
            @Result(property = "stock", column = "stock"),
            @Result(property = "categoryId", column = "category_id")
    })
    List<Product> findAll();

    @Select("SELECT id, name, stock, category_id FROM product WHERE id = #{id}")
    @Results(id = "productWithCategoryResult", value = {
            @Result(id = true, property = "id", column = "id"),
            @Result(property = "name", column = "name"),
            @Result(property = "stock", column = "stock"),
            @Result(property = "categoryId", column = "category_id"),
            @Result(property = "category", column = "category_id",
                    one = @One(select = "com.example.demo.mapper.CategoryMapper.findById"))
    })
    Product findProductWithCategoryById(@Param("id") Integer id);

    @Select("SELECT id, name, stock, category_id FROM product WHERE id = #{id}")
    @Results(id = "productDetailResult", value = {
            @Result(id = true, property = "id", column = "id"),
            @Result(property = "name", column = "name"),
            @Result(property = "stock", column = "stock"),
            @Result(property = "categoryId", column = "category_id"),
            @Result(property = "category", column = "category_id",
                    one = @One(select = "com.example.demo.mapper.CategoryMapper.findById")),
            @Result(property = "outboundRecords", column = "id",
                    many = @Many(select = "com.example.demo.mapper.OutboundRecordMapper.findByProductId"))
    })
    Product findProductWithOutboundRecords(@Param("id") Integer id);

    @Select("SELECT id, name, stock, category_id FROM product WHERE id = #{id}")
    @Results(id = "productPlainResult", value = {
            @Result(id = true, property = "id", column = "id"),
            @Result(property = "name", column = "name"),
            @Result(property = "stock", column = "stock"),
            @Result(property = "categoryId", column = "category_id")
    })
    Product findById(@Param("id") Integer id);

    @Insert("""
            INSERT INTO product (name, stock, category_id)
            VALUES (#{name}, #{stock}, #{categoryId})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Product product);

    @Update("""
            UPDATE product
            SET stock = stock - #{quantity}
            WHERE id = #{productId}
              AND stock >= #{quantity}
            """)
    int updateStock(@Param("productId") Integer productId, @Param("quantity") Integer quantity);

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
    @Results(value = {
            @Result(id = true, property = "id", column = "id"),
            @Result(property = "name", column = "name"),
            @Result(property = "stock", column = "stock"),
            @Result(property = "categoryId", column = "category_id"),
            @Result(property = "category", column = "category_id",
                    one = @One(select = "com.example.demo.mapper.CategoryMapper.findById"))
    })
    List<Product> searchProducts(
            @Param("name") String name,
            @Param("minStock") Integer minStock,
            @Param("maxStock") Integer maxStock,
            @Param("categoryId") Integer categoryId);
}

