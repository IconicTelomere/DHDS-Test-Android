package com.dhds.dhdsTracking.Database.Activity;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.dhds.dhdsTracking.data.model.WorkerEntity;

import java.util.List;

@Dao
public interface WorkerDAO {
//This application will use DAO to talk with the com.example.myapplication.Database based on Objects

    @Insert
    public void insert(WorkerEntity worker);

    @Query("SELECT * FROM worker ORDER BY id")
    LiveData<List<WorkerEntity>> getAllWorkers();

    @Query("Select * from worker where id =:id")
    LiveData<WorkerEntity> getWorkerUsingId(int id);

    @Query("Select * from worker where id =:id")
    WorkerEntity getSingleWorkerUsingId(int id);
    @Query("DELETE FROM worker")
    public void truncateTable();


}
