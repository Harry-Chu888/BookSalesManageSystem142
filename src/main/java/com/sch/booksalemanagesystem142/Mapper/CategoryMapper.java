package com.sch.booksalemanagesystem142.Mapper;

import com.sch.booksalemanagesystem142.Bean.Category;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CategoryMapper {

    @Select("SELECT * FROM category142")
    List<Category> findAll();

    @Select("SELECT * FROM category142 WHERE categoryId = #{id}")
    Category findById(Integer id);

    @Insert("INSERT INTO category142(categoryName, remark) VALUES(#{categoryName}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "categoryId")
    int insert(Category category);

    @Update("UPDATE category142 SET categoryName=#{categoryName}, remark=#{remark} WHERE categoryId=#{categoryId}")
    int update(Category category);

    @Delete("DELETE FROM category142 WHERE categoryId = #{id}")
    int delete(Integer id);
}
