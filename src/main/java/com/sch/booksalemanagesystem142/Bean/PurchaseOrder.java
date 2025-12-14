package com.sch.booksalemanagesystem142.Bean;

import java.io.Serializable;
import java.util.Date;

public class PurchaseOrder implements Serializable {

    private Integer poid;
    private Date poDate;
    private String supplier;

    public PurchaseOrder() {}

    public PurchaseOrder(Integer poid, Date poDate, String supplier) {
        this.poid = poid;
        this.poDate = poDate;
        this.supplier = supplier;
    }

    public Integer getPoid() {
        return poid;
    }

    public void setPoid(Integer poid) {
        this.poid = poid;
    }

    public Date getPoDate() {
        return poDate;
    }

    public void setPoDate(Date poDate) {
        this.poDate = poDate;
    }

    public String getSupplier() {
        return supplier;
    }

    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }

    @Override
    public String toString() {
        return "PurchaseOrder{" +
                "poid=" + poid +
                ", poDate=" + poDate +
                ", supplier='" + supplier + '\'' +
                '}';
    }
}
