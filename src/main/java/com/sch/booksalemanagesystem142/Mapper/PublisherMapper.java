package com.sch.booksalemanagesystem142.Mapper;

import com.sch.booksalemanagesystem142.Bean.Publisher;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PublisherMapper {

    @Select("SELECT * FROM publisher142")
    List<Publisher> findAll();

    @Select("SELECT * FROM publisher142 WHERE publisherId = #{id}")
    Publisher findById(Integer id);

    @Insert("INSERT INTO publisher142(publisherName, address, phone) VALUES(#{publisherName}, #{address}, #{phone})")
    @Options(useGeneratedKeys = true, keyProperty = "publisherId")
    int insert(Publisher publisher);

    @Update("UPDATE publisher142 SET publisherName=#{publisherName}, address=#{address}, phone=#{phone} WHERE publisherId=#{publisherId}")
    int update(Publisher publisher);

    @Delete("DELETE FROM publisher142 WHERE publisherId = #{id}")
    int delete(Integer id);
}
