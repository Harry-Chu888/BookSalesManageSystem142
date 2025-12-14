package com.sch.booksalemanagesystem142.Service;

import com.sch.booksalemanagesystem142.Bean.BookStock;
import com.sch.booksalemanagesystem142.Bean.BookStockKey;

import java.util.List;

public interface BookStockService {

    /**
     * 获取所有库存记录
     */
    List<BookStock> findAll();

    /**
     * 根据复合主键查询库存
     */
    BookStock findById(BookStockKey key);

    /**
     * 创建库存记录
     * 若已存在则必须抛异常，避免覆盖数据
     */
    void createStock(BookStock stock);

    /**
     * 更新库存数量
     */
    void updateStock(BookStock stock);

    /**
     * 删除库存记录
     */
    void deleteStock(BookStockKey key);

    /**
     * 增加库存（线程安全）
     */
    void increaseStock(BookStockKey key, int quantity);

    /**
     * 减少库存（含库存不足校验）
     */
    void decreaseStock(BookStockKey key, int quantity);

    /**
     * 获取某个书籍在所有仓库的总库存量
     */
    int getTotalStock(Integer bookId);
}
