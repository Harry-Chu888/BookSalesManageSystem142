package com.sch.booksalemanagesystem142.Service;

import com.sch.booksalemanagesystem142.Bean.Book;

import java.util.List;

public interface BookService {
    List<Book> findAll();
    Book findById(Integer id);
    boolean insertBook(Book book);
    boolean updateBook(Book book);
    boolean deleteBook(Integer id);
}
