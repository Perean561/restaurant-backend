package com.tecnm.merida.restaurant_backend.persistence.crud;

import com.tecnm.merida.restaurant_backend.persistence.entity.Platillo;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface PlatilloCrudRepository extends CrudRepository<Platillo, Integer> {
    List<Platillo> findByCategoriaIgnoreCase(String categoria);
    List<Platillo> findByDisponible(Boolean disponible);
}