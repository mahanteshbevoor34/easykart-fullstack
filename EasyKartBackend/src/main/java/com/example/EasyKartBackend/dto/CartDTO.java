package com.example.EasyKartBackend.dto;

import java.util.List;

public class CartDTO {
    private List<CartItemDTO> items;

    public CartDTO(List<CartItemDTO> items) {
        this.items = items;
    }

    public List<CartItemDTO> getItems() {
        return items;
    }

    public void setItems(List<CartItemDTO> items) {
        this.items = items;
    }
}