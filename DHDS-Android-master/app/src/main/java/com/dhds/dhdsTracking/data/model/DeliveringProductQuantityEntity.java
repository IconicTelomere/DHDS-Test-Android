package com.dhds.dhdsTracking.data.model;

import androidx.room.Entity;
import androidx.room.Ignore;

/**
 * Data class that captures user information for logged in users retrieved from LoginRepository
 */
@Entity(tableName = "deliveringProductCount",primaryKeys = {"productId","androidId"})
public class DeliveringProductQuantityEntity {
    private int productId;
    private double quantity;
    private int androidId;

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getAndroidId() {
        return androidId;
    }

    public void setAndroidId(int androidId) {
        this.androidId = androidId;
    }

    public DeliveringProductQuantityEntity(int productId, double quantity, int androidId) {
        this.productId = productId;
        this.quantity = quantity;
        this.androidId = androidId;
    }

    @Ignore
    public DeliveringProductQuantityEntity() {
    }

    public int getMachineProductId() {
        return productId;
    }

    public void setMachineProductId(int productId) {
        this.productId = productId;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

}