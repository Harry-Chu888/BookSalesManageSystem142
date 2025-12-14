package com.sch.booksalemanagesystem142.Service;

import com.sch.booksalemanagesystem142.Bean.SalesOrder;

import java.util.List;

/**
 * SalesOrderService
 *
 * 销售单主表服务接口（主表仅负责销售单基本信息的 CRUD）
 * 具体出库/库存调整由 SalesOrderDetailService 负责（明细层处理库存扣减）
 */
public interface SalesOrderService {

    /**
     * 查询所有销售单
     */
    List<SalesOrder> findAll();

    /**
     * 根据主键查询销售单
     */
    SalesOrder findById(Integer soid);

    /**
     * 创建销售单（仅创建主表记录）
     * 明细的创建应在 SalesOrderDetailService 中完成，以触发库存变更
     */
    void createOrder(SalesOrder order);

    /**
     * 更新销售单基本信息（如客户、日期）
     */
    void updateOrder(SalesOrder order);

    /**
     * 删除销售单（必须先删除对应的明细，否则拒绝删除）
     */
    void deleteOrder(Integer soid);
}
