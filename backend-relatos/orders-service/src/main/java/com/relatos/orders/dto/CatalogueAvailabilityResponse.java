package com.relatos.orders.dto;

import java.math.BigDecimal;

public class CatalogueAvailabilityResponse {
    private Long id;
    private String title;
    private boolean exists;
    private boolean visible;
    private boolean enoughStock;
    private boolean priceValid;
    private Integer availableStock;
    private BigDecimal price;
    private String message;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public boolean isExists() {
        return exists;
    }

    public void setExists(boolean exists) {
        this.exists = exists;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public boolean isEnoughStock() {
        return enoughStock;
    }

    public void setEnoughStock(boolean enoughStock) {
        this.enoughStock = enoughStock;
    }

    public boolean isPriceValid() {
        return priceValid;
    }

    public void setPriceValid(boolean priceValid) {
        this.priceValid = priceValid;
    }

    public Integer getAvailableStock() {
        return availableStock;
    }

    public void setAvailableStock(Integer availableStock) {
        this.availableStock = availableStock;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
