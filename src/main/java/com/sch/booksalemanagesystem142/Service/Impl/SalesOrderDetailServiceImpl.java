package com.sch.booksalemanagesystem142.Service.Impl;

import com.sch.booksalemanagesystem142.Bean.BookStock;
import com.sch.booksalemanagesystem142.Bean.BookStockKey;
import com.sch.booksalemanagesystem142.Bean.SalesOrder;
import com.sch.booksalemanagesystem142.Bean.SalesOrderDetail;
import com.sch.booksalemanagesystem142.Exception.BusinessException;
import com.sch.booksalemanagesystem142.Exception.NotFoundException;
import com.sch.booksalemanagesystem142.Exception.ValidationException;
import com.sch.booksalemanagesystem142.Mapper.BookStockMapper;
import com.sch.booksalemanagesystem142.Mapper.SalesOrderDetailMapper;
import com.sch.booksalemanagesystem142.Mapper.SalesOrderMapper;
import com.sch.booksalemanagesystem142.Service.SalesOrderDetailService;
import com.sch.booksalemanagesystem142.Utils.Preconditions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * SalesOrderDetailServiceImpl - 工业级实现类
 *
 * 说明：
 *  - createDetail：插入明细并在库存中扣减数量（库存不足抛出 BusinessException）
 *  - updateDetail：计算数量差值并对库存做相应 +/- 操作；若涉及仓库或图书变更，先回滚旧库，再扣新库
 *  - deleteDetail：删除明细并把原来扣减的数量返还到对应库存
 *
 * 并发与锁：
 *  - 若数据库并发高，建议在 bookStockMapper 中实现 findByIdForUpdate(key) 使用 SELECT ... FOR UPDATE，
 *    本 Impl 会优先调用该方法（见 getStockForUpdate）。
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class SalesOrderDetailServiceImpl implements SalesOrderDetailService {

    private static final Logger log = LoggerFactory.getLogger(SalesOrderDetailServiceImpl.class);

    @Autowired
    private SalesOrderDetailMapper detailMapper;

    @Autowired
    private SalesOrderMapper salesOrderMapper;

    @Autowired
    private BookStockMapper bookStockMapper;

    @Override
    public List<SalesOrderDetail> findAll() {
        List<SalesOrderDetail> list = detailMapper.findAll();
        return list == null ? java.util.Collections.emptyList() : list;
    }

    @Override
    public List<SalesOrderDetail> findBySoid(Integer soid) {
        Preconditions.checkNotNull(soid, "销售单ID不能为空");
        List<SalesOrderDetail> list = detailMapper.findBySoid(soid);
        return list == null ? java.util.Collections.emptyList() : list;
    }

    @Override
    public SalesOrderDetail findById(Integer soDetailId) {
        Preconditions.checkNotNull(soDetailId, "明细ID不能为空");
        SalesOrderDetail detail = detailMapper.findById(soDetailId);
        if (detail == null) {
            throw new NotFoundException("销售明细不存在，id=" + soDetailId);
        }
        return detail;
    }

    /**
     * 新增销售明细：要点
     *  - 检查父单存在
     *  - 校验参数（数量 > 0）
     *  - 在库存上做行级锁读取（若可用）
     *  - 检查库存充足，扣减并保存明细
     */
    @Override
    public void createDetail(SalesOrderDetail detail) {
        // 参数验证
        Preconditions.checkNotNull(detail, "销售明细不能为空");
        Preconditions.checkNotNull(detail.getSoid(), "销售单ID不能为空");
        Preconditions.checkNotNull(detail.getBookId(), "图书ID不能为空");
        Preconditions.checkNotNull(detail.getWarehouseId(), "仓库ID不能为空");
        if (detail.getQuantity() == null || detail.getQuantity() <= 0) {
            throw new ValidationException("销售数量必须大于0");
        }
        // 校验父单存在
        SalesOrder parent = salesOrderMapper.findById(detail.getSoid());
        if (parent == null) {
            throw new ValidationException("关联销售单不存在：soid=" + detail.getSoid());
        }

        BookStockKey key = new BookStockKey(detail.getBookId(), detail.getWarehouseId());

        // 获取并锁定库存记录（若实现了 FOR UPDATE）
        BookStock stock = getStockForUpdate(key);

        if (stock == null) {
            throw new BusinessException("库存记录不存在：bookId=" + key.getBookId()
                    + ", warehouseId=" + key.getWarehouseId());
        }

        // 校验库存是否充足
        if (stock.getQuantity() < detail.getQuantity()) {
            throw new BusinessException("库存不足，无法销售。当前库存：" + stock.getQuantity()
                    + "，请求销售：" + detail.getQuantity());
        }

        // 扣减库存
        long after = (long) stock.getQuantity() - (long) detail.getQuantity();
        if (after < 0) {
            throw new BusinessException("库存不足（并发校验）");
        }
        stock.setQuantity((int) after);
        int updated = bookStockMapper.update(stock);
        if (updated != 1) {
            throw new BusinessException("扣减库存失败");
        }

        // 插入明细（在同一事务）
        int rows = detailMapper.insert(detail);
        if (rows != 1) {
            // 如果明细插入失败，抛异常触发事务回滚（库存会回滚）
            throw new BusinessException("新增销售明细失败");
        }

        log.info("[createDetail] 已扣库存并新增销售明细 soDetailId={}, bookId={}, warehouseId={}, qty={}, afterStock={}",
                detail.getSoDetailId(), key.getBookId(), key.getWarehouseId(), detail.getQuantity(), stock.getQuantity());
    }

    /**
     * 更新销售明细：要点
     *  - 读取原明细 old
     *  - 计算差值 diff = newQty - oldQty
     *  - 若 book/warehouse 未变：若 diff>0 则要额外扣减库存（需检查）；若 diff<0 则回滚部分库存
     *  - 若 book 或 warehouse 变了：需要把 oldQty 返回到 oldStock，并在 newStock 扣减 newQty（检查）
     */
    @Override
    public void updateDetail(SalesOrderDetail detail) {
        Preconditions.checkNotNull(detail, "销售明细不能为空");
        Preconditions.checkNotNull(detail.getSoDetailId(), "明细ID不能为空");
        if (detail.getQuantity() == null || detail.getQuantity() < 0) {
            throw new ValidationException("数量不能为空或为负");
        }

        // 获取原记录
        SalesOrderDetail old = detailMapper.findById(detail.getSoDetailId());
        if (old == null) {
            throw new NotFoundException("原销售明细不存在，id=" + detail.getSoDetailId());
        }

        boolean sameBook = old.getBookId().equals(detail.getBookId());
        boolean sameWarehouse = old.getWarehouseId().equals(detail.getWarehouseId());
        int oldQty = old.getQuantity();
        int newQty = detail.getQuantity();

        if (sameBook && sameWarehouse) {
            int diff = newQty - oldQty; // diff>0 需要再扣 diff； diff<0 需要回补 -diff
            if (diff != 0) {
                BookStockKey key = new BookStockKey(old.getBookId(), old.getWarehouseId());
                BookStock stock = getStockForUpdate(key);
                if (stock == null) {
                    throw new BusinessException("库存记录缺失，无法更新明细");
                }
                long after = (long) stock.getQuantity() - (long) diff;
                // 注意： if diff<0 then after = stock - (negative) => stock + |diff|
                if (after < 0) {
                    throw new BusinessException("库存不足，更新会导致负库存");
                }
                stock.setQuantity((int) after);
                int u = bookStockMapper.update(stock);
                if (u != 1) {
                    throw new BusinessException("库存更新失败");
                }
                log.info("[updateDetail] 同仓库调整库存 bookId={}, warehouseId={}, diff={}, after={}",
                        key.getBookId(), key.getWarehouseId(), diff, stock.getQuantity());
            }
        } else {
            // 不同图书或仓库：先把 oldQty 补回到旧仓库（增加库存），再从新仓库扣 newQty（检查）
            BookStockKey oldKey = new BookStockKey(old.getBookId(), old.getWarehouseId());
            BookStock oldStock = getStockForUpdate(oldKey);
            if (oldStock == null) {
                // 如果旧库存记录缺失，说明数据不一致
                throw new BusinessException("旧仓库库存记录缺失，无法更新");
            }
            long afterOld = (long) oldStock.getQuantity() + (long) oldQty;
            if (afterOld > Integer.MAX_VALUE) {
                throw new BusinessException("旧仓库库存回滚后溢出");
            }
            oldStock.setQuantity((int) afterOld);
            int u1 = bookStockMapper.update(oldStock);
            if (u1 != 1) {
                throw new BusinessException("回滚旧仓库库存失败");
            }
            log.info("[updateDetail] 旧仓库回滚 bookId={}, warehouseId={}, +{}, after={}",
                    oldKey.getBookId(), oldKey.getWarehouseId(), oldQty, oldStock.getQuantity());

            // 新仓库扣减 newQty（若不存在则失败）
            BookStockKey newKey = new BookStockKey(detail.getBookId(), detail.getWarehouseId());
            BookStock newStock = getStockForUpdate(newKey);
            if (newStock == null) {
                throw new BusinessException("目标仓库库存记录不存在，无法扣减");
            }
            if (newStock.getQuantity() < newQty) {
                throw new BusinessException("目标仓库库存不足，无法更新为新的销售数量");
            }
            long afterNew = (long) newStock.getQuantity() - (long) newQty;
            newStock.setQuantity((int) afterNew);
            int u2 = bookStockMapper.update(newStock);
            if (u2 != 1) {
                throw new BusinessException("扣减目标仓库库存失败");
            }
            log.info("[updateDetail] 新仓库扣减 bookId={}, warehouseId={}, -{}, after={}",
                    newKey.getBookId(), newKey.getWarehouseId(), newQty, newStock.getQuantity());
        }

        // 最后更新明细本身
        int rows = detailMapper.update(detail);
        if (rows != 1) {
            throw new BusinessException("更新销售明细失败");
        }
        log.info("[updateDetail] 更新销售明细成功 id={}, newQty={}", detail.getSoDetailId(), newQty);
    }

    /**
     * 删除明细：将原来扣减的数量返还给对应库存
     */
    @Override
    public void deleteDetail(Integer soDetailId) {
        Preconditions.checkNotNull(soDetailId, "明细ID不能为空");
        SalesOrderDetail old = detailMapper.findById(soDetailId);
        if (old == null) {
            throw new NotFoundException("要删除的销售明细不存在：id=" + soDetailId);
        }

        BookStockKey key = new BookStockKey(old.getBookId(), old.getWarehouseId());
        BookStock stock = getStockForUpdate(key);
        if (stock == null) {
            throw new BusinessException("库存记录缺失，无法回滚库存");
        }
        long after = (long) stock.getQuantity() + (long) old.getQuantity();
        if (after > Integer.MAX_VALUE) {
            throw new BusinessException("库存回滚后溢出");
        }
        stock.setQuantity((int) after);
        int updated = bookStockMapper.update(stock);
        if (updated != 1) {
            throw new BusinessException("回滚库存失败");
        }

        int rows = detailMapper.delete(soDetailId);
        if (rows != 1) {
            throw new BusinessException("删除销售明细失败");
        }

        log.info("[deleteDetail] 删除销售明细并回滚库存 id={}, bookId={}, warehouseId={}, +{}, after={}",
                soDetailId, key.getBookId(), key.getWarehouseId(), old.getQuantity(), stock.getQuantity());
    }

    /**
     * 获取库存记录并优先尝试行级锁（SELECT ... FOR UPDATE）。
     *
     * Mapper 推荐提供：
     *   BookStock findByIdForUpdate(BookStockKey key);
     *
     * 如果 Mapper 中未实现 for-update 版本，则回退到普通 findById（注意并发风险）。
     */
    private BookStock getStockForUpdate(BookStockKey key) {
        Preconditions.checkNotNull(key, "库存主键不能为空");
        // 尝试调用 mapper 的 for-update 版本（如果你在 mapper 中实现了）
        try {
            // 使用反射调用可选的 findByIdForUpdate 方法，如果没有则捕获异常并回退
            java.lang.reflect.Method m = bookStockMapper.getClass().getMethod("findByIdForUpdate", BookStockKey.class);
            Object res = m.invoke(bookStockMapper, key);
            return (BookStock) res;
        } catch (NoSuchMethodException nsme) {
            // mapper 未实现 findByIdForUpdate，回退到普通查询
            log.debug("bookStockMapper.findByIdForUpdate 不存在，使用普通 findById（存在并发风险）");
        } catch (Exception ex) {
            log.warn("尝试调用 findByIdForUpdate 时发生异常，回退到 findById，异常：{}", ex.getMessage());
        }

        // 回退：普通读取
        return bookStockMapper.findById(key);
    }
}
