package com.dhds.dhdsTracking.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;

import static androidx.room.ForeignKey.CASCADE;

/**
 * Data class that captures user information for logged in users retrieved from LoginRepository
 */
@Entity(tableName = "machineConsumablesCount",foreignKeys = {
        @ForeignKey(entity = ActivityEntity.class,parentColumns = "androidId",childColumns = "androidId",onDelete = CASCADE)
},primaryKeys = {"androidId","machineConsumablesId"})
public class MachineConsumablesQuantityEntity {
    private int androidId;
    private int machineConsumablesId;
    private double quantity;
    @Ignore
    public MachineConsumablesQuantityEntity() {
    }

    public int getAndroidId() {
        return androidId;
    }

    public void setAndroidId(int androidId) {
        this.androidId = androidId;
    }

    public int getMachineConsumablesId() {
        return machineConsumablesId;
    }

    public void setMachineConsumablesId(int machineConsumablesId) {
        this.machineConsumablesId = machineConsumablesId;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public MachineConsumablesQuantityEntity(int androidId, int machineConsumablesId, double quantity) {
        this.androidId = androidId;
        this.machineConsumablesId = machineConsumablesId;
        this.quantity = quantity;
    }
}