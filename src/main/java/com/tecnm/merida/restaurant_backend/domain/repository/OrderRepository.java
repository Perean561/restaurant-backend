package com.tecnm.merida.restaurant_backend.domain.repository;

import com.tecnm.merida.restaurant_backend.domain.Order;
import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    List<Order> getAll();
    Optional<Order> getOrder(Integer orderId);
    List<Order> getByTableId(Integer tableId);
    Order save(Order order);
    void delete(Integer orderId);
    Optional<Order> updateStatus(Integer orderId, String state, String paymentMethod);
}