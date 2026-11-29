package com.tecnm.merida.restaurant_backend.persistence.mapper;

import com.tecnm.merida.restaurant_backend.domain.Order;
import com.tecnm.merida.restaurant_backend.persistence.entity.Pedido;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

@Mapper(componentModel = "spring", uses = {OrderItemMapper.class})
public interface OrderMapper {

    @Mappings({
            @Mapping(source = "idPedido", target = "orderId"),
            @Mapping(source = "idMesa", target = "tableId"),
            @Mapping(source = "idUsuario", target = "userId"),
            @Mapping(source = "fecha", target = "date"),
            @Mapping(source = "metodoPago", target = "paymentMethod"),
            @Mapping(source = "comentarios", target = "comments"),
            @Mapping(source = "estado", target = "state"),
            @Mapping(source = "total", target = "total"),
            @Mapping(source = "detalles", target = "items")
    })
    Order toOrder(Pedido pedido);
    List<Order> toOrders(List<Pedido> pedidos);

    @InheritInverseConfiguration
    @Mappings({
            @Mapping(target = "mesa", ignore = true),
            @Mapping(target = "usuario", ignore = true)
    })
    Pedido toPedido(Order order);
}