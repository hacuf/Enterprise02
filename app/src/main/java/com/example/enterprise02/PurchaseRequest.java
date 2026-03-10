package com.example.enterprise02;

import java.util.List;

public class PurchaseRequest {
    private int id;
    private final int supplierId;
    private final String supplierName;
    private final List<PurchaseRequestItem> items;
    private final String comment;
    private String status;
    private long createdAt;

    public static final String STATUS_CREATED = "Создана";
    public static final String STATUS_IN_PROGRESS = "В работе";
    public static final String STATUS_COMPLETED = "Завершена";
    public static final String STATUS_CANCELLED = "Отменена";

    // Новая заявка
    public PurchaseRequest(int supplierId, List<PurchaseRequestItem> items, String comment) {
        this.supplierId = supplierId;
        this.supplierName = null;
        this.items = items;
        this.comment = comment;
        this.status = STATUS_CREATED;
        this.createdAt = System.currentTimeMillis();
    }

    // Загрузка из БД
    public PurchaseRequest(int supplierId, String supplierName, List<PurchaseRequestItem> items, String comment) {
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.items = items;
        this.comment = comment;
        this.status = STATUS_CREATED;
        this.createdAt = System.currentTimeMillis();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getSupplierId() { return supplierId; }

    public String getSupplierName() { return supplierName; }

    public List<PurchaseRequestItem> getItems() { return items; }

    public String getComment() { return comment; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}