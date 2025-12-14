package com.sch.booksalemanagesystem142.Controller;

import com.sch.booksalemanagesystem142.Bean.PurchaseOrder;
import com.sch.booksalemanagesystem142.Service.PurchaseOrderService;
import com.sch.booksalemanagesystem142.Utils.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 进货单主表控制器（采购单管理）
 * 包含分页、查询、创建、更新、删除等操作
 */
@RestController
@RequestMapping("/api/purchaseOrders")
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    @Autowired
    public PurchaseOrderController(PurchaseOrderService service) {
        this.purchaseOrderService = service;
    }

    /**
     * 分页获取进货单列表
     */
    @GetMapping("/list")
    public ApiResponse<List<PurchaseOrder>> getAll(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {

        if (page <= 0 || size <= 0) {
            return ApiResponse.failure("分页参数必须大于 0");
        }

        List<PurchaseOrder> list = purchaseOrderService.findAll();

        return ApiResponse.success(list);
    }

    /**
     * 根据订单 ID 获取进货单
     */
    @GetMapping("/{poid}")
    public ApiResponse<PurchaseOrder> getById(@PathVariable Integer poid) {

        PurchaseOrder order = purchaseOrderService.findById(poid);
        if (order == null) {
            return ApiResponse.failure("进货单不存在，ID = " + poid);
        }

        return ApiResponse.success(order);
    }

    /**
     * 创建新的进货单
     */
    @PostMapping
    public ApiResponse<String> create(@RequestBody PurchaseOrder order) {

        if (order == null) {
            return ApiResponse.failure("提交数据不能为空");
        }
        if (order.getSupplier() == null || order.getSupplier().isEmpty()) {
            return ApiResponse.failure("必须填写供应商名称");
        }

        purchaseOrderService.insertOrder(order);

        return ApiResponse.success("创建成功");
    }

    /**
     * 更新进货单
     */
    @PutMapping("/{poid}")
    public ApiResponse<String> update(
            @PathVariable Integer poid,
            @RequestBody PurchaseOrder order) {

        PurchaseOrder exist = purchaseOrderService.findById(poid);
        if (exist == null) {
            return ApiResponse.failure("更新失败：进货单不存在");
        }

        // 设置 ID，防止用户提交 body 中无 ID 或错误 ID
        order.setPoid(poid);

        purchaseOrderService.updateOrder(order);
        return ApiResponse.success("更新成功");
    }

    /**
     * 删除进货单（含业务规则校验）
     */
    @DeleteMapping("/{poid}")
    public ApiResponse<String> delete(@PathVariable Integer poid) {

        if(poid == null || poid <= 0){
            return ApiResponse.failure("删除失败：该订单号不存在");
        }

        purchaseOrderService.deleteOrder(poid);

        return ApiResponse.success("删除成功");
    }
}
