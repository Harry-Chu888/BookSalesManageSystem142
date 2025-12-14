package com.sch.booksalemanagesystem142.Controller;

import com.sch.booksalemanagesystem142.Bean.PurchaseOrderDetail;
import com.sch.booksalemanagesystem142.Service.PurchaseOrderDetailService;
import com.sch.booksalemanagesystem142.Utils.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 进货明细控制器
 * 包含分页查询、按订单查询、按书查询、创建、更新、删除等操作
 */
@RestController
@RequestMapping("/api/purchaseOrderDetails")
public class PurchaseOrderDetailController {

    private final PurchaseOrderDetailService detailService;

    @Autowired
    public PurchaseOrderDetailController(PurchaseOrderDetailService detailService) {
        this.detailService = detailService;
    }

    @GetMapping
    public ApiResponse<List<PurchaseOrderDetail>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {

        if (page <= 0 || size <= 0) {
            return ApiResponse.failure("分页参数必须大于 0");
        }

        List<PurchaseOrderDetail> list = detailService.findAll();

        return ApiResponse.success(list);
    }

    @GetMapping("/order/{poid}")
    public ApiResponse<List<PurchaseOrderDetail>> listByOrder(@PathVariable Integer poid) {
        List<PurchaseOrderDetail> list = detailService.findByPoid(poid);

        return ApiResponse.success(list);
    }

    @PostMapping
    public ApiResponse<String> create(@RequestBody PurchaseOrderDetail detail) {

        // 必填项校验
        if (detail == null) {
            return ApiResponse.failure("请求体不能为空");
        }
        if (detail.getPoid() == null) {
            return ApiResponse.failure("必须指定进货主单 POID");
        }
        if (detail.getBookId() == null) {
            return ApiResponse.failure("必须指定 BookID");
        }
        if (detail.getWarehouseId() == null) {
            return ApiResponse.failure("必须指定 WarehouseID");
        }
        if (detail.getQuantity() == null || detail.getQuantity() <= 0) {
            return ApiResponse.failure("数量必须大于 0");
        }
        if (detail.getPrice() == null || detail.getPrice().doubleValue() <= 0) {
            return ApiResponse.failure("单价必须大于 0");
        }

        // 执行创建（含库存自动变化）
        try {
            detailService.createDetail(detail);
        } catch (IllegalArgumentException ex) {
            return ApiResponse.failure(ex.getMessage());
        }

        return ApiResponse.success("创建成功");
    }

    // ============================================================
    // 6. 更新入库明细（支持部分更新）
    // ============================================================
    @PutMapping("/{id}")
    public ApiResponse<String> update(
            @PathVariable Integer id,
            @RequestBody PurchaseOrderDetail detail) {

        if (detail == null) {
            return ApiResponse.failure("请求体不能为空");
        }

        detail.setPoDetailId(id);

        try {
            detailService.updateDetail(detail);
        } catch (IllegalArgumentException ex) {
            return ApiResponse.failure(ex.getMessage());
        }

        return ApiResponse.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable Integer id) {

        try {
            detailService.deleteDetail(id);
        } catch (IllegalArgumentException ex) {
            return ApiResponse.failure(ex.getMessage());
        }

        return ApiResponse.success("删除成功");
    }
}
