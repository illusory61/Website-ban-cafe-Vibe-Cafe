package com.vibecafe.model;

import java.io.Serializable;
import java.sql.Timestamp;

public class Role implements Serializable {

    private int id;
    private String name;
    private String description;
    private Timestamp createdAt;

    // Constructor mặc định
    public Role() {
    }

    // Constructor đầy đủ
    public Role(int id, String name, String description,
            Timestamp createdAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.createdAt = createdAt;
    }

    // Constructor cơ bản
    public Role(int id, String name) {
        this.id = id;
        this.name = name;
    }

    // Getter và Setter
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Role{"
                + "id=" + id
                + ", name='" + name + '\''
                + ", description='" + description + '\''
                + ", createdAt=" + createdAt
                + '}';
    }
}
