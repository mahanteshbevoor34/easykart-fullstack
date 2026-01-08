package com.example.EasyKartBackend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    @NotBlank(message = "Username required")
    @Size(min = 3, max = 30)
    private String username;
    @Column(nullable = false)
    @NotBlank(message = "Password Required")
    @Size(min = 6, max = 20)
    private String password;
    @Column(unique = true)
    @Email(message = "Invalid Email Format")
    private String email;
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles;
    private String address;
    //@Pattern(regexp = "\\d{6}", message = "Pincode must be 6 digits")
    private String pincode;
    private Boolean sellerApproved = false;
    private Boolean sellerRequested = false;
    private Boolean deliveryRequested = false;
    private Boolean deliveryBoy = false;
    // Orders placed as customer
    @OneToMany(mappedBy = "user")
    @JsonIgnore
    private List<Order> orders;
    // Orders delivered as delivery boy
    @OneToMany(mappedBy = "deliveryBoy")
    @JsonIgnore
    private List<Order> deliveredOrders;



    public Boolean getDeliveryRequested() {
        return deliveryRequested;
    }

    public void setDeliveryRequested(Boolean deliveryRequested) {
        this.deliveryRequested = deliveryRequested;
    }

    public Boolean getSellerRequested() {
        return sellerRequested;
    }

    public void setSellerRequested(Boolean sellerRequested) {
        this.sellerRequested = sellerRequested;
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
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

    public Boolean getSellerApproved() {
        return sellerApproved;
    }

    public void setSellerApproved(Boolean sellerApproved) {
        this.sellerApproved = sellerApproved;
    }

    public Boolean getDeliveryBoy() {
        return deliveryBoy;
    }

    public void setDeliveryBoy(Boolean deliveryBoy) {
        this.deliveryBoy = deliveryBoy;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }

    public List<Order> getDeliveredOrders() {
        return deliveredOrders;
    }

    public void setDeliveredOrders(List<Order> deliveredOrders) {
        this.deliveredOrders = deliveredOrders;
    }

}