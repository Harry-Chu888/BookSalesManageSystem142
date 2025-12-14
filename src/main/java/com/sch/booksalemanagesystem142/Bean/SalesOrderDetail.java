package com.sch.booksalemanagesystem142.Bean;

import java.io.Serializable;
import java.math.BigDecimal;

public class SalesOrderDetail implements Serializable {

    private Integer soDetailId;
    private Integer soid;
    private Integer bookId;
    private Integer warehouseId;
    private Integer quantity;
    private BigDecimal price;

    public SalesOrderDetail() {}

    public SalesOrderDetail(Integer soDetailId, Integer soid, Integer bookId,
                            Integer warehouseId, Integer quantity, BigDecimal price) {
        this.soDetailId = soDetailId;
        this.soid = soid;
        this.bookId = bookId;
        this.warehouseId = warehouseId;
        this.quantity = quantity;
        this.price = price;
    }

    public Integer getSoDetailId() {
        return soDetailId;
    }

    public void setSoDetailId(Integer soDetailId) {
        this.soDetailId = soDetailId;
    }

    public Integer getSoid() {
        return soid;
    }

    public void setSoid(Integer soid) {
        this.soid = soid;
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

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    @Override
    public String toString() {
        return "SalesOrderDetail{" +
                "soDetailId=" + soDetailId +
                ", soid=" + soid +
                ", bookId=" + bookId +
                ", warehouseId=" + warehouseId +
                ", quantity=" + quantity +
                ", price=" + price +
                '}';
    }
}
