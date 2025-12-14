package com.sch.booksalemanagesystem142.Mapper;

import com.sch.booksalemanagesystem142.Bean.PurchaseOrder;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PurchaseOrderMapper {

    @Select("SELECT * FROM purchaseorder142")
    List<PurchaseOrder> findAll();

    @Select("SELECT * FROM purchaseorder142 WHERE poid = #{id}")
    PurchaseOrder findById(Integer id);

    @Insert("INSERT INTO purchaseorder142(poDate, supplier) VALUES(#{poDate}, #{supplier})")
    @Options(useGeneratedKeys = true, keyProperty = "poid")
    int insert(PurchaseOrder purchaseOrder);

    @Update("UPDATE purchaseorder142 SET poDate=#{poDate}, supplier=#{supplier} WHERE poid=#{poid}")
    int update(PurchaseOrder purchaseOrder);

    @Delete("DELETE FROM purchaseorder142 WHERE poid = #{id}")
    int delete(Integer id);
}
