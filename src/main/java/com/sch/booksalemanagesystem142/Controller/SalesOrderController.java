package com.sch.booksalemanagesystem142.Controller;

import com.sch.booksalemanagesystem142.Bean.SalesOrder;
import com.sch.booksalemanagesystem142.Service.SalesOrderService;
import com.sch.booksalemanagesystem142.Utils.ApiResponse;
import com.sch.booksalemanagesystem142.Utils.Preconditions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * SalesOrderController - 销售单主表控制器
 *
 * 提供：
 *  - 分页查询（Controller 层分页，若 Service 层支持分页可替换）
 *  - 按 ID 查询
 *  - 创建（创建主单，仅创建主表；明细由 SalesOrderDetailController/Service 管理）
 *  - 更新（只更新主表字段）
 *  - 删除（删除前由 Service 检查是否存在明细）
 */

@RestController
@RequestMapping("/api/salesOrders")
public class SalesOrderController {

    private static final Logger log = LoggerFactory.getLogger(SalesOrderController.class);

    private final SalesOrderService salesOrderService;

    @Autowired
    public SalesOrderController(SalesOrderService salesOrderService) {
        this.salesOrderService = salesOrderService;
    }

    /**
     * 分页列出销售单
     * page 从 1 开始，size 为每页数量
     */
    @GetMapping
    public ApiResponse<List<SalesOrder>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {

        if (page == null || page <= 0 || size == null || size <= 0) {
            return ApiResponse.failure("分页参数非法：page 和 size 必须大于 0");
        }

        List<SalesOrder> all = salesOrderService.findAll();
        if (all == null || all.isEmpty()) {
            return ApiResponse.success(Collections.emptyList());
        }

        int fromIndex = (page - 1) * size;
        if (fromIndex >= all.size()) {
            // 返回空列表，而不是错误
            return ApiResponse.success(Collections.emptyList());
        }
        int toIndex = Math.min(fromIndex + size, all.size());
        List<SalesOrder> pageList = new ArrayList<>(all.subList(fromIndex, toIndex));

        return ApiResponse.success(pageList);
    }

    /**
     * 根据 ID 查询单条销售单
     */
    @GetMapping("/{soid}")
    public ApiResponse<SalesOrder> getById(@PathVariable("soid") Integer soid) {
        try {
            Preconditions.checkNotNull(soid, "销售单ID不能为空");
            SalesOrder order = salesOrderService.findById(soid);
            if (order == null) {
                return ApiResponse.failure("销售单不存在，ID=" + soid);
            }
            return ApiResponse.success(order);
        } catch (Exception ex) {
            log.error("[getById] 查询销售单异常 soid={}, err={}", soid, ex.getMessage(), ex);
            return ApiResponse.failure("查询销售单失败: " + ex.getMessage());
        }
    }

    /**
     * 创建销售单（仅创建主表）
     * 明细的创建应通过 SalesOrderDetailController 完成以触发库存变更
     */
    @PostMapping
    public ApiResponse<Void> create(@RequestBody SalesOrder order) {
        try {
            Preconditions.checkNotNull(order, "请求体不能为空");
            Preconditions.checkNotNull(order.getSoDate(), "销售日期不能为空");
            Preconditions.checkNotNull(order.getCustomer(), "客户名称不能为空");

            salesOrderService.createOrder(order);

            log.info("[create] 创建销售单 soid={}, customer={}", order.getSoid(), order.getCustomer());
            return ApiResponse.success();
        } catch (IllegalArgumentException iae) {
            log.warn("[create] 参数校验失败: {}", iae.getMessage());
            return ApiResponse.failure(iae.getMessage());
        } catch (Exception ex) {
            log.error("[create] 创建销售单异常: {}", ex.getMessage(), ex);
            return ApiResponse.failure("创建销售单失败: " + ex.getMessage());
        }
    }

    /**
     * 更新销售单（仅主表字段如客户/日期等）
     */
    @PutMapping("/{soid}")
    public ApiResponse<Void> update(@PathVariable("soid") Integer soid, @RequestBody SalesOrder order) {
        try {
            Preconditions.checkNotNull(soid, "销售单ID不能为空");
            Preconditions.checkNotNull(order, "请求体不能为空");

            SalesOrder exist = salesOrderService.findById(soid);
            if (exist == null) {
                return ApiResponse.failure("更新失败：销售单不存在，ID=" + soid);
            }

            // 强制使用路径 ID，避免 body 中篡改
            order.setSoid(soid);
            salesOrderService.updateOrder(order);

            log.info("[update] 更新销售单 soid={}", soid);
            return ApiResponse.success();
        } catch (IllegalArgumentException iae) {
            log.warn("[update] 参数校验失败: {}", iae.getMessage());
            return ApiResponse.failure(iae.getMessage());
        } catch (Exception ex) {
            log.error("[update] 更新销售单异常 soid={}, err={}", soid, ex.getMessage(), ex);
            return ApiResponse.failure("更新销售单失败: " + ex.getMessage());
        }
    }

    /**
     * 删除销售单（删除前 Service 层需校验是否存在明细）
     */
    @DeleteMapping("/{soid}")
    public ApiResponse<Void> delete(@PathVariable("soid") Integer soid) {
        try {
            Preconditions.checkNotNull(soid, "销售单ID不能为空");

            salesOrderService.deleteOrder(soid);

            log.info("[delete] 删除销售单 soid={}", soid);
            return ApiResponse.success();
        } catch (IllegalArgumentException iae) {
            log.warn("[delete] 参数校验失败: {}", iae.getMessage());
            return ApiResponse.failure(iae.getMessage());
        } catch (Exception ex) {
            log.error("[delete] 删除销售单异常 soid={}, err={}", soid, ex.getMessage(), ex);
            return ApiResponse.failure("删除销售单失败: " + ex.getMessage());
        }
    }
}
