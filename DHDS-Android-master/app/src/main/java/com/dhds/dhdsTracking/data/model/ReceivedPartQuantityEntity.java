package com.dhds.dhdsTracking.data.model;

import androidx.room.Entity;
import androidx.room.Ignore;

/**
 * Data class that captures user information for logged in users retrieved from LoginRepository
 */
@Entity(tableName = "receivedPartCount",primaryKeys = {"partId","androidId"})
public class ReceivedPartQuantityEntity {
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

    public ReceivedPartQuantityEntity(int partId, double quantity, int androidId) {
        this.partId = partId;
        this.quantity = quantity;
        this.androidId = androidId;
    }

    @Ignore
    public ReceivedPartQuantityEntity() {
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