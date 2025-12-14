package com.sch.booksalemanagesystem142.Mapper;

import com.sch.booksalemanagesystem142.Bean.BookStock;
import com.sch.booksalemanagesystem142.Bean.BookStockKey;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface BookStockMapper {

    @Select("SELECT * FROM bookstock142")
    List<BookStock> findAll();

    @Select("SELECT * FROM bookstock142 WHERE bookId=#{bookId} AND warehouseId=#{warehouseId}")
    BookStock findById(BookStockKey key);

    @Insert("INSERT INTO bookstock142(bookId, warehouseId, quantity) VALUES(#{bookId}, #{warehouseId}, #{quantity})")
    int insert(BookStock stock);

    @Update("UPDATE bookstock142 SET quantity=#{quantity} WHERE bookId=#{bookId} AND warehouseId=#{warehouseId}")
    int update(BookStock stock);

    @Delete("DELETE FROM bookstock142 WHERE bookId=#{bookId} AND warehouseId=#{warehouseId}")
    int delete(BookStockKey key);

    /**
     * 查询某个书籍在所有仓库的总库存数量
     */
    @Select("SELECT COALESCE(SUM(quantity), 0) FROM book_stock WHERE book_id = #{bookId}")
    Integer getTotalStock(Integer bookId);
}
