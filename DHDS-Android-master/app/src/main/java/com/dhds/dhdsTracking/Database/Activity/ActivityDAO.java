package com.dhds.dhdsTracking.Database.Activity;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.dhds.dhdsTracking.data.model.ActivityEntity;

import java.util.List;

@Dao
public interface ActivityDAO {
//This application will use DAO to talk with the com.example.myapplication.Database based on Objects

    @Insert
    void insert(ActivityEntity activityEntity);

    @Query("SELECT * FROM activities where endDateTime is null ")
    LiveData<List<ActivityEntity>> getAllOpenActivities();

    @Query("SELECT * FROM activities where serverId = -1 and endDateTime is null")
    List<ActivityEntity> getActivitiesNotStartedInServer();

    @Query("SELECT * FROM activities where endDateTime is not null")
    List<ActivityEntity> getActivitesNotStoppedInServer();



    @Update
    void updateActivity(ActivityEntity activityEntity);

    @Query("Select * from activities where androidId =:id")
    LiveData<ActivityEntity> getActivityUsingId(int id);

    @Query("Select * from activities where androidId =:id")
    ActivityEntity getActivityNonLiveUsingId(int id);

    @Query("Select * from activities where endDateTime is null order by androidId desc limit 1")
    ActivityEntity getLatestActivity();

    @Query("Select * from activities where endDateTime is null and clientId=:clientId and machineId=:machineId and workerId=:workerId and taskId=:taskId order by androidId desc limit 1")
    ActivityEntity getActivityForMachineClientAndTask(int machineId,int workerId,int clientId,int taskId);

    @Delete
    void deleteActivity(ActivityEntity activityEntity);

    @Query("Select * from activities where machineId=:machineId and workerId=:workerId and clientId=:clientId and endDateTime is null")
    List<ActivityEntity> getActivityForCurrentMachineWorkerAndClient(int machineId,int workerId,int clientId);
}
