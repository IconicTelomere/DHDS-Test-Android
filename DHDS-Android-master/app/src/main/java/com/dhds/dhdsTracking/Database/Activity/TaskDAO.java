package com.dhds.dhdsTracking.Database.Activity;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.dhds.dhdsTracking.Task;
import com.dhds.dhdsTracking.data.model.MachineTaskClientEntity;
import com.dhds.dhdsTracking.data.model.TaskEntity;
import com.dhds.dhdsTracking.data.model.TaskScheduleEntity;

import java.util.Date;
import java.util.List;

@Dao
public interface TaskDAO {
//This application will use DAO to talk with the com.example.myapplication.Database based on Objects

    @Insert
    public void insert(TaskEntity task);

    @Insert
    public void insert(TaskScheduleEntity taskScheduleEntity);

    @Query("SELECT * FROM task ORDER BY id")
    LiveData<List<TaskEntity>> getAllTasks();

   @Query("Select * from task where id =:id")
    LiveData<TaskEntity> getTaskUsingId(int id);

    @Query("Select * from task where id =:id")
    TaskEntity getSingleTaskUsingId(int id);

    @Query("Select showProductModal from task where id =:id")
    boolean showProductModal(int id);

    @Query("DELETE FROM task")
    public void truncateTable();

    @Query("DELETE FROM taskSchedule")
    public void truncateTaskScheduleTable();

    @Query("Select * from machineTaskClient where machineId = :machineId")
    List<MachineTaskClientEntity> getTasksUsingMachineIDWithoutLive(int machineId);

    @Query("Select mtc.machineId,mtc.taskId,0 as 'clientId' from machineTaskClient mtc" +
            " inner join task tsk on mtc.taskId = tsk.id" +
            " left join taskSchedule tsc on tsk.id = tsc.taskId " +
            " where mtc.machineId = :machineId and (tsk.ongoing = 1 or (tsc.startDate <= :currrentDateInMillis and tsc.endDate > :currrentDateInMillis)  )" +
            " and (mtc.clientId = :clientIdInt)" +
            " GROUP BY mtc.machineId,mtc.taskId")
    LiveData<List<MachineTaskClientEntity>> getTasksForMachine(int machineId, long currrentDateInMillis,int clientIdInt);

}
