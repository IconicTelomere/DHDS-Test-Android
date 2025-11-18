package com.dhds.dhdsTracking.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

import static androidx.room.ForeignKey.CASCADE;

/**
 * Data class that captures user information for logged in users retrieved from LoginRepository
 */
@Entity(tableName = "machineTaskClient",foreignKeys = {
        @ForeignKey(entity = MachineEntity.class,parentColumns = "id",childColumns = "machineId",onDelete = CASCADE)
},primaryKeys = {"machineId","taskId","clientId"}
)

public class MachineTaskClientEntity {
    public MachineTaskClientEntity(int machineId, int taskId, Integer clientId) {
        this.machineId = machineId;
        this.taskId = taskId;
        this.clientId = clientId;
    }
    private int machineId;
    private int taskId;
    private int clientId;

    public int getMachineId() {
        return machineId;
    }

    public void setMachineId(int machineId) {
        this.machineId = machineId;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public int getClientId() {
        return clientId;
    }

    public void setClientId(Integer clientId) {
        this.clientId = clientId;
    }

}