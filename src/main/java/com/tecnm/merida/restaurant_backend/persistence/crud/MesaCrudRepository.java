package com.tecnm.merida.restaurant_backend.persistence.crud;

import com.tecnm.merida.restaurant_backend.persistence.entity.Mesa;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface MesaCrudRepository extends CrudRepository<Mesa, Integer> {
    List<Mesa> findByDisponible(Boolean disponible);
    boolean existsByNumeroMesa(Integer numeroMesa);
}