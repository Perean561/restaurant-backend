package com.tecnm.merida.restaurant_backend.persistence.mapper;

import com.tecnm.merida.restaurant_backend.domain.DiningTable;
import com.tecnm.merida.restaurant_backend.persistence.entity.Mesa;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TableMapper {

    @Mappings({
            @Mapping(source = "idMesa", target = "tableId"),
            @Mapping(source = "numeroMesa", target = "tableNumber"),
            @Mapping(source = "capacidad", target = "capacity"),
            @Mapping(source = "ubicacion", target = "location"),
            @Mapping(source = "disponible", target = "available")
    })
    DiningTable toDiningTable(Mesa mesa);
    List<DiningTable> toDiningTables(List<Mesa> mesas);

    @InheritInverseConfiguration
    @Mapping(target = "pedidos", ignore = true)
    Mesa toMesa(DiningTable diningTable);
}