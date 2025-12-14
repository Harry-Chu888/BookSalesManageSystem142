package com.sch.booksalemanagesystem142.Mapper;

import com.sch.booksalemanagesystem142.Bean.SalesOrderDetail;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SalesOrderDetailMapper {
    @Select("SELECT * FROM salesorderdetail142")
    List<SalesOrderDetail> findAll();

    @Select("SELECT * FROM salesorderdetail142 WHERE soid = #{soid}")
    List<SalesOrderDetail> findBySoid(Integer soid);

    @Select("SELECT * FROM salesorderdetail142 WHERE soDetailId = #{id}")
    SalesOrderDetail findById(Integer id);

    @Insert("INSERT INTO salesorderdetail142(soid, bookId, warehouseId, quantity, price) VALUES" +
            "(#{soid}, #{bookId}, #{warehouseId}, #{quantity}, #{price})")
    @Options(useGeneratedKeys = true, keyProperty = "soDetailId")
    int insert(SalesOrderDetail detail);

    @Update("UPDATE salesorderdetail142 SET quantity=#{quantity}, price=#{price} WHERE soDetailId=#{soDetailId}")
    int update(SalesOrderDetail detail);

    @Delete("DELETE FROM salesorderdetail142 WHERE soDetailId = #{id}")
    int delete(Integer id);
}
