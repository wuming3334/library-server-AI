package com.cloudlibrary.mapper;

import com.cloudlibrary.entity.Category;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CategoryMapper {
    @Select("SELECT * FROM category WHERE deleted = 0")
    List<Category> selectAll();

    @Select("SELECT * FROM category WHERE category_id = #{id} AND deleted = 0")
    Category selectById(@Param("id") Long id);

    @Insert("INSERT INTO category(name) VALUES(#{name})")
    @Options(useGeneratedKeys = true, keyProperty = "categoryId")
    int insert(Category category);

    @Update("UPDATE category SET name=#{name} WHERE category_id=#{categoryId}")
    int updateById(Category category);

    @Delete("UPDATE category SET deleted = 1 WHERE category_id = #{id}")
    int deleteById(@Param("id") Long id);
}

