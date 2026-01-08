package com.example.EasyKartBackend.dto;

public class UserDTO {
    private String username;
    private String email;
    private String address;
    private String pincode;
    public UserDTO() {}
    public UserDTO(String username, String email, String address, String pincode) {
        this.username = username;
        this.email = email;
        this.address = address;
        this.pincode = pincode;
    }
    // Getters and setters
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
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
}