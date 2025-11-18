package com.dhds.dhdsTracking.data.model;

import androidx.room.Entity;
import androidx.room.Ignore;

/**
 * Data class that captures user information for logged in users retrieved from LoginRepository
 */
@Entity(tableName = "deliveringPartCount",primaryKeys = {"partId","androidId"})
public class DeliveringPartQuantityEntity {
    private int partId;
    private double quantity;
    private int androidId;

    public int getPartId() {
        return partId;
    }

    public void setPartId(int partId) {
        this.partId = partId;
    }

    public int getAndroidId() {
        return androidId;
    }

    public void setAndroidId(int androidId) {
        this.androidId = androidId;
    }

    public DeliveringPartQuantityEntity(int partId, double quantity, int androidId) {
        this.partId = partId;
        this.quantity = quantity;
        this.androidId = androidId;
    }

    @Ignore
    public DeliveringPartQuantityEntity() {
    }


    public int getMachinePartId() {
        return partId;
    }

    public void setMachinePartId(int partId) {
        this.partId = partId;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

}