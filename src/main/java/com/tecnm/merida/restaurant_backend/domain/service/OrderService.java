package com.tecnm.merida.restaurant_backend.domain.service;

import com.tecnm.merida.restaurant_backend.domain.DiningTable;
import com.tecnm.merida.restaurant_backend.domain.Dish;
import com.tecnm.merida.restaurant_backend.domain.Order;
import com.tecnm.merida.restaurant_backend.domain.OrderItem;
import com.tecnm.merida.restaurant_backend.domain.repository.DishRepository;
import com.tecnm.merida.restaurant_backend.domain.repository.OrderRepository;
import com.tecnm.merida.restaurant_backend.domain.repository.TableRepository;
import com.tecnm.merida.restaurant_backend.persistence.crud.UsuarioCrudRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final TableRepository tableRepository;
    private final DishRepository dishRepository;
    private final UsuarioCrudRepository usuarioCrudRepository;

    public OrderService(OrderRepository orderRepository,
                        TableRepository tableRepository,
                        DishRepository dishRepository,
                        UsuarioCrudRepository usuarioCrudRepository) {
        this.orderRepository = orderRepository;
        this.tableRepository = tableRepository;
        this.dishRepository = dishRepository;
        this.usuarioCrudRepository = usuarioCrudRepository;
    }

    public List<Order> getAll() {
        return orderRepository.getAll();
    }

    public Optional<Order> getOrder(Integer orderId) {
        return orderRepository.getOrder(orderId);
    }

    public List<Order> getByTableId(Integer tableId) {
        return orderRepository.getByTableId(tableId);
    }

    @Transactional
    public Order save(Order order) {
        if (order.getTableId() == null || order.getUserId() == null || order.getUserId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tableId y userId son obligatorios");
        }
        if (order.getItems() == null || order.getItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El pedido debe contener al menos un platillo en items");
        }

        DiningTable table = tableRepository.getTable(order.getTableId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mesa no encontrada con ID: " + order.getTableId()));

        if (!usuarioCrudRepository.existsById(order.getUserId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado con ID: " + order.getUserId());
        }

        Set<Integer> seenDishes = new HashSet<>();
        double calculatedTotal = 0.0;

        for (OrderItem item : order.getItems()) {
            if (!seenDishes.add(item.getDishId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Platillo duplicado en el mismo pedido: " + item.getDishId());
            }
            Dish dish = dishRepository.getDish(item.getDishId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Platillo no encontrado con ID: " + item.getDishId()));

            if (Boolean.FALSE.equals(dish.getAvailable())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El platillo '" + dish.getName() + "' no está disponible");
            }

            double itemSubtotal = dish.getPrice() * item.getQuantity();
            item.setSubtotal(itemSubtotal);
            calculatedTotal += itemSubtotal;
        }

        order.setOrderId(null);
        order.setDate(LocalDateTime.now());
        order.setState(order.getState() != null && !order.getState().isBlank() ? order.getState() : "ABIERTO");
        order.setTotal(calculatedTotal);

        table.setAvailable(false);
        tableRepository.save(table);

        return orderRepository.save(order);
    }

    @Transactional
    public Order updateStatus(Integer orderId, String newState, String paymentMethod) {
        Order existing = orderRepository.getOrder(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado con ID: " + orderId));

        if (newState == null || newState.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El estado del pedido es obligatorio");
        }

        existing.setState(newState);
        if (paymentMethod != null && !paymentMethod.isBlank()) {
            existing.setPaymentMethod(paymentMethod);
        }

        if ("PAGADO".equalsIgnoreCase(newState) || "CANCELADO".equalsIgnoreCase(newState)) {
            tableRepository.getTable(existing.getTableId()).ifPresent(table -> {
                table.setAvailable(true);
                tableRepository.save(table);
            });
        }

        return orderRepository.save(existing);
    }

    public boolean delete(Integer orderId) {
        return getOrder(orderId).map(o -> {
            orderRepository.delete(orderId);
            return true;
        }).orElse(false);
    }
}