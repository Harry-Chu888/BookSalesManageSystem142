package com.sch.booksalemanagesystem142.Service;

import com.sch.booksalemanagesystem142.Bean.Category;

import java.util.List;

public interface CategoryService {
    List<Category> findAll();
    Category findById(Integer id);
    boolean insertCategory(Category category);
    boolean updateCategory(Category category);
    boolean deleteCategory(Integer id);
}
