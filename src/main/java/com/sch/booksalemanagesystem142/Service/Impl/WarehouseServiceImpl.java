package com.sch.booksalemanagesystem142.Service.Impl;

import com.sch.booksalemanagesystem142.Bean.Warehouse;
import com.sch.booksalemanagesystem142.Mapper.WarehouseMapper;
import com.sch.booksalemanagesystem142.Service.WarehouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(rollbackFor = Exception.class)
public class WarehouseServiceImpl implements WarehouseService {

    @Autowired
    private WarehouseMapper warehouseMapper;

    @Override
    public List<Warehouse> findAll() {
        return warehouseMapper.findAll();
    }

    @Override
    public Warehouse findById(Integer id) {
        return warehouseMapper.findById(id);
    }

    @Override
    public boolean insertWarehouse(Warehouse warehouse) {
        return warehouseMapper.insert(warehouse) > 0;
    }

    @Override
    public boolean updateWarehouse(Warehouse warehouse) {
        return warehouseMapper.update(warehouse) > 0;
    }

    @Override
    public boolean deleteWarehouse(Integer id) {
        return warehouseMapper.delete(id) > 0;
    }
}
