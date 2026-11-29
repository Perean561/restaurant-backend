package com.tecnm.merida.restaurant_backend.domain;

import java.time.LocalDateTime;
import java.util.List;

public class Order {
    private Integer orderId;
    private Integer tableId;
    private String userId;
    private LocalDateTime date;
    private String paymentMethod;
    private String comments;
    private String state;
    private Double total;
    private List<OrderItem> items;

    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }

    public Integer getTableId() { return tableId; }
    public void setTableId(Integer tableId) { this.tableId = tableId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
}