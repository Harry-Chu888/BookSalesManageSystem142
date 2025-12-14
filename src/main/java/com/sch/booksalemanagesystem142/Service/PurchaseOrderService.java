package com.sch.booksalemanagesystem142.Service;

import com.sch.booksalemanagesystem142.Bean.PurchaseOrder;

import java.util.List;

public interface PurchaseOrderService {

    /**
     * 获取全部进货单
     */
    List<PurchaseOrder> findAll();

    /**
     * 根据主键查询进货单
     */
    PurchaseOrder findById(Integer poid);

    /**
     * 创建进货单（不含明细）
     */
    void insertOrder(PurchaseOrder order);

    /**
     * 更新进货单信息（例如供应商、日期）
     */
    void updateOrder(PurchaseOrder order);

    /**
     * 删除进货单（通常要求明细先删）
     */
    void deleteOrder(Integer poid);
}
