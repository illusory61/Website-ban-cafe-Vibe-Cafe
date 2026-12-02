/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.vibecafe.model;

import java.io.Serializable;
import java.sql.Timestamp;

public class ProductImage implements Serializable {

    private int id;
    private int productId;
    private String imageUrl;
    private boolean primary;
    private int sortOrder;
    private Timestamp createdAt;

    public ProductImage() {
    }

    public ProductImage(int id, int productId, String imageUrl,
            boolean primary, int sortOrder,
            Timestamp createdAt) {
        this.id = id;
        this.productId = productId;
        this.imageUrl = imageUrl;
        this.primary = primary;
        this.sortOrder = sortOrder;
        this.createdAt = createdAt;
    }

    public ProductImage(int productId, String imageUrl,
            boolean primary, int sortOrder) {
        this.productId = productId;
        this.imageUrl = imageUrl;
        this.primary = primary;
        this.sortOrder = sortOrder;
    }

    // ID
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    // Product ID
    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    // Image URL
    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    // Primary image
    public boolean isPrimary() {
        return primary;
    }

    public void setPrimary(boolean primary) {
        this.primary = primary;
    }

    // Sort order
    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    // Created at
    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
