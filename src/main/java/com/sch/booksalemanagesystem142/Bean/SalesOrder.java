package com.sch.booksalemanagesystem142.Bean;

import java.io.Serializable;
import java.util.Date;

public class SalesOrder implements Serializable {

    private Integer soid;
    private Date soDate;
    private String customer;

    public SalesOrder() {}

    public SalesOrder(Integer soid, Date soDate, String customer) {
        this.soid = soid;
        this.soDate = soDate;
        this.customer = customer;
    }

    public Integer getSoid() {
        return soid;
    }

    public void setSoid(Integer soid) {
        this.soid = soid;
    }

    public Date getSoDate() {
        return soDate;
    }

    public void setSoDate(Date soDate) {
        this.soDate = soDate;
    }

    public String getCustomer() {
        return customer;
    }

    public void setCustomer(String customer) {
        this.customer = customer;
    }

    @Override
    public String toString() {
        return "SalesOrder{" +
                "soid=" + soid +
                ", soDate=" + soDate +
                ", customer='" + customer + '\'' +
                '}';
    }
}
