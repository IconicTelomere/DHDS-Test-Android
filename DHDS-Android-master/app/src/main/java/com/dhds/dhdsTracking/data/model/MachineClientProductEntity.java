package com.dhds.dhdsTracking.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;

import static androidx.room.ForeignKey.CASCADE;

/**
 * Data class that captures user information for logged in users retrieved from LoginRepository
 */
@Entity(tableName = "machineClientProduct",foreignKeys = {
        @ForeignKey(entity = MachineEntity.class,parentColumns = "id",childColumns = "machineId",onDelete = CASCADE)
},primaryKeys = {"machineId","clientId","productId"}
)

public class MachineClientProductEntity {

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

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public MachineClientProductEntity(int machineId, int clientId, int productId) {
        this.machineId = machineId;
        this.clientId = clientId;
        this.productId = productId;
    }

    private int machineId;
    private int clientId;
    private int productId;

}