package com.sch.booksalemanagesystem142.Controller;

import com.sch.booksalemanagesystem142.Bean.SalesOrderDetail;
import com.sch.booksalemanagesystem142.Service.SalesOrderDetailService;
import com.sch.booksalemanagesystem142.Utils.ApiResponse;
import com.sch.booksalemanagesystem142.Utils.Preconditions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/salesOrderDetails")
public class SalesOrderDetailController {

    private static final Logger log = LoggerFactory.getLogger(SalesOrderDetailController.class);

    private final SalesOrderDetailService detailService;

    @Autowired
    public SalesOrderDetailController(SalesOrderDetailService detailService) {
        this.detailService = detailService;
    }

    // ============================================================
    // 1. 分页获取所有销售明细
    // ============================================================
    @GetMapping
    public ApiResponse<List<SalesOrderDetail>> getAll(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {

        if (page <= 0 || size <= 0) {
            return ApiResponse.failure("分页参数必须大于 0");
        }

        List<SalesOrderDetail> all = detailService.findAll();
        if (all.isEmpty()) {
            return ApiResponse.success(all);
        }

        int from = (page - 1) * size;
        if (from >= all.size()) {
            return ApiResponse.success(List.of());
        }

        int to = Math.min(from + size, all.size());
        return ApiResponse.success(all.subList(from, to));
    }

    // ============================================================
    // 2. 根据 SOID 查询明细记录
    // ============================================================
    @GetMapping("/order/{soid}")
    public ApiResponse<List<SalesOrderDetail>> listByOrder(@PathVariable Integer soid) {
        try {
            Preconditions.checkNotNull(soid, "销售单 ID 不能为空");
            return ApiResponse.success(detailService.findBySoid(soid));
        } catch (Exception ex) {
            log.error("[listByOrder] soid={} err={}", soid, ex.getMessage(), ex);
            return ApiResponse.failure("查询失败: " + ex.getMessage());
        }
    }

    // ============================================================
    // 3. 创建销售明细（关键：扣库存）
    // ============================================================
    @PostMapping
    public ApiResponse<Void> create(@RequestBody SalesOrderDetail detail) {

        try {
            Preconditions.checkNotNull(detail, "请求体不能为空");
            Preconditions.checkNotNull(detail.getSoid(), "销售单ID不能为空");
            Preconditions.checkNotNull(detail.getBookId(), "图书ID不能为空");
            Preconditions.checkNotNull(detail.getWarehouseId(), "仓库ID不能为空");
            Preconditions.checkPositive(detail.getQuantity(),
                    "数量必须大于 0");

            detailService.createDetail(detail);  // 扣库存由 Service 自动处理

            log.info("[create] 创建销售明细成功 soid={}, book={}, qty={}",
                    detail.getSoid(), detail.getBookId(), detail.getQuantity());

            return ApiResponse.success();

        } catch (IllegalArgumentException iae) {
            log.warn("[create] 参数错误: {}", iae.getMessage());
            return ApiResponse.failure(iae.getMessage());
        } catch (Exception ex) {
            log.error("[create] 创建销售明细异常: {}", ex.getMessage(), ex);
            return ApiResponse.failure("创建失败: " + ex.getMessage());
        }
    }

    // ============================================================
    // 4. 更新销售明细（关键：差值调整库存）
    // ============================================================
    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Integer id,
                                    @RequestBody SalesOrderDetail detail) {

        try {
            Preconditions.checkNotNull(id, "明细ID不能为空");
            Preconditions.checkNotNull(detail, "请求体不能为空");

            detail.setSoid(id);

            detailService.updateDetail(detail);  // 差额调整库存 由 Service 自动处理

            log.info("[update] 更新销售明细 id={}", id);
            return ApiResponse.success();

        } catch (IllegalArgumentException iae) {
            log.warn("[update] 参数错误: {}", iae.getMessage());
            return ApiResponse.failure(iae.getMessage());
        } catch (Exception ex) {
            log.error("[update] 更新销售明细异常: {}", ex.getMessage(), ex);
            return ApiResponse.failure("更新失败: " + ex.getMessage());
        }
    }

    // ============================================================
    // 5. 删除销售明细（关键：库存返还）
    // ============================================================
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Integer id) {

        try {
            Preconditions.checkNotNull(id, "明细ID不能为空");

            detailService.deleteDetail(id);  // 库存返还由 Service 自动处理

            log.info("[delete] 删除销售明细 id={}", id);
            return ApiResponse.success();

        } catch (IllegalArgumentException iae) {
            log.warn("[delete] 参数错误: {}", iae.getMessage());
            return ApiResponse.failure(iae.getMessage());
        } catch (Exception ex) {
            log.error("[delete] 删除销售明细异常: {}", ex.getMessage(), ex);
            return ApiResponse.failure("删除失败: " + ex.getMessage());
        }
    }
}
