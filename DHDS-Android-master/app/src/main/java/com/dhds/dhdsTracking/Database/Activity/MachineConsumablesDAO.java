package com.dhds.dhdsTracking.Database.Activity;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.dhds.dhdsTracking.data.model.MachineConsumablesEntity;
import com.dhds.dhdsTracking.data.model.MachineConsumablesQuantityEntity;
import com.dhds.dhdsTracking.data.model.MachinePartEntity;
import com.dhds.dhdsTracking.data.model.ReceivedConsumablesQuantityEntity;
import com.dhds.dhdsTracking.data.model.ReceivedProductQuantityEntity;

import java.util.List;

@Dao
public interface MachineConsumablesDAO {
//This application will use DAO to talk with the com.example.myapplication.Database based on Objects

    @Insert
    void insert(MachineConsumablesEntity machineConsumable);
    @Query("SELECT * FROM machineConsumable where machineId=:machineId")
    List<MachineConsumablesEntity> getAllMachineConsumablesWithoutLiveData(int machineId);

    @Insert
    void insert(MachineConsumablesQuantityEntity machineConsumablesQuantityEntity);

    @Query("DELETE FROM machinePart")
    void truncateTable();
    @Insert
    void insert(ReceivedConsumablesQuantityEntity receivedConsumablesQuantityEntity);

    @Query("Select * from receivedConsumablesCount where androidId =:activityId")
    List<ReceivedConsumablesQuantityEntity> getAllReceivedConsumablesForActivity(int activityId);

    @Query("Delete from receivedConsumablesCount where androidId =:activityId")
    void DeleteReceivedConsumablesQuantityForActivity(int activityId);

    @Query("Delete from machineConsumablesCount where androidId=:activityId")
    void DeleteMachineConsumablesCount(int activityId);
    @Insert
    void insert(ReceivedProductQuantityEntity receivedProductQuantityEntity);
}
