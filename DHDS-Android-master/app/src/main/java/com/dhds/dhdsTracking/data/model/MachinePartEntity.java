package com.dhds.dhdsTracking.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import static androidx.room.ForeignKey.CASCADE;

/**
 * Data class that captures user information for logged in users retrieved from LoginRepository
 */
@Entity(tableName = "machinePart",foreignKeys = {
        @ForeignKey(entity = MachineEntity.class,parentColumns = "id",childColumns = "machineId",onDelete = CASCADE)
},primaryKeys = {"machineId","machinePartId"})
public class MachinePartEntity {
    private int machineId;
    private int machinePartId;
    private String name;
    private String unit;
    @Ignore
    public MachinePartEntity() {
    }

    public MachinePartEntity(int machineId, int machinePartId, String name, String unit) {
        this.machineId = machineId;
        this.machinePartId = machinePartId;
        this.name = name;
        this.unit = unit;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public int getMachineId() {
        return machineId;
    }

    public void setMachineId(int machineId) {
        this.machineId = machineId;
    }

    public int getMachinePartId() {
        return machinePartId;
    }

    public void setMachinePartId(int machinePartId) {
        this.machinePartId = machinePartId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}