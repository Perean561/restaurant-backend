package com.tecnm.merida.restaurant_backend.persistence.mapper;

import com.tecnm.merida.restaurant_backend.domain.Dish;
import com.tecnm.merida.restaurant_backend.persistence.entity.Platillo;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DishMapper {

    @Mappings({
            @Mapping(source = "idPlatillo", target = "dishId"),
            @Mapping(source = "nombre", target = "name"),
            @Mapping(source = "categoria", target = "category"),
            @Mapping(source = "precioVenta", target = "price"),
            @Mapping(source = "disponible", target = "available")
    })
    Dish toDish(Platillo platillo);
    List<Dish> toDishes(List<Platillo> platillos);

    @InheritInverseConfiguration
    Platillo toPlatillo(Dish dish);
}