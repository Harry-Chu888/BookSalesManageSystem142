package com.sch.booksalemanagesystem142.Service;

import com.sch.booksalemanagesystem142.Bean.SalesOrderDetail;

import java.util.List;

/**
 * SalesOrderDetailService - 销售单明细服务接口
 *
 * 负责销售明细的 CRUD 并在同一事务内完成库存扣减/回滚（避免超卖）。
 */
public interface SalesOrderDetailService {

    List<SalesOrderDetail> findAll();

    /**
     * 查询指定销售单号下所有明细（若无返回空列表）
     */
    List<SalesOrderDetail> findBySoid(Integer soid);

    /**
     * 根据明细主键查询单条记录
     */
    SalesOrderDetail findById(Integer soDetailId);

    /**
     * 新增销售明细：在同一事务中校验并减少库存（若库存不足抛出异常）
     */
    void createDetail(SalesOrderDetail detail);

    /**
     * 更新销售明细：处理数量/仓库/图书变动时的库存差值调整
     */
    void updateDetail(SalesOrderDetail detail);

    /**
     * 删除销售明细：回滚已扣减的库存（即将已售数量返还到库存）
     */
    void deleteDetail(Integer soDetailId);
}
