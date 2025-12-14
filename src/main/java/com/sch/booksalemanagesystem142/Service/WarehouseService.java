package com.sch.booksalemanagesystem142.Service;

import com.sch.booksalemanagesystem142.Bean.Warehouse;

import java.util.List;

public interface WarehouseService {
    List<Warehouse> findAll();
    Warehouse findById(Integer id);
    boolean insertWarehouse(Warehouse warehouse);
    boolean updateWarehouse(Warehouse warehouse);
    boolean deleteWarehouse(Integer id);
}
