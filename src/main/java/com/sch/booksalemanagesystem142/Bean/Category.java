package com.sch.booksalemanagesystem142.Bean;

import java.io.Serializable;

public class Category implements Serializable {

    private Integer categoryId;
    private String categoryName;
    private String remark;

    public Category() {}

    public Category(Integer categoryId, String categoryName, String remark) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.remark = remark;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    @Override
    public String toString() {
        return "Category{" +
                "categoryId=" + categoryId +
                ", categoryName='" + categoryName + '\'' +
                ", remark='" + remark + '\'' +
                '}';
    }
}
