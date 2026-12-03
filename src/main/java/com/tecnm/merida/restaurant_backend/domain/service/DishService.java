package com.tecnm.merida.restaurant_backend.domain.service;

import com.tecnm.merida.restaurant_backend.domain.Dish;
import com.tecnm.merida.restaurant_backend.domain.repository.DishRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class DishService {

    private final DishRepository dishRepository;

    public DishService(DishRepository dishRepository) {
        this.dishRepository = dishRepository;
    }

    public List<Dish> getAll() {
        return dishRepository.getAll();
    }

    public Optional<Dish> getDish(Integer dishId) {
        return dishRepository.getDish(dishId);
    }

    public List<Dish> getByCategory(String category) {
        return dishRepository.getByCategory(category);
    }

    public Dish save(Dish dish) {
        if (dish.getName() == null || dish.getName().isBlank()
                || dish.getCategory() == null || dish.getCategory().isBlank()
                || dish.getPrice() == null || dish.getPrice() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre, categoría y precio válido (> 0) son obligatorios");
        }
        dish.setDishId(null);
        if (dish.getAvailable() == null) {
            dish.setAvailable(true);
        }
        return dishRepository.save(dish);
    }

    public Dish update(Integer dishId, Dish dish) {
        Dish existing = dishRepository.getDish(dishId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Platillo no encontrado con ID: " + dishId));

        if (dish.getName() == null || dish.getName().isBlank()
                || dish.getCategory() == null || dish.getCategory().isBlank()
                || dish.getPrice() == null || dish.getPrice() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre, categoría y precio válido (> 0) son obligatorios");
        }

        existing.setName(dish.getName());
        existing.setCategory(dish.getCategory());
        existing.setPrice(dish.getPrice());
        existing.setAvailable(dish.getAvailable() != null ? dish.getAvailable() : existing.getAvailable());
        if (dish.getImageUrl() != null) {
            existing.setImageUrl(dish.getImageUrl());
        }
        return dishRepository.save(existing);
    }

    public boolean delete(Integer dishId) {
        return getDish(dishId).map(d -> {
            dishRepository.delete(dishId);
            return true;
        }).orElse(false);
    }
}