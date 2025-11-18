package com.dhds.dhdsTracking.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;

import static androidx.room.ForeignKey.CASCADE;

/**
 * Data class that captures user information for logged in users retrieved from LoginRepository
 */
@Entity(tableName = "receivedMachinePartCount",primaryKeys = {"machinePartId","androidId"})
public class ReceivedMachinePartQuantityEntity {
    private int machinePartId;
    private double quantity;
    private int androidId;

    public int getAndroidId() {
        return androidId;
    }

    public void setAndroidId(int androidId) {
        this.androidId = androidId;
    }

    public ReceivedMachinePartQuantityEntity(int machinePartId, double quantity, int androidId) {
        this.machinePartId = machinePartId;
        this.quantity = quantity;
        this.androidId = androidId;
    }

    @Ignore
    public ReceivedMachinePartQuantityEntity() {
    }


    public int getMachinePartId() {
        return machinePartId;
    }

    public void setMachinePartId(int machinePartId) {
        this.machinePartId = machinePartId;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

}