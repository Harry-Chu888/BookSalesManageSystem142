package com.sch.booksalemanagesystem142.Bean;

import java.io.Serializable;

public class Publisher implements Serializable {

    private Integer publisherId;
    private String publisherName;
    private String address;
    private String phone;

    public Publisher() {}

    public Publisher(Integer publisherId, String publisherName, String address, String phone) {
        this.publisherId = publisherId;
        this.publisherName = publisherName;
        this.address = address;
        this.phone = phone;
    }

    public Integer getPublisherId() {
        return publisherId;
    }

    public void setPublisherId(Integer publisherId) {
        this.publisherId = publisherId;
    }

    public String getPublisherName() {
        return publisherName;
    }

    public void setPublisherName(String publisherName) {
        this.publisherName = publisherName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    @Override
    public String toString() {
        return "Publisher{" +
                "publisherId=" + publisherId +
                ", publisherName='" + publisherName + '\'' +
                ", address='" + address + '\'' +
                ", phone='" + phone + '\'' +
                '}';
    }
}
