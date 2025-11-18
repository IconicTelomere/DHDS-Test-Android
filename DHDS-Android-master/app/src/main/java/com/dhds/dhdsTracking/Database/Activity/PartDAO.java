package com.dhds.dhdsTracking.Database.Activity;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.dhds.dhdsTracking.data.ViewModel.ActivityViewModel;
import com.dhds.dhdsTracking.data.model.PartEntity;
import com.dhds.dhdsTracking.data.model.ReceivedPartQuantityEntity;

import java.util.List;

@Dao
public interface PartDAO {
//This application will use DAO to talk with the com.example.myapplication.Database based on Objects

    @Insert
    void insert(PartEntity part);

    @Query("SELECT * FROM part ORDER BY id")
    LiveData<List<PartEntity>> getAllParts();

    @Query("Select * from part where id =:id")
    LiveData<PartEntity> getPartUsingId(int id);

    @Query("Select * from part")
    List<PartEntity> getAllPartsWithoutLiveUsingId();

    @Query("Select * from part where id =:id")
    PartEntity getSinglePartUsingId(int id);

    @Query("select machinePartId as partId,name as partName,1 as partType,unit as unitName" +
            " from machinePart \n" +
            "UNION\n" +
            " select id as partId,name as partName,2 as partType,unit as unitName" +
            " from part " +
            "UNION " +
            " select consumableId as partId, name as partName,3 as PartType, unit as unitName" +
            " from machineConsumable \n" +
            " UNION "+
            "select id as partId,name as partName, 4 as PartType, unit as unitName from product")
    LiveData<List<ActivityViewModel.AllPartsReceived>>getAllPartsLiveData();

    @Query("DELETE FROM part")
    void truncateTable();

    @Insert
    void insert(ReceivedPartQuantityEntity receivedPartQuantityEntity);

    @Query("Select * from receivedPartCount where androidId =:activityId")
    List<ReceivedPartQuantityEntity> getAllReceivedPartForActivity(int activityId);

    @Query("Delete from receivedPartCount where androidId =:activityId")
    void DeleteReceivedPartQuantityForActivity(int activityId);
}
