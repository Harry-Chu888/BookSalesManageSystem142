package com.sch.booksalemanagesystem142.Controller;

import com.sch.booksalemanagesystem142.Bean.Category;
import com.sch.booksalemanagesystem142.Service.CategoryService;
import com.sch.booksalemanagesystem142.Utils.ApiResponse;
import com.sch.booksalemanagesystem142.Utils.Preconditions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CategoryController - 图书分类管理
 *
 *  - 控制器只负责 I/O（输入输出），业务逻辑全部由 Service 层处理
 *  - 使用统一响应模型 ApiResponse
 *  - 使用全局异常处理器处理业务异常
 *  - 日志记录关键操作
 */
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    private static final Logger log = LoggerFactory.getLogger(CategoryController.class);

    @Autowired
    private CategoryService categoryService;

    /**
     * 查询所有分类
     */
    @GetMapping("/list")
    public ApiResponse<List<Category>> listAll() {
        List<Category> list = categoryService.findAll();
        return ApiResponse.success(list);
    }

    /**
     * 根据 ID 查询分类
     */
    @GetMapping("/{id}")
    public ApiResponse<Category> getById(@PathVariable("id") Integer id) {
        Preconditions.checkNotNull(id, "分类ID不能为空");

        Category category = categoryService.findById(id);
        return ApiResponse.success(category);
    }

    /**
     * 创建分类
     */
    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody Category category) {
        Preconditions.checkNotNull(category, "分类对象不能为空");
        Preconditions.checkNotBlank(category.getCategoryName(), "分类名称不能为空");

        categoryService.insertCategory(category);

        log.info("[CategoryController] 创建分类：name={}", category.getCategoryName());
        return ApiResponse.success();
    }

    /**
     * 更新分类
     */
    @PutMapping("/update")
    public ApiResponse<Void> update(@RequestBody Category category) {
        Preconditions.checkNotNull(category, "分类对象不能为空");
        Preconditions.checkNotNull(category.getCategoryId(), "分类ID不能为空");
        Preconditions.checkNotBlank(category.getCategoryName(), "分类名称不能为空");

        categoryService.updateCategory(category);

        log.info("[CategoryController] 更新分类：id={}, name={}", category.getCategoryId(), category.getCategoryName());
        return ApiResponse.success();
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/delete/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Integer id) {
        Preconditions.checkNotNull(id, "分类ID不能为空");

        categoryService.deleteCategory(id);

        log.info("[CategoryController] 删除分类：id={}", id);
        return ApiResponse.success();
    }
}
