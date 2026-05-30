package com.example.demo.mapper;

import com.example.demo.entity.Category;
import java.util.List;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CategoryMapper {

    @Select("SELECT id, name, description FROM category ORDER BY id")
    List<Category> findAll();

    @Select("SELECT id, name, description FROM category WHERE id = #{id}")
    Category findById(@Param("id") Integer id);

    @Insert("INSERT INTO category (name, description) VALUES (#{name}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Category category);
}

