package com.sch.booksalemanagesystem142.Bean;

import java.io.Serializable;
import java.math.BigDecimal;

public class Book implements Serializable {

    private Integer bookId;
    private String bookName;
    private Integer categoryId;
    private Integer publisherId;
    private String author;
    private BigDecimal price;
    private Integer totalQuantity;

    public Book() {}

    public Book(Integer bookId, String bookName, Integer categoryId, Integer publisherId,
                String author, BigDecimal price, Integer totalQuantity) {
        this.bookId = bookId;
        this.bookName = bookName;
        this.categoryId = categoryId;
        this.publisherId = publisherId;
        this.author = author;
        this.price = price;
        this.totalQuantity = totalQuantity;
    }

    public Integer getBookId() {
        return bookId;
    }

    public void setBookId(Integer bookId) {
        this.bookId = bookId;
    }

    public String getBookName() {
        return bookName;
    }

    public void setBookName(String bookName) {
        this.bookName = bookName;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getPublisherId() {
        return publisherId;
    }

    public void setPublisherId(Integer publisherId) {
        this.publisherId = publisherId;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(Integer totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    @Override
    public String toString() {
        return "Book{" +
                "bookId=" + bookId +
                ", bookName='" + bookName + '\'' +
                ", categoryId=" + categoryId +
                ", publisherId=" + publisherId +
                ", author='" + author + '\'' +
                ", price=" + price +
                ", totalQuantity=" + totalQuantity +
                '}';
    }
}
