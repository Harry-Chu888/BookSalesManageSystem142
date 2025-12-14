package com.sch.booksalemanagesystem142.Controller;

import com.sch.booksalemanagesystem142.Bean.BookStock;
import com.sch.booksalemanagesystem142.Bean.BookStockKey;
import com.sch.booksalemanagesystem142.Service.BookStockService;
import com.sch.booksalemanagesystem142.Utils.ApiResponse;
import com.sch.booksalemanagesystem142.Utils.Preconditions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * BookStockController - 图书库存管理控制器
 *
 * 工业级设计原则：
 *  - Controller 只负责输入输出，不包含任何业务逻辑
 *  - Service 层负责所有库存业务，如：入库、出库、锁定、安全库存校验等
 *  - 使用统一响应结构 ApiResponse
 *  - 参数校验采用 Preconditions
 *  - 全局异常处理器负责统一错误输出
 */
@RestController
@RequestMapping("/api/stock")
public class BookStockController {

    private static final Logger log = LoggerFactory.getLogger(BookStockController.class);

    @Autowired
    private BookStockService bookStockService;

    /**
     * 查询所有库存记录
     */
    @GetMapping("/list")
    public ApiResponse<List<BookStock>> listAll() {
        List<BookStock> list = bookStockService.findAll();
        return ApiResponse.success(list);
    }

    /**
     * 根据图书 ID 查询库存
     */
    @GetMapping("/book/{bookId}")
    public ApiResponse<BookStock> findByBookId(@PathVariable("bookId") BookStockKey bookId) {
        Preconditions.checkNotNull(bookId, "图书 ID 不能为空");

        BookStock bookStock = bookStockService.findById(bookId);
        return ApiResponse.success(bookStock);
    }

    /**
     * 根据仓库 ID 查询库存（一个仓库中所有书）
     */
    @GetMapping("/warehouse/{warehouseId}")
    public ApiResponse<BookStock> findByWarehouseId(@PathVariable("warehouseId") BookStockKey warehouseId) {
        Preconditions.checkNotNull(warehouseId, "仓库 ID 不能为空");

        BookStock bookStock = bookStockService.findById(warehouseId);
        return ApiResponse.success(bookStock);
    }

    /**
     * 手动调整库存数量（说明：通常不允许在生产环境使用）
     *
     * 本操作应受 RBAC 权限控制（例如管理员权限）。
     * 实际业务中库存变动应通过进货/销售明细完成，而不是手动修改。
     * 这里仅提供接口满足课程实验需求。
     */
    @PutMapping("/adjust")
    public ApiResponse<Void> adjustStock(@RequestBody BookStock stock) {

        Preconditions.checkNotNull(stock, "库存对象不能为空");
        Preconditions.checkNotNull(stock.getBookId(), "图书 ID 不能为空");
        Preconditions.checkNotNull(stock.getWarehouseId(), "仓库 ID 不能为空");
        Preconditions.checkNotNull(stock.getQuantity(), "调整后的数量不能为空");

        bookStockService.updateStock(stock);

        log.warn("[BookStockController] 手动调整库存 bookId={}, warehouseId={}, quantity={}",
                stock.getBookId(), stock.getWarehouseId(), stock.getQuantity());

        return ApiResponse.success();
    }

    /**
     * 查询某个书籍在所有仓库的总库存量
     */
    @GetMapping("/total/{bookId}")
    public ApiResponse<Integer> getTotalStock(@PathVariable("bookId") Integer bookId) {
        Preconditions.checkNotNull(bookId, "图书 ID 不能为空");

        int total = bookStockService.getTotalStock(bookId);
        return ApiResponse.success(total);
    }
}
