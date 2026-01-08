package com.example.EasyKartBackend.dto;

import java.util.List;
public class PlaceOrderDTO {
    private List<ProductWithQty> products;
    private String address;
    private String pincode;
    public static class ProductWithQty {
        private Long productId;
        private Integer quantity;
        // Optionally accept other fields like id, productName, price if sent from frontend
        // But only productId and quantity are required for placing order
        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }
    public List<ProductWithQty> getProducts() { return products; }
    public void setProducts(List<ProductWithQty> products) { this.products = products; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
}