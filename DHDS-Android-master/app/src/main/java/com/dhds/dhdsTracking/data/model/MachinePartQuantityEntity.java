package com.dhds.dhdsTracking.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;

import static androidx.room.ForeignKey.CASCADE;

/**
 * Data class that captures user information for logged in users retrieved from LoginRepository
 */
@Entity(tableName = "machinePartCount",foreignKeys = {
        @ForeignKey(entity = ActivityEntity.class,parentColumns = "androidId",childColumns = "androidId",onDelete = CASCADE)
},primaryKeys = {"androidId","machinePartId"})
public class MachinePartQuantityEntity {
    private int androidId;
    private int machinePartId;
    private double quantity;
    @Ignore
    public MachinePartQuantityEntity() {
    }

    public int getAndroidId() {
        return androidId;
    }

    public void setAndroidId(int androidId) {
        this.androidId = androidId;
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

    public MachinePartQuantityEntity(int androidId, int machinePartId, double quantity) {
        this.androidId = androidId;
        this.machinePartId = machinePartId;
        this.quantity = quantity;
    }
}