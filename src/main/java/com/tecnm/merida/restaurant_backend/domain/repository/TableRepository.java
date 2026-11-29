package com.tecnm.merida.restaurant_backend.domain.repository;

import com.tecnm.merida.restaurant_backend.domain.DiningTable;
import java.util.List;
import java.util.Optional;

public interface TableRepository {
    List<DiningTable> getAll();
    Optional<DiningTable> getTable(Integer tableId);
    List<DiningTable> getByAvailable(Boolean available);
    DiningTable save(DiningTable table);
    void delete(Integer tableId);
}