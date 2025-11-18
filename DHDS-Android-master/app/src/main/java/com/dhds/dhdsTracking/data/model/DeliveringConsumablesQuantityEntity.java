package com.dhds.dhdsTracking.data.model;

import androidx.room.Entity;

/**
 * Data class that captures user information for logged in users retrieved from LoginRepository
 */
@Entity(tableName = "deliveringConsumablesCount",primaryKeys = {"consumablesId","androidId"})
public class DeliveringConsumablesQuantityEntity {
    private int androidId;

    public int getAndroidId() {
        return androidId;
    }

    public void setAndroidId(int androidId) {
        this.androidId = androidId;
    }

    public DeliveringConsumablesQuantityEntity(int consumablesId, double quantity, int androidId ) {
        this.androidId = androidId;
        this.consumablesId = consumablesId;
        this.quantity = quantity;
    }

    private int consumablesId;
    private double quantity;


    public int getConsumablesId() {
        return consumablesId;
    }

    public void setConsumablesId(int consumablesId) {
        this.consumablesId = consumablesId;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

}