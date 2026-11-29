package com.tecnm.merida.restaurant_backend.persistence.mapper;

import com.tecnm.merida.restaurant_backend.domain.OrderItem;
import com.tecnm.merida.restaurant_backend.persistence.entity.DetallePedido;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {

    @Mappings({
            @Mapping(source = "id.idPlatillo", target = "dishId"),
            @Mapping(source = "cantidad", target = "quantity"),
            @Mapping(source = "subtotal", target = "subtotal"),
            @Mapping(source = "notas", target = "notes")
    })
    OrderItem toOrderItem(DetallePedido detalle);

    @InheritInverseConfiguration
    @Mappings({
            @Mapping(target = "id.idPedido", ignore = true),
            @Mapping(target = "pedido", ignore = true),
            @Mapping(target = "platillo", ignore = true)
    })
    DetallePedido toDetallePedido(OrderItem item);
}