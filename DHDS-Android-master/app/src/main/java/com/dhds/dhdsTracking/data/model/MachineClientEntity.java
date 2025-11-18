package com.dhds.dhdsTracking.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;

import static androidx.room.ForeignKey.CASCADE;

/**
 * Data class that captures user information for logged in users retrieved from LoginRepository
 */
@Entity(tableName = "machineClient",foreignKeys = {
        @ForeignKey(entity = MachineEntity.class,parentColumns = "id",childColumns = "machineId",onDelete = CASCADE)
},primaryKeys = {"machineId","clientId"}
)

public class MachineClientEntity {
    public MachineClientEntity(int machineId, int clientId) {
        this.machineId = machineId;
        this.clientId = clientId;
    }

    private int machineId;
    private int clientId;

    public int getMachineId() {
        return machineId;
    }

    public void setMachineId(int machineId) {
        this.machineId = machineId;
    }

    public int getClientId() {
        return clientId;
    }

    public void setClientId(int clientId) {
        this.clientId = clientId;
    }

    @Ignore
    public MachineClientEntity() {
    }
}