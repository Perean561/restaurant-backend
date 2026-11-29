package com.tecnm.merida.restaurant_backend.persistence;

import com.tecnm.merida.restaurant_backend.domain.Dish;
import com.tecnm.merida.restaurant_backend.domain.repository.DishRepository;
import com.tecnm.merida.restaurant_backend.persistence.crud.PlatilloCrudRepository;
import com.tecnm.merida.restaurant_backend.persistence.entity.Platillo;
import com.tecnm.merida.restaurant_backend.persistence.mapper.DishMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PlatilloRepository implements DishRepository {

    private final PlatilloCrudRepository platilloCrudRepository;
    private final DishMapper mapper;

    public PlatilloRepository(PlatilloCrudRepository platilloCrudRepository, DishMapper mapper) {
        this.platilloCrudRepository = platilloCrudRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Dish> getAll() {
        return mapper.toDishes((List<Platillo>) platilloCrudRepository.findAll());
    }

    @Override
    public Optional<Dish> getDish(Integer dishId) {
        return platilloCrudRepository.findById(dishId).map(mapper::toDish);
    }

    @Override
    public List<Dish> getByCategory(String category) {
        return mapper.toDishes(platilloCrudRepository.findByCategoriaIgnoreCase(category));
    }

    @Override
    public Dish save(Dish dish) {
        Platillo platillo = mapper.toPlatillo(dish);
        return mapper.toDish(platilloCrudRepository.save(platillo));
    }

    @Override
    public void delete(Integer dishId) {
        platilloCrudRepository.deleteById(dishId);
    }
}