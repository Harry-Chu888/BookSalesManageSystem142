package com.sch.booksalemanagesystem142.Mapper;

import com.sch.booksalemanagesystem142.Bean.Warehouse;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface WarehouseMapper {

    @Select("SELECT * FROM warehouse142")
    List<Warehouse> findAll();

    @Select("SELECT * FROM warehouse142 WHERE warehouseId = #{id}")
    Warehouse findById(Integer id);

    @Insert("INSERT INTO warehouse142(warehouseName, location) VALUES(#{warehouseName}, #{location})")
    @Options(useGeneratedKeys = true, keyProperty = "warehouseId")
    int insert(Warehouse warehouse);

    @Update("UPDATE warehouse142 SET warehouseName=#{warehouseName}, location=#{location} WHERE warehouseId=#{warehouseId}")
    int update(Warehouse warehouse);

    @Delete("DELETE FROM warehouse142 WHERE warehouseId = #{id}")
    int delete(Integer id);
}
