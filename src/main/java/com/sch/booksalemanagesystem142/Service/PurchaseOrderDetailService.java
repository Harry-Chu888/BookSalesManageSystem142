package com.sch.booksalemanagesystem142.Service;

import com.sch.booksalemanagesystem142.Bean.PurchaseOrderDetail;

import java.util.List;

/**
 * 进货单明细服务接口（负责进货明细的 CRUD 以及随之触发的库存变更）
 */
public interface PurchaseOrderDetailService {
    List<PurchaseOrderDetail> findAll();

    /**
     * 查询指定进货单号下的所有明细（若无返回空列表）
     */
    List<PurchaseOrderDetail> findByPoid(Integer poid);

    /**
     * 根据明细主键查询单条记录
     */
    PurchaseOrderDetail findById(Integer poDetailId);

    /**
     * 新增一条进货明细，业务要求：
     *  1) 在该事务内同时增加对应仓库的库存（若不存在则插入库存记录）
     *  2) 若任何一步失败，回滚事务
     */
    void createDetail(PurchaseOrderDetail detail);

    /**
     * 更新进货明细（数量或仓库/图书可能变更）
     * 逻辑：
     *  1) 计算数量差值并更新对应仓库库存（如果仓库或图书变更，需要对旧仓库回滚并对新仓库增加）
     *  2) 若导致库存负值则抛出异常并回滚
     */
    void updateDetail(PurchaseOrderDetail detail);

    /**
     * 删除进货明细，同时回滚库存（把当初入库的数量从仓库中扣除）
     */
    void deleteDetail(Integer poDetailId);
}
