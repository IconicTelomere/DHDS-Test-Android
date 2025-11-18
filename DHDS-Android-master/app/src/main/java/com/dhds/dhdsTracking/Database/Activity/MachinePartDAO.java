package com.dhds.dhdsTracking.Database.Activity;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.dhds.dhdsTracking.data.ViewModel.ActivityViewModel;
import com.dhds.dhdsTracking.data.model.DeliveringConsumablesQuantityEntity;
import com.dhds.dhdsTracking.data.model.DeliveringMachinePartQuantityEntity;
import com.dhds.dhdsTracking.data.model.DeliveringPartQuantityEntity;
import com.dhds.dhdsTracking.data.model.MachinePartEntity;
import com.dhds.dhdsTracking.data.model.MachinePartQuantityEntity;
import com.dhds.dhdsTracking.data.model.ReceivedConsumablesQuantityEntity;
import com.dhds.dhdsTracking.data.model.ReceivedMachinePartQuantityEntity;

import java.util.List;

@Dao
public interface MachinePartDAO {
//This application will use DAO to talk with the com.example.myapplication.Database based on Objects

    @Insert
    void insert(MachinePartEntity machinePart);
    @Insert
    void insert(DeliveringMachinePartQuantityEntity machinePartQuantityEntity);
    @Insert
    void insert(DeliveringConsumablesQuantityEntity consumablesQuantityEntity);
    @Insert
    void insert(DeliveringPartQuantityEntity partQuantityEntity);

    @Query("SELECT * FROM machinePart where machineId=:machineId")
    LiveData<List<MachinePartEntity>> getAllMachineParts(int machineId);

    @Query("SELECT * FROM machinePart where machineId=:machineId")
    List<MachinePartEntity> getAllMachinePartsWithoutLiveData(int machineId);

    @Query("select machinePartId as itemId,name as itemName,unit as unitName,1 as itemType from machinePart where machineId=:machineId \n" +
            "UNION\n" +
            "select consumableId as itemId,name as itemName,unit as unitName,2 as itemType from machineConsumable where machineId=:machineId")
    LiveData<List<ActivityViewModel.MachinePartsAndConsumables>>getMachinePartConsumableLiveData(int machineId);

    @Query("select machinePartId as itemId,name as itemName,unit as unitName,1 as itemType from machinePart where machineId=:machineId ")
    LiveData<List<ActivityViewModel.MachinePartsAndConsumables>> getMachinePartForMachine(int machineId);

    @Query("select consumableId as itemId,name as itemName,unit as unitName,2 as itemType from machineConsumable where machineId=:machineId")
    LiveData<List<ActivityViewModel.MachinePartsAndConsumables>> getConsumablesForMachine(int machineId);

    @Insert
    void insert(MachinePartQuantityEntity machinePartQuantityEntity);

    @Insert
    void insert(ReceivedMachinePartQuantityEntity machinePartQuantityEntity);


    @Query("DELETE FROM machinePart")
    void truncateTable();

    @Query("Select * from receivedMachinePartCount where androidId =:activityId")
    List<ReceivedMachinePartQuantityEntity> getAllReceivedMachinePartForActivity(int activityId);

    @Query("Select * from deliveringMachinePartCount where androidId =:activityId")
    List<DeliveringMachinePartQuantityEntity> getAllDeliveredMachinePartForActivity(int activityId);
    @Query("Select * from deliveringConsumablesCount where androidId =:activityId")
    List<DeliveringConsumablesQuantityEntity> getAllDeliveredConsumablesForActivity(int activityId);
    @Query("Select * from deliveringPartCount where androidId =:activityId")
    List<DeliveringPartQuantityEntity> getAllDeliveredPartForActivity(int activityId);

    @Query("Delete from receivedMachinePartCount where androidId =:activityId")
    void DeleteReceivedMachinePartQuantityForActivity(int activityId);

    @Query("Delete from machinePartCount where androidId =:activityId")
    void DeleteMachinePartCount(int activityId);

}
