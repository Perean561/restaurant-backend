package com.tecnm.merida.restaurant_backend.persistence;

import com.tecnm.merida.restaurant_backend.domain.DiningTable;
import com.tecnm.merida.restaurant_backend.domain.repository.TableRepository;
import com.tecnm.merida.restaurant_backend.persistence.crud.MesaCrudRepository;
import com.tecnm.merida.restaurant_backend.persistence.entity.Mesa;
import com.tecnm.merida.restaurant_backend.persistence.mapper.TableMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class MesaRepository implements TableRepository {

    private final MesaCrudRepository mesaCrudRepository;
    private final TableMapper mapper;

    public MesaRepository(MesaCrudRepository mesaCrudRepository, TableMapper mapper) {
        this.mesaCrudRepository = mesaCrudRepository;
        this.mapper = mapper;
    }

    @Override
    public List<DiningTable> getAll() {
        return mapper.toDiningTables((List<Mesa>) mesaCrudRepository.findAll());
    }

    @Override
    public Optional<DiningTable> getTable(Integer tableId) {
        return mesaCrudRepository.findById(tableId).map(mapper::toDiningTable);
    }

    @Override
    public List<DiningTable> getByAvailable(Boolean available) {
        return mapper.toDiningTables(mesaCrudRepository.findByDisponible(available));
    }

    @Override
    public DiningTable save(DiningTable table) {
        Mesa mesa = mapper.toMesa(table);
        return mapper.toDiningTable(mesaCrudRepository.save(mesa));
    }

    @Override
    public void delete(Integer tableId) {
        mesaCrudRepository.deleteById(tableId);
    }
}