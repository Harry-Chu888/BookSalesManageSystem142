package com.sch.booksalemanagesystem142.Bean;

import java.io.Serializable;
import java.math.BigDecimal;

public class PurchaseOrderDetail implements Serializable {

    private Integer poDetailId;
    private Integer poid;
    private Integer bookId;
    private Integer warehouseId;
    private Integer quantity;
    private BigDecimal price;

    public PurchaseOrderDetail() {}

    public PurchaseOrderDetail(Integer poDetailId, Integer poid, Integer bookId,
                               Integer warehouseId, Integer quantity, BigDecimal price) {
        this.poDetailId = poDetailId;
        this.poid = poid;
        this.bookId = bookId;
        this.warehouseId = warehouseId;
        this.quantity = quantity;
        this.price = price;
    }

    public Integer getPoDetailId() {
        return poDetailId;
    }

    public void setPoDetailId(Integer poDetailId) {
        this.poDetailId = poDetailId;
    }

    public Integer getPoid() {
        return poid;
    }

    public void setPoid(Integer poid) {
        this.poid = poid;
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
        return "PurchaseOrderDetail{" +
                "poDetailId=" + poDetailId +
                ", poid=" + poid +
                ", bookId=" + bookId +
                ", warehouseId=" + warehouseId +
                ", quantity=" + quantity +
                ", price=" + price +
                '}';
    }
}
