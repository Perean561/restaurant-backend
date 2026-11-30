package com.tecnm.merida.restaurant_backend.web.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.tecnm.merida.restaurant_backend.domain.Order;
import com.tecnm.merida.restaurant_backend.domain.OrderItem;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

public record OrderRequest(
        @JsonAlias("idMesa") Integer tableId,
        @JsonAlias("idUsuario") String userId,
        @JsonAlias("metodoPago") String paymentMethod,
        @JsonAlias("comentarios") String comments,
        @JsonAlias("detalles") List<Item> items) {

    public Order toOrder() {
        Order order = new Order();
        order.setTableId(tableId);
        order.setUserId(userId);
        order.setPaymentMethod(paymentMethod);
        order.setComments(comments);
        if (items != null) {
            order.setItems(items.stream().map(OrderRequest::toOrderItem).toList());
        }
        return order;
    }

    private static OrderItem toOrderItem(Item item) {
        if (item == null || item.dishId() == null || item.dishId() <= 0
                || item.quantity() == null || item.quantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cada detalle requiere dishId (> 0) y quantity (> 0) válidos");
        }
        OrderItem orderItem = new OrderItem();
        orderItem.setDishId(item.dishId());
        orderItem.setQuantity(item.quantity());
        orderItem.setNotes(item.notes());
        return orderItem;
    }

    public record Item(
            @JsonAlias("idPlatillo") Integer dishId,
            @JsonAlias("cantidad") Integer quantity,
            @JsonAlias("notas") String notes) {}
}