package com.dhds.dhdsTracking.Database.Activity;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.dhds.dhdsTracking.data.model.MachineClientEntity;
import com.dhds.dhdsTracking.data.model.MachineClientProductEntity;
import com.dhds.dhdsTracking.data.model.MachineConsumablesQuantityEntity;
import com.dhds.dhdsTracking.data.model.MachineEntity;
import com.dhds.dhdsTracking.data.model.MachinePartQuantityEntity;
import com.dhds.dhdsTracking.data.model.MachineTaskClientEntity;
import com.dhds.dhdsTracking.data.model.MachineTaskEntity;

import java.util.List;

@Dao
public interface MachineDAO {
//This application will use DAO to talk with the com.example.myapplication.Database based on Objects

    @Insert
    void insert(MachineEntity machine);

    @Query("SELECT * FROM machine ORDER BY id")
    LiveData<List<MachineEntity>> getAllMachines();

   @Query("Select * from machine where id =:id")
    LiveData<MachineEntity> getMachineUsingId(int id);

    @Query("Select * from machine where id =:id")
    MachineEntity getSingleMachineUsingId(int id);


    @Query("DELETE FROM machine")
    void truncateTable();

    //This part is for Machinetask
    @Insert
    void insertMachineTask(MachineTaskClientEntity machineTaskClientEntity);
    @Insert
    void insertMachineTasks(MachineTaskEntity machineTaskEntity);

    @Query("Select * from machineTaskClient ORDER BY machineId,taskId")
    LiveData<List<MachineTaskClientEntity>> getAllMachineTasks();

    @Query("Select * from machineTaskClient where machineId = :machineId")
    LiveData<List<MachineTaskClientEntity>> getTasksUsingMachineID(int machineId);


    @Query("Delete from machineTaskClient")
    void truncateMachineTaskTable();

    @Query("Delete from machineTaskEntity")
    void truncateMachineTasksTable();
 //This part is for Machineclient
 @Insert
 void insertMachineClient(MachineClientEntity machineClientEntity);

 @Query("Select * from machineClient ORDER BY machineId,clientId")
 LiveData<List<MachineClientEntity>> getAllMachineClients();

 @Query("Select * from machineClient where machineId = :machineId")
 LiveData<List<MachineClientEntity>> getClientsUsingMachineID(int machineId);


 @Query("Delete from machineClient")
 void truncateMachineClientTable();


    //This part is for MachineClientProduct
    @Insert
    void insertMachineClientProduct(MachineClientProductEntity machineClientProductEntity);

    @Query("Select * from machineClientProduct ORDER BY machineId,clientId,productId")
    LiveData<List<MachineClientProductEntity>> getAllMachineClientProduct();

    @Query("Select * from machineClientProduct where machineId = :machineId")
    LiveData<List<MachineClientProductEntity>> getClientProductUsingMachineID(int machineId);

    @Query("Select * from machineClientProduct where machineId = :machineId and clientId = :clientId")
    LiveData<List<MachineClientProductEntity>> getClientProductUsingMachineIDAndClientID(int machineId,int clientId);

    @Query("Delete from machineClientProduct")
    void truncateMachineClientProduct();

    //Machine parts and consumables
    @Query("SELECT * from machinePartCount where androidId=:activityId")
    List<MachinePartQuantityEntity> getAllMachinePartQuantityForActivity(int activityId);

    @Query("SELECT * from machineConsumablesCount where androidId=:activityId")
    List<MachineConsumablesQuantityEntity> getAllMachineConsumablesQuantityForActivity(int activityId);

}
