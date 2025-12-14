package com.sch.booksalemanagesystem142.Mapper;

import com.sch.booksalemanagesystem142.Bean.SalesOrder;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SalesOrderMapper {

    @Select("SELECT * FROM salesorder142")
    List<SalesOrder> findAll();

    @Select("SELECT * FROM salesorder142 WHERE soid = #{id}")
    SalesOrder findById(Integer id);

    @Insert("INSERT INTO salesorder142(soDate, customer) VALUES(#{soDate}, #{customer})")
    @Options(useGeneratedKeys = true, keyProperty = "soid")
    int insert(SalesOrder order);

    @Update("UPDATE salesorder142 SET soDate=#{soDate}, customer=#{customer} WHERE soid=#{soid}")
    int update(SalesOrder order);

    @Delete("DELETE FROM salesorder142 WHERE soid = #{id}")
    int delete(Integer id);
}
