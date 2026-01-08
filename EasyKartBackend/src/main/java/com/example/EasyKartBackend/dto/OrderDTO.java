package com.example.EasyKartBackend.dto;

import com.example.EasyKartBackend.entity.Order;

import java.util.List;
import java.util.stream.Collectors;



public class OrderDTO {
    private Long id;
    private List<ProductSummary> products;
    private String status;
    private double totalAmount;
    private String address;
    private String pincode;
    private String placedAt;

    // Inner class for minimal product view
    public static class ProductSummary {
        public Long id;
        public String name;
        public Double price;
        public int quantity;

        public ProductSummary(Long id, String name, Double price, int quantity) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.quantity=quantity;
        }
    }

    // Convert Order Entity to DTO
    public static OrderDTO fromEntity(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.id = order.getId();
        dto.products = order.getOrderItems().stream()
                .map(product -> new ProductSummary(product.getId(), product.getProduct().getName(), product.getProduct().getPrice(), product.getQuantity()))
                .collect(Collectors.toList());
        dto.status = order.getStatus().toString(); // assuming enum
        dto.totalAmount = order.getTotalAmount();
        dto.address = order.getDeliveryAddress();
        dto.pincode = order.getPincode();
        dto.placedAt = order.getCreatedAt().toString(); // or format date as string
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public List<ProductSummary> getProducts() {
        return products;
    }

    public void setProducts(List<ProductSummary> products) {
        this.products = products;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getPlacedAt() {
        return placedAt;
    }

    public void setPlacedAt(String placedAt) {
        this.placedAt = placedAt;
    }

}