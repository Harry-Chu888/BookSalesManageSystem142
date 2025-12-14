package com.sch.booksalemanagesystem142.Service.Impl;

import com.sch.booksalemanagesystem142.Bean.BookStock;
import com.sch.booksalemanagesystem142.Bean.BookStockKey;
import com.sch.booksalemanagesystem142.Bean.PurchaseOrder;
import com.sch.booksalemanagesystem142.Bean.PurchaseOrderDetail;
import com.sch.booksalemanagesystem142.Exception.BusinessException;
import com.sch.booksalemanagesystem142.Exception.NotFoundException;
import com.sch.booksalemanagesystem142.Exception.ValidationException;
import com.sch.booksalemanagesystem142.Mapper.BookStockMapper;
import com.sch.booksalemanagesystem142.Mapper.PurchaseOrderDetailMapper;
import com.sch.booksalemanagesystem142.Mapper.PurchaseOrderMapper;
import com.sch.booksalemanagesystem142.Service.PurchaseOrderDetailService;
import com.sch.booksalemanagesystem142.Utils.Preconditions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * PurchaseOrderDetailServiceImpl
 *
 * 负责明细层 CRUD 和库存联动（入库的 + 库存）
 *
 * 事务级别：方法级（默认 REQUIRED），遇 Exception 回滚
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class PurchaseOrderDetailServiceImpl implements PurchaseOrderDetailService {

    private static final Logger log = LoggerFactory.getLogger(PurchaseOrderDetailServiceImpl.class);

    @Autowired
    private PurchaseOrderDetailMapper detailMapper;

    @Autowired
    private PurchaseOrderMapper purchaseOrderMapper;

    @Autowired
    private BookStockMapper bookStockMapper;

    @Override
    public List<PurchaseOrderDetail> findAll() {
        List<PurchaseOrderDetail> list = detailMapper.findAll();
        return list == null ? java.util.Collections.emptyList() : list;
    }

    /**
     * 查询指定进货单号下的所有明细（若无返回空 List）
     */
    @Override
    public List<PurchaseOrderDetail> findByPoid(Integer poid) {
        Preconditions.checkNotNull(poid, "进货单ID不能为空");
        List<PurchaseOrderDetail> list = detailMapper.findByPoid(poid);
        return list == null ? java.util.Collections.emptyList() : list;
    }

    /**
     * 根据主键查询明细
     */
    @Override
    public PurchaseOrderDetail findById(Integer poDetailId) {
        Preconditions.checkNotNull(poDetailId, "明细ID不能为空");
        PurchaseOrderDetail detail = detailMapper.findById(poDetailId);
        if (detail == null) {
            throw new NotFoundException("进货明细不存在，id=" + poDetailId);
        }
        return detail;
    }

    /**
     * 创建明细并在同一事务内更新库存（新增或累加）
     */
    @Override
    public void createDetail(PurchaseOrderDetail detail) {
        // 参数校验
//        validateDetailForCreate(detail);

        // 校验父单存在性（业务级完整性）
        PurchaseOrder order = purchaseOrderMapper.findById(detail.getPoid());
        if (order == null) {
            throw new ValidationException("关联的进货单不存在：poid=" + detail.getPoid());
        }

        // 1. 插入明细（生成主键）
        int rows = detailMapper.insert(detail);
        if (rows != 1) {
            throw new BusinessException("插入进货明细失败");
        }

        // 2. 更新/创建库存（注意并发问题：建议 DB 层加行锁或在此处使用 SELECT ... FOR UPDATE）
        BookStockKey key = new BookStockKey(detail.getBookId(), detail.getWarehouseId());
        BookStock stock = bookStockMapper.findById(key);

        if (stock == null) {
            // 新建库存记录
            if (detail.getQuantity() < 0) {
                throw new ValidationException("插入数量不能为负数");
            }
            BookStock newStock = new BookStock(detail.getBookId(), detail.getWarehouseId(), detail.getQuantity());
            int inserted = bookStockMapper.insert(newStock);
            if (inserted != 1) {
                // 回滚：抛异常，事务回滚
                throw new BusinessException("插入库存记录失败");
            }
            log.info("[createDetail] 新增库存记录 bookId={}, warehouseId={}, qty={}",
                    detail.getBookId(), detail.getWarehouseId(), detail.getQuantity());
        } else {
            // 增加库存
            long newQty = (long) stock.getQuantity() + (long) detail.getQuantity();
            if (newQty > Integer.MAX_VALUE) {
                throw new BusinessException("库存数量溢出");
            }
            stock.setQuantity((int) newQty);
            int updated = bookStockMapper.update(stock);
            if (updated != 1) {
                throw new BusinessException("增加库存失败");
            }
            log.info("[createDetail] 累加库存 bookId={}, warehouseId={}, add={}, after={}",
                    detail.getBookId(), detail.getWarehouseId(), detail.getQuantity(), stock.getQuantity());
        }
    }

    /**
     * 更新明细：处理数量/仓库/图书等改变，保证库存一致性
     */
    @Override
    public void updateDetail(PurchaseOrderDetail detail) {
        // 校验基本参数
        Preconditions.checkNotNull(detail, "进货明细不能为空");
        Preconditions.checkNotNull(detail.getPoDetailId(), "明细ID不能为空");

        // 获取原记录
        PurchaseOrderDetail old = detailMapper.findById(detail.getPoDetailId());
        if (old == null) {
            throw new NotFoundException("原进货明细不存在，id=" + detail.getPoDetailId());
        }

        // 校验要更新的字段（数量不能负）
        if (detail.getQuantity() == null) {
            throw new ValidationException("数量不能为空");
        }
        if (detail.getQuantity() < 0) {
            throw new ValidationException("数量不能为负数");
        }

        // 如果图书、仓库或数量有变化，需要调整库存
        boolean sameBook = old.getBookId().equals(detail.getBookId());
        boolean sameWarehouse = old.getWarehouseId().equals(detail.getWarehouseId());
        int oldQty = old.getQuantity();
        int newQty = detail.getQuantity();

        // 三种情况：
        // 1) book & warehouse 未变：直接对该仓库调整差值（new - old）
        // 2) book 或 warehouse 变更：对旧仓库扣除 oldQty，对新仓库增加 newQty
        // 3) 需要保证在任何调整中库存不能变负

        if (sameBook && sameWarehouse) {
            int diff = newQty - oldQty;
            if (diff != 0) {
                BookStockKey key = new BookStockKey(old.getBookId(), old.getWarehouseId());
                BookStock stock = bookStockMapper.findById(key);
                if (stock == null) {
                    // 理论上不应发生（旧明细存在但库存不存在），视为数据不一致
                    throw new BusinessException("库存记录缺失，无法更新");
                }
                long after = (long) stock.getQuantity() + (long) diff;
                if (after < 0) {
                    throw new BusinessException("库存不足，更新会导致负库存");
                }
                stock.setQuantity((int) after);
                int updated = bookStockMapper.update(stock);
                if (updated != 1) {
                    throw new BusinessException("更新库存失败");
                }
                log.info("[updateDetail] 同仓库同图书，调整库存 bookId={}, warehouseId={}, diff={}, after={}",
                        key.getBookId(), key.getWarehouseId(), diff, stock.getQuantity());
            }
        } else {
            // 先对旧仓库回退 oldQty
            BookStockKey oldKey = new BookStockKey(old.getBookId(), old.getWarehouseId());
            BookStock oldStock = bookStockMapper.findById(oldKey);
            if (oldStock == null) {
                throw new BusinessException("旧仓库库存记录缺失");
            }
            long afterOld = (long) oldStock.getQuantity() - (long) oldQty;
            if (afterOld < 0) {
                throw new BusinessException("旧仓库库存不足，无法进行变更");
            }
            oldStock.setQuantity((int) afterOld);
            int u1 = bookStockMapper.update(oldStock);
            if (u1 != 1) {
                throw new BusinessException("回滚旧仓库库存失败");
            }
            log.info("[updateDetail] 旧仓库回滚 bookId={}, warehouseId={}, -{}, after={}",
                    oldKey.getBookId(), oldKey.getWarehouseId(), oldQty, oldStock.getQuantity());

            // 然后对新仓库增加 newQty（若不存在则插入）
            BookStockKey newKey = new BookStockKey(detail.getBookId(), detail.getWarehouseId());
            BookStock newStock = bookStockMapper.findById(newKey);
            if (newStock == null) {
                BookStock created = new BookStock(detail.getBookId(), detail.getWarehouseId(), newQty);
                int ins = bookStockMapper.insert(created);
                if (ins != 1) {
                    throw new BusinessException("插入新仓库库存失败");
                }
                log.info("[updateDetail] 新仓库创建并增加 bookId={}, warehouseId={}, qty={}",
                        created.getBookId(), created.getWarehouseId(), created.getQuantity());
            } else {
                long afterNew = (long) newStock.getQuantity() + (long) newQty;
                if (afterNew > Integer.MAX_VALUE) {
                    throw new BusinessException("库存数量溢出");
                }
                newStock.setQuantity((int) afterNew);
                int u2 = bookStockMapper.update(newStock);
                if (u2 != 1) {
                    throw new BusinessException("更新新仓库库存失败");
                }
                log.info("[updateDetail] 新仓库增加 bookId={}, warehouseId={}, add={}, after={}",
                        newKey.getBookId(), newKey.getWarehouseId(), newQty, newStock.getQuantity());
            }
        }

        // 最后更新明细记录本身
        int rows = detailMapper.update(detail);
        if (rows != 1) {
            throw new BusinessException("更新明细失败");
        }
        log.info("[updateDetail] 更新明细完成 id={}, newQty={}", detail.getPoDetailId(), detail.getQuantity());
    }

    /**
     * 删除明细并回滚库存（相当于把之前入库的数量从库存中扣除）
     */
    @Override
    public void deleteDetail(Integer poDetailId) {
        Preconditions.checkNotNull(poDetailId, "明细ID不能为空");

        PurchaseOrderDetail old = detailMapper.findById(poDetailId);
        if (old == null) {
            throw new NotFoundException("要删除的进货明细不存在：id=" + poDetailId);
        }

        // 回滚库存（扣除 old.getQuantity()）
        BookStockKey key = new BookStockKey(old.getBookId(), old.getWarehouseId());
        BookStock stock = bookStockMapper.findById(key);
        if (stock == null) {
            throw new BusinessException("库存记录缺失，无法回滚库存");
        }
        long after = (long) stock.getQuantity() - (long) old.getQuantity();
        if (after < 0) {
            throw new BusinessException("库存不足，删除明细会导致负库存，拒绝删除");
        }
        stock.setQuantity((int) after);
        int updated = bookStockMapper.update(stock);
        if (updated != 1) {
            throw new BusinessException("回滚库存失败");
        }
        log.info("[deleteDetail] 库存回滚 bookId={}, warehouseId={}, -{}, after={}",
                key.getBookId(), key.getWarehouseId(), old.getQuantity(), stock.getQuantity());

        // 删除明细
        int rows = detailMapper.delete(poDetailId);
        if (rows != 1) {
            throw new BusinessException("删除明细失败");
        }
        log.info("[deleteDetail] 删除明细成功 id={}", poDetailId);
    }
}
