package com.example.enterprise02;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.util.Locale;

public class PurchaseRequestItem {
    private int id;
    private String name;
    private final int quantity;
    private final double price;
    private int requestId;

    public PurchaseRequestItem(String name, int quantity, double price) {
        this.name = name;
        this.quantity = quantity;
        this.price = price;
        this.id = -1;
        this.requestId = -1;
    }

    public PurchaseRequestItem(int id, String name, int quantity, double price, int requestId) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
        this.requestId = requestId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }

    public int getRequestId() { return requestId; }
    public void setRequestId(int requestId) { this.requestId = requestId; }

    public double getTotalPrice() { return quantity * price; }
    public String getProductName() { return name; }

    @NonNull
    @Override
    public String toString() {
        return "PurchaseRequestItem{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", quantity=" + quantity +
                ", price=" + String.format(Locale.US, "%.2f", price) +
                ", totalPrice=" + String.format(Locale.US, "%.2f", getTotalPrice()) +
                ", requestId=" + requestId +
                '}';
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        PurchaseRequestItem that = (PurchaseRequestItem) obj;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}