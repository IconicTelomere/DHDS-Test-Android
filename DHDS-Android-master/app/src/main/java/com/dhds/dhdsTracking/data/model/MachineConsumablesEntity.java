package com.dhds.dhdsTracking.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import static androidx.room.ForeignKey.CASCADE;

/**
 * Data class that captures user information for logged in users retrieved from LoginRepository
 */
@Entity(tableName = "machineConsumable",foreignKeys = {
        @ForeignKey(entity = MachineEntity.class,parentColumns = "id",childColumns = "machineId",onDelete = CASCADE)
},primaryKeys = {"machineId","consumableId"})
public class MachineConsumablesEntity {
    private int machineId;
    private int consumableId;
    private String name;
    private String unit;
    @Ignore
    public MachineConsumablesEntity() {
    }

    public int getMachineId() {
        return machineId;
    }

    public void setMachineId(int machineId) {
        this.machineId = machineId;
    }

    public int getConsumableId() {
        return consumableId;
    }

    public void setConsumableId(int consumableId) {
        this.consumableId = consumableId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public MachineConsumablesEntity(int machineId, int consumableId, String name, String unit) {
        this.machineId = machineId;
        this.consumableId = consumableId;
        this.name = name;
        this.unit = unit;
    }
}