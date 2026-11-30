package com.tecnm.merida.restaurant_backend.domain.service;

import com.tecnm.merida.restaurant_backend.domain.DiningTable;
import com.tecnm.merida.restaurant_backend.domain.repository.TableRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class TableService {

    private final TableRepository tableRepository;

    public TableService(TableRepository tableRepository) {
        this.tableRepository = tableRepository;
    }

    public List<DiningTable> getAll() {
        return tableRepository.getAll();
    }

    public Optional<DiningTable> getTable(Integer tableId) {
        return tableRepository.getTable(tableId);
    }

    public List<DiningTable> getByAvailable(Boolean available) {
        return tableRepository.getByAvailable(available);
    }

    public DiningTable save(DiningTable table) {
        if (table.getTableNumber() == null || table.getTableNumber() <= 0
                || table.getCapacity() == null || table.getCapacity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El número de mesa y la capacidad deben ser mayores a 0");
        }
        table.setTableId(null);
        if (table.getAvailable() == null) {
            table.setAvailable(true);
        }
        return tableRepository.save(table);
    }

    public DiningTable update(Integer tableId, DiningTable table) {
        DiningTable existing = tableRepository.getTable(tableId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mesa no encontrada con ID: " + tableId));

        if (table.getTableNumber() == null || table.getTableNumber() <= 0
                || table.getCapacity() == null || table.getCapacity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El número de mesa y la capacidad deben ser mayores a 0");
        }

        existing.setTableNumber(table.getTableNumber());
        existing.setCapacity(table.getCapacity());
        existing.setLocation(table.getLocation());
        existing.setAvailable(table.getAvailable() != null ? table.getAvailable() : existing.getAvailable());
        return tableRepository.save(existing);
    }

    public boolean delete(Integer tableId) {
        return getTable(tableId).map(t -> {
            tableRepository.delete(tableId);
            return true;
        }).orElse(false);
    }
}