package com.tecnm.merida.restaurant_backend.domain;

public class OrderItem {
    private Integer dishId;
    private Integer quantity;
    private Double subtotal;
    private String notes;

    public Integer getDishId() { return dishId; }
    public void setDishId(Integer dishId) { this.dishId = dishId; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Double getSubtotal() { return subtotal; }
    public void setSubtotal(Double subtotal) { this.subtotal = subtotal; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}