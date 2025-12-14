package com.sch.booksalemanagesystem142.Service.Impl;

import com.sch.booksalemanagesystem142.Bean.SalesOrder;
import com.sch.booksalemanagesystem142.Exception.BusinessException;
import com.sch.booksalemanagesystem142.Exception.NotFoundException;
import com.sch.booksalemanagesystem142.Exception.ValidationException;
import com.sch.booksalemanagesystem142.Mapper.SalesOrderDetailMapper;
import com.sch.booksalemanagesystem142.Mapper.SalesOrderMapper;
import com.sch.booksalemanagesystem142.Service.SalesOrderService;
import com.sch.booksalemanagesystem142.Utils.Preconditions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * SalesOrderServiceImpl
 *
 * 说明：
 *  - 主表仅做销售单基本信息 CRUD（客户、日期等）
 *  - 销售出库/库存扣减由 SalesOrderDetailService 或明细层负责
 *  - 删除主表前会检查是否仍存在明细，若存在则拒绝删除以避免脏数据
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class SalesOrderServiceImpl implements SalesOrderService {

    private static final Logger log = LoggerFactory.getLogger(SalesOrderServiceImpl.class);

    @Autowired
    private SalesOrderMapper salesOrderMapper;

    @Autowired
    private SalesOrderDetailMapper salesOrderDetailMapper;

    @Override
    public List<SalesOrder> findAll() {
        return salesOrderMapper.findAll();
    }

    @Override
    public SalesOrder findById(Integer soid) {
        Preconditions.checkNotNull(soid, "销售单ID不能为空");

        SalesOrder order = salesOrderMapper.findById(soid);
        if (order == null) {
            throw new NotFoundException("销售单不存在：soid=" + soid);
        }
        return order;
    }

    @Override
    public void createOrder(SalesOrder order) {
        Preconditions.checkNotNull(order, "销售单对象不能为空");
        Preconditions.checkNotNull(order.getSoDate(), "销售日期不能为空");
        Preconditions.checkNotNull(order.getCustomer(), "客户不能为空");

        int rows = salesOrderMapper.insert(order);
        if (rows != 1) {
            throw new BusinessException("创建销售单失败");
        }

        log.info("[销售单创建] soid={}, customer={}", order.getSoid(), order.getCustomer());
    }

    @Override
    public void updateOrder(SalesOrder order) {
        Preconditions.checkNotNull(order, "销售单对象不能为空");
        Preconditions.checkNotNull(order.getSoid(), "销售单ID不能为空");

        SalesOrder existing = salesOrderMapper.findById(order.getSoid());
        if (existing == null) {
            throw new NotFoundException("销售单不存在，无法更新：soid=" + order.getSoid());
        }

        if (order.getCustomer() == null || order.getCustomer().trim().isEmpty()) {
            throw new ValidationException("客户不能为空");
        }
        if (order.getSoDate() == null) {
            throw new ValidationException("销售日期不能为空");
        }

        int rows = salesOrderMapper.update(order);
        if (rows != 1) {
            throw new BusinessException("更新销售单失败");
        }

        log.info("[销售单更新] soid={}, customer={}", order.getSoid(), order.getCustomer());
    }

    @Override
    public void deleteOrder(Integer soid) {
        Preconditions.checkNotNull(soid, "销售单ID不能为空");

        SalesOrder existing = salesOrderMapper.findById(soid);
        if (existing == null) {
            throw new NotFoundException("销售单不存在：soid=" + soid);
        }

        // 禁止删除仍存在明细的主单，避免数据不一致
        List<?> details = salesOrderDetailMapper.findBySoid(soid);
        if (details != null && !details.isEmpty()) {
            throw new BusinessException("删除失败：该销售单仍存在明细记录，请先删除明细或执行退货流程");
        }

        int rows = salesOrderMapper.delete(soid);
        if (rows != 1) {
            throw new BusinessException("删除销售单失败");
        }

        log.info("[销售单删除] soid={}", soid);
    }
}
