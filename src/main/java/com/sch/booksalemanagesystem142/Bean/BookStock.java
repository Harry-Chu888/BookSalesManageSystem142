package com.sch.booksalemanagesystem142.Bean;

import java.io.Serializable;

public class BookStock extends BookStockKey implements Serializable {

    private Integer quantity;

    public BookStock() {}

    public BookStock(Integer bookId, Integer warehouseId, Integer quantity) {
        super(bookId, warehouseId);
        this.quantity = quantity;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "BookStock{" +
                "bookId=" + getBookId() +
                ", warehouseId=" + getWarehouseId() +
                ", quantity=" + quantity +
                '}';
    }
}
