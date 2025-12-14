package com.sch.booksalemanagesystem142.Service.Impl;

import com.sch.booksalemanagesystem142.Bean.PurchaseOrder;
import com.sch.booksalemanagesystem142.Bean.PurchaseOrderDetail;
import com.sch.booksalemanagesystem142.Exception.BusinessException;
import com.sch.booksalemanagesystem142.Exception.NotFoundException;
import com.sch.booksalemanagesystem142.Exception.ValidationException;
import com.sch.booksalemanagesystem142.Mapper.PurchaseOrderDetailMapper;
import com.sch.booksalemanagesystem142.Mapper.PurchaseOrderMapper;
import com.sch.booksalemanagesystem142.Service.PurchaseOrderService;
import com.sch.booksalemanagesystem142.Utils.Preconditions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(rollbackFor = Exception.class)
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    private static final Logger log = LoggerFactory.getLogger(PurchaseOrderServiceImpl.class);

    @Autowired
    private PurchaseOrderMapper purchaseOrderMapper;

    @Autowired
    private PurchaseOrderDetailMapper detailMapper;

    @Override
    public List<PurchaseOrder> findAll() {
        return purchaseOrderMapper.findAll();
    }

    @Override
    public PurchaseOrder findById(Integer poid) {
        Preconditions.checkNotNull(poid, "进货单ID不能为空");

        PurchaseOrder order = purchaseOrderMapper.findById(poid);
        if (order == null) {
            throw new NotFoundException("进货单不存在：poid=" + poid);
        }
        return order;
    }

    @Override
    public void insertOrder(PurchaseOrder order) {
        Preconditions.checkNotNull(order, "进货单对象不能为空");
        Preconditions.checkNotNull(order.getPoDate(), "进货日期不能为空");
        Preconditions.checkNotNull(order.getSupplier(), "供应商不能为空");

        int rows = purchaseOrderMapper.insert(order);
        if (rows != 1) {
            throw new BusinessException("创建进货单失败");
        }

        log.info("[进货单创建] poid={}, supplier={}", order.getPoid(), order.getSupplier());
    }

    @Override
    public void updateOrder(PurchaseOrder order) {
        Preconditions.checkNotNull(order, "进货单对象不能为空");
        Preconditions.checkNotNull(order.getPoid(), "进货单ID不能为空");

        PurchaseOrder original = purchaseOrderMapper.findById(order.getPoid());
        if (original == null) {
            throw new NotFoundException("进货单不存在，无法更新：poid=" + order.getPoid());
        }

        if (order.getSupplier() == null || order.getSupplier().isEmpty()) {
            throw new ValidationException("供应商不能为空");
        }
        if (order.getPoDate() == null) {
            throw new ValidationException("进货日期不能为空");
        }

        int rows = purchaseOrderMapper.update(order);
        if (rows != 1) {
            throw new BusinessException("更新进货单失败");
        }

        log.info("[进货单更新] poid={}, supplier={}", order.getPoid(), order.getSupplier());
    }

    @Override
    public void deleteOrder(Integer poid) {
        Preconditions.checkNotNull(poid, "进货单ID不能为空");

        PurchaseOrder existing = purchaseOrderMapper.findById(poid);
        if (existing == null) {
            throw new NotFoundException("进货单不存在：poid=" + poid);
        }

        // 不允许删除仍有关联明细的主单
        List<PurchaseOrderDetail> details = detailMapper.findByPoid(poid);
        if (details != null && !details.isEmpty()) {
            throw new BusinessException("删除失败：该进货单仍存在明细记录，请先删除明细");
        }

        int rows = purchaseOrderMapper.delete(poid);
        if (rows != 1) {
            throw new BusinessException("删除进货单失败");
        }

        log.info("[进货单删除] poid={}", poid);
    }
}
