package com.example.enterprise02;

public class Counterparty {
    private int id;
    private String name, phone, email, address;

    public Counterparty(int id, String name, String phone, String email, String address) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    @SuppressWarnings("unused")
    public void setPhone(String phone) { this.phone = phone; }
    @SuppressWarnings("unused")
    public void setEmail(String email) { this.email = email; }
    @SuppressWarnings("unused")
    public void setAddress(String address) { this.address = address; }
}