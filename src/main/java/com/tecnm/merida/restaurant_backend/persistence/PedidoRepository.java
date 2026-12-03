package com.tecnm.merida.restaurant_backend.persistence;

import com.tecnm.merida.restaurant_backend.domain.Order;
import com.tecnm.merida.restaurant_backend.domain.repository.OrderRepository;
import com.tecnm.merida.restaurant_backend.persistence.crud.PedidoCrudRepository;
import com.tecnm.merida.restaurant_backend.persistence.entity.DetallePedidoPK;
import com.tecnm.merida.restaurant_backend.persistence.entity.Pedido;
import com.tecnm.merida.restaurant_backend.persistence.mapper.OrderMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PedidoRepository implements OrderRepository {

    private final PedidoCrudRepository pedidoCrudRepository;
    private final OrderMapper mapper;

    public PedidoRepository(PedidoCrudRepository pedidoCrudRepository, OrderMapper mapper) {
        this.pedidoCrudRepository = pedidoCrudRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Order> getAll() {
        return mapper.toOrders((List<Pedido>) pedidoCrudRepository.findAll());
    }

    @Override
    public Optional<Order> getOrder(Integer orderId) {
        return pedidoCrudRepository.findById(orderId).map(mapper::toOrder);
    }

    @Override
    public List<Order> getByTableId(Integer tableId) {
        return mapper.toOrders(pedidoCrudRepository.findByIdMesa(tableId));
    }

    @Override
    public Order save(Order order) {
        Pedido pedido = mapper.toPedido(order);
        if (pedido.getDetalles() != null) {
            pedido.getDetalles().forEach(detalle -> {
                if (detalle.getId() == null) {
                    detalle.setId(new DetallePedidoPK());
                }
                detalle.setPedido(pedido);
            });
        }
        return mapper.toOrder(pedidoCrudRepository.save(pedido));
    }

    @Override
    public void delete(Integer orderId) {
        pedidoCrudRepository.deleteById(orderId);
    }

    @Override
    public Optional<Order> updateStatus(Integer orderId, String state, String paymentMethod) {
        return pedidoCrudRepository.findById(orderId).map(pedido -> {
            pedido.setEstado(state);
            if (paymentMethod != null && !paymentMethod.isBlank()) {
                pedido.setMetodoPago(paymentMethod);
            }
            return mapper.toOrder(pedidoCrudRepository.save(pedido));
        });
    }
}