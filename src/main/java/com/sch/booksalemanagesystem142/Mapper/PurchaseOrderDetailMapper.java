package com.sch.booksalemanagesystem142.Mapper;

import com.sch.booksalemanagesystem142.Bean.PurchaseOrderDetail;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PurchaseOrderDetailMapper {
    @Select("SELECT * FROM purchaseorderdetail142")
    List<PurchaseOrderDetail> findAll();

    @Select("SELECT * FROM purchaseorderdetail142 WHERE poid = #{poid}")
    List<PurchaseOrderDetail> findByPoid(Integer poid);

    @Select("SELECT *FROM purchaseorderdetail142 WHERE poDetailId = #{id}")
    PurchaseOrderDetail findById(Integer id);

    @Insert("INSERT INTO purchaseorderdetail142(poid, bookId, warehouseId, quantity, price) VALUES" +
            "(#{poid}, #{bookId}, #{warehouseId}, #{quantity}, #{price})")
    @Options(useGeneratedKeys = true, keyProperty = "poDetailId")
    int insert(PurchaseOrderDetail detail);

    @Update("UPDATE purchaseorderdetail142 SET quantity=#{quantity}, price=#{price} WHERE poDetailId=#{poDetailId}")
    int update(PurchaseOrderDetail detail);

    @Delete("DELETE FROM purchaseorderdetail142 WHERE poDetailId = #{id}")
    int delete(Integer id);
}
