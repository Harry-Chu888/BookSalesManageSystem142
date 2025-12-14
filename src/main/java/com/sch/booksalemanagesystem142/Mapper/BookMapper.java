package com.sch.booksalemanagesystem142.Mapper;

import com.sch.booksalemanagesystem142.Bean.Book;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface BookMapper {

    @Select("SELECT * FROM book142")
    List<Book> findAll();

    @Select("SELECT * FROM book142 WHERE bookId = #{id}")
    Book findById(Integer id);

    @Insert("INSERT INTO book142(bookName, categoryId, publisherId, author, price, totalQuantity) " +
            "VALUES(#{bookName}, #{categoryId}, #{publisherId}, #{author}, #{price}, #{totalQuantity})")
    @Options(useGeneratedKeys = true, keyProperty = "bookId")
    int insert(Book book);

    @Update("UPDATE book142 SET bookName=#{bookName}, categoryId=#{categoryId}, publisherId=#{publisherId}," +
            "author=#{author}, price=#{price}, totalQuantity=#{totalQuantity} WHERE bookId=#{bookId}")
    int update(Book book);

    @Delete("DELETE FROM book142 WHERE bookId = #{id}")
    int delete(Integer id);
}
