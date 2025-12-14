package com.sch.booksalemanagesystem142.Service.Impl;

import com.sch.booksalemanagesystem142.Bean.BookStock;
import com.sch.booksalemanagesystem142.Bean.BookStockKey;
import com.sch.booksalemanagesystem142.Exception.BusinessException;
import com.sch.booksalemanagesystem142.Exception.NotFoundException;
import com.sch.booksalemanagesystem142.Exception.ValidationException;
import com.sch.booksalemanagesystem142.Mapper.BookStockMapper;
import com.sch.booksalemanagesystem142.Service.BookStockService;
import com.sch.booksalemanagesystem142.Utils.Preconditions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(rollbackFor = Exception.class)
public class BookStockServiceImpl implements BookStockService {

    private static final Logger log = LoggerFactory.getLogger(BookStockServiceImpl.class);

    @Autowired
    private BookStockMapper bookStockMapper;

    @Override
    public List<BookStock> findAll() {
        return bookStockMapper.findAll();
    }

    @Override
    public BookStock findById(BookStockKey key) {
//        Preconditions.checkNotNull(key, "库存查询的主键不能为空");
        BookStock stock = bookStockMapper.findById(key);

        if (stock == null) {
            throw new NotFoundException("库存记录不存在：bookId="
                    + key.getBookId() + ", warehouseId=" + key.getWarehouseId());
        }
        return stock;
    }

    @Override
    public void createStock(BookStock stock) {
        Preconditions.checkNotNull(stock, "库存对象不能为空");

        BookStockKey key = new BookStockKey(stock.getBookId(), stock.getWarehouseId());
        BookStock existing = bookStockMapper.findById(key);

        if (existing != null) {
            throw new BusinessException("库存记录已存在，无法重复创建");
        }
        if (stock.getQuantity() < 0) {
            throw new ValidationException("库存数量不能为负数");
        }

        int rows = bookStockMapper.insert(stock);
        if (rows != 1) {
            throw new BusinessException("创建库存记录失败");
        }

        log.info("[库存创建] bookId={}, warehouseId={}, qty={}",
                stock.getBookId(), stock.getWarehouseId(), stock.getQuantity());
    }

    @Override
    public void updateStock(BookStock stock) {
        Preconditions.checkNotNull(stock, "库存对象不能为空");

        BookStockKey key = new BookStockKey(stock.getBookId(), stock.getWarehouseId());
        BookStock existing = bookStockMapper.findById(key);

        if (existing == null) {
            throw new NotFoundException("库存记录不存在，无法更新");
        }
        if (stock.getQuantity() < 0) {
            throw new ValidationException("库存不能为负数");
        }

        int rows = bookStockMapper.update(stock);
        if (rows != 1) {
            throw new BusinessException("更新库存失败");
        }

        log.info("[库存更新] bookId={}, warehouseId={}, qty={}",
                stock.getBookId(), stock.getWarehouseId(), stock.getQuantity());
    }

    @Override
    public void deleteStock(BookStockKey key) {
        Preconditions.checkNotNull(key, "主键不能为空");

        BookStock existing = bookStockMapper.findById(key);
        if (existing == null) {
            throw new NotFoundException("库存记录不存在，无法删除");
        }

        int rows = bookStockMapper.delete(key);
        if (rows != 1) {
            throw new BusinessException("删除库存失败");
        }

        log.info("[库存删除] bookId={}, warehouseId={}", key.getBookId(), key.getWarehouseId());
    }

    @Override
    public void increaseStock(BookStockKey key, int quantity) {
        Preconditions.checkPositive(quantity, "增加库存量必须为正数");

        BookStock stock = findById(key);
        stock.setQuantity(stock.getQuantity() + quantity);

        int rows = bookStockMapper.update(stock);
        if (rows != 1) {
            throw new BusinessException("库存增加失败");
        }

        log.info("[库存增加] bookId={}, warehouseId={}, +{} → {}",
                key.getBookId(), key.getWarehouseId(), quantity, stock.getQuantity());
    }

    @Override
    public void decreaseStock(BookStockKey key, int quantity) {
        Preconditions.checkPositive(quantity, "减少库存量必须为正数");

        BookStock stock = findById(key);

        if (stock.getQuantity() < quantity) {
            throw new BusinessException("库存不足，无法扣减");
        }

        stock.setQuantity(stock.getQuantity() - quantity);

        int rows = bookStockMapper.update(stock);
        if (rows != 1) {
            throw new BusinessException("库存扣减失败");
        }

        log.info("[库存扣减] bookId={}, warehouseId={}, -{} → {}",
                key.getBookId(), key.getWarehouseId(), quantity, stock.getQuantity());
    }

    @Override
    public int getTotalStock(Integer bookId) {

        Preconditions.checkNotNull(bookId, "图书 ID 不能为空");

        Integer total = bookStockMapper.getTotalStock(bookId);

        // industrial logic: Mapper 可能返回 null，需要业务层做兜底
        int safeTotal = (total == null ? 0 : total);

        log.info("[BookStockService] 查询图书总库存 bookId={}, total={}", bookId, safeTotal);

        return safeTotal;
    }
}
