package com.sch.booksalemanagesystem142.Controller;

import com.sch.booksalemanagesystem142.Bean.Warehouse;
import com.sch.booksalemanagesystem142.Service.WarehouseService;
import com.sch.booksalemanagesystem142.Utils.ApiResponse;
import com.sch.booksalemanagesystem142.Utils.Preconditions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * WarehouseController - 仓库管理控制器
 *
 * 工业级设计原则：
 *  - 控制器不写业务逻辑，只做 I/O
 *  - 所有业务交给 Service 处理（例如禁止删除仍有关联库存的仓库）
 *  - 使用统一响应封装 ApiResponse
 *  - 参数校验使用 Preconditions
 *  - 全局异常处理自动管理异常输出
 */
@RestController
@RequestMapping("/api/warehouse")
public class WarehouseController {

    private static final Logger log = LoggerFactory.getLogger(WarehouseController.class);

    @Autowired
    private WarehouseService warehouseService;

    /**
     * 查询所有仓库
     */
    @GetMapping("/list")
    public ApiResponse<List<Warehouse>> listAll() {
        List<Warehouse> warehouses = warehouseService.findAll();
        return ApiResponse.success(warehouses);
    }

    /**
     * 根据 ID 查询仓库
     */
    @GetMapping("/{id}")
    public ApiResponse<Warehouse> getById(@PathVariable("id") Integer id) {
        Preconditions.checkNotNull(id, "仓库 ID 不能为空");

        Warehouse warehouse = warehouseService.findById(id);

        return ApiResponse.success(warehouse);
    }

    /**
     * 创建新仓库
     */
    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody Warehouse warehouse) {

        Preconditions.checkNotNull(warehouse, "仓库对象不能为空");
        Preconditions.checkNotBlank(warehouse.getWarehouseName(), "仓库名称不能为空");

        warehouseService.insertWarehouse(warehouse);

        log.info("[WarehouseController] 创建仓库 name={}", warehouse.getWarehouseName());

        return ApiResponse.success();
    }

    /**
     * 更新仓库信息
     */
    @PutMapping("/update")
    public ApiResponse<Void> update(@RequestBody Warehouse warehouse) {

        Preconditions.checkNotNull(warehouse, "仓库对象不能为空");
        Preconditions.checkNotNull(warehouse.getWarehouseId(), "仓库 ID 不能为空");
        Preconditions.checkNotBlank(warehouse.getWarehouseName(), "仓库名称不能为空");

        warehouseService.updateWarehouse(warehouse);

        log.info("[WarehouseController] 更新仓库 id={}, name={}",
                warehouse.getWarehouseId(), warehouse.getWarehouseName());

        return ApiResponse.success();
    }

    /**
     * 删除仓库
     *
     * 工业级注意事项：
     *  - Service 层需检查该仓库是否存在库存（BookStock）记录
     *  - 若存在，则禁止删除，以避免数据不一致
     */
    @DeleteMapping("/delete/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Integer id) {

        Preconditions.checkNotNull(id, "仓库 ID 不能为空");

        warehouseService.deleteWarehouse(id);

        log.info("[WarehouseController] 删除仓库 id={}", id);

        return ApiResponse.success();
    }
}
