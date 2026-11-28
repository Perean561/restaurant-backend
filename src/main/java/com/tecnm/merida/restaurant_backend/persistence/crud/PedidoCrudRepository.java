package com.tecnm.merida.restaurant_backend.persistence.crud;

import com.tecnm.merida.restaurant_backend.persistence.entity.Pedido;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface PedidoCrudRepository extends CrudRepository<Pedido, Integer> {
    List<Pedido> findByIdMesa(Integer idMesa);
    List<Pedido> findByIdUsuario(String idUsuario);
}