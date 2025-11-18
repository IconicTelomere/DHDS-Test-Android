package com.dhds.dhdsTracking.data.model;

import androidx.room.Entity;
import androidx.room.Ignore;

/**
 * Data class that captures user information for logged in users retrieved from LoginRepository
 */
@Entity(tableName = "receivedConsumablesCount",primaryKeys = {"consumablesId","androidId"})
public class ReceivedConsumablesQuantityEntity {
    private int androidId;

    public int getAndroidId() {
        return androidId;
    }

    public void setAndroidId(int androidId) {
        this.androidId = androidId;
    }

    public ReceivedConsumablesQuantityEntity(int consumablesId, double quantity,int androidId ) {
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