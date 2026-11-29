package com.tecnm.merida.restaurant_backend.domain.repository;

import com.tecnm.merida.restaurant_backend.domain.Dish;
import java.util.List;
import java.util.Optional;

public interface DishRepository {
    List<Dish> getAll();
    Optional<Dish> getDish(Integer dishId);
    List<Dish> getByCategory(String category);
    Dish save(Dish dish);
    void delete(Integer dishId);
}