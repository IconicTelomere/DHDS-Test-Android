package com.dhds.dhdsTracking.data.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * Data class that captures user information for logged in users retrieved from LoginRepository
 */
@Entity(tableName = "product")
public class ProductEntity {
    @PrimaryKey
    private int id;
    private String name;
    private String unit;
    @Ignore
    public ProductEntity() {
    }

    public ProductEntity(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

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
}