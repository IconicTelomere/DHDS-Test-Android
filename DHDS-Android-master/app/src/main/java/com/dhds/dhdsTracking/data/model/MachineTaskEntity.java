package com.dhds.dhdsTracking.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

import static androidx.room.ForeignKey.CASCADE;

/**
 * Data class that captures user information for logged in users retrieved from LoginRepository
 */
@Entity(tableName = "machineTaskEntity",foreignKeys = {
        @ForeignKey(entity = MachineEntity.class,parentColumns = "id",childColumns = "machineId",onDelete = CASCADE)
},primaryKeys = {"machineId","taskId"})

public class MachineTaskEntity {
    public MachineTaskEntity(int machineId, int taskId) {
        this.machineId = machineId;
        this.taskId = taskId;
    }

    private int machineId;
    private int taskId;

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

}