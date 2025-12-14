package com.sch.booksalemanagesystem142.Bean;

import java.io.Serializable;

public class BookStockKey implements Serializable {

    private Integer bookId;
    private Integer warehouseId;

    public BookStockKey() {}

    public BookStockKey(Integer bookId, Integer warehouseId) {
        this.bookId = bookId;
        this.warehouseId = warehouseId;
    }

    public Integer getBookId() {
        return bookId;
    }

    public void setBookId(Integer bookId) {
        this.bookId = bookId;
    }

    public Integer getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(Integer warehouseId) {
        this.warehouseId = warehouseId;
    }

    @Override
    public String toString() {
        return "BookStockKey{" +
                "bookId=" + bookId +
                ", warehouseId=" + warehouseId +
                '}';
    }
}
