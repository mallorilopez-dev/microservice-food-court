package co.com.pragma.domain.model;

import java.time.LocalDateTime;
import java.util.List;

public class OrderModel {
    private Long id;
    private Long customerId;
    private Long restaurantId;
    private Long chefId;
    private LocalDateTime date;
    private OrderStatus status;
    private List<OrderItemModel> items;
    private String securityPin;

    public OrderModel() {
    }

    public OrderModel(Long id, Long customerId, Long restaurantId, Long chefId, LocalDateTime date, OrderStatus status, List<OrderItemModel> items, String securityPin) {
        this.id = id;
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.chefId = chefId;
        this.date = date;
        this.status = status;
        this.items = items;
        this.securityPin = securityPin;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public Long getChefId() {
        return chefId;
    }

    public void setChefId(Long chefId) {
        this.chefId = chefId;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public List<OrderItemModel> getItems() {
        return items;
    }

    public void setItems(List<OrderItemModel> items) {
        this.items = items;
    }

    public String getSecurityPin() {return securityPin;}

    public void setSecurityPin(String securityPin) {this.securityPin = securityPin;}
}

