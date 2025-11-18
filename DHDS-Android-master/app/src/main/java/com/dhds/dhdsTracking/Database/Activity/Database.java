package com.dhds.dhdsTracking.Database.Activity;

import android.content.Context;

import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.dhds.dhdsTracking.ReceivingPartsListFragment;
import com.dhds.dhdsTracking.data.model.ActivityEntity;
import com.dhds.dhdsTracking.data.model.ClientEntity;
import com.dhds.dhdsTracking.data.model.Converter;
import com.dhds.dhdsTracking.data.model.DeliveringConsumablesQuantityEntity;
import com.dhds.dhdsTracking.data.model.DeliveringMachinePartQuantityEntity;
import com.dhds.dhdsTracking.data.model.DeliveringPartQuantityEntity;
import com.dhds.dhdsTracking.data.model.DeliveringProductQuantityEntity;
import com.dhds.dhdsTracking.data.model.MachineClientEntity;
import com.dhds.dhdsTracking.data.model.MachineClientProductEntity;
import com.dhds.dhdsTracking.data.model.MachineConsumablesEntity;
import com.dhds.dhdsTracking.data.model.MachineConsumablesQuantityEntity;
import com.dhds.dhdsTracking.data.model.MachineEntity;
import com.dhds.dhdsTracking.data.model.MachinePartEntity;
import com.dhds.dhdsTracking.data.model.MachinePartQuantityEntity;
import com.dhds.dhdsTracking.data.model.MachineTaskClientEntity;
import com.dhds.dhdsTracking.data.model.MachineTaskEntity;
import com.dhds.dhdsTracking.data.model.PartEntity;
import com.dhds.dhdsTracking.data.model.ProductEntity;
import com.dhds.dhdsTracking.data.model.ReceivedConsumablesQuantityEntity;
import com.dhds.dhdsTracking.data.model.ReceivedMachinePartQuantityEntity;
import com.dhds.dhdsTracking.data.model.ReceivedPartQuantityEntity;
import com.dhds.dhdsTracking.data.model.ReceivedProductQuantityEntity;
import com.dhds.dhdsTracking.data.model.TaskEntity;
import com.dhds.dhdsTracking.data.model.TaskScheduleEntity;
import com.dhds.dhdsTracking.data.model.WorkerEntity;

@androidx.room.Database(entities = {ActivityEntity.class, MachineEntity.class, ClientEntity.class, WorkerEntity.class, TaskEntity.class, MachineTaskClientEntity.class,
        ProductEntity.class, MachineClientProductEntity.class, MachineClientEntity.class, TaskScheduleEntity.class, MachinePartEntity.class, MachineConsumablesEntity.class,
        MachinePartQuantityEntity.class, MachineConsumablesQuantityEntity.class,
        MachineTaskEntity.class, PartEntity.class, ReceivedConsumablesQuantityEntity.class, ReceivedMachinePartQuantityEntity.class
, ReceivedPartQuantityEntity.class, DeliveringProductQuantityEntity.class, ReceivedProductQuantityEntity.class,
        DeliveringConsumablesQuantityEntity.class, DeliveringMachinePartQuantityEntity.class, DeliveringPartQuantityEntity.class},
        version = 42, exportSchema = false)
@TypeConverters({Converter.class})
public abstract class Database extends RoomDatabase {

    public abstract ActivityDAO activityDAO();

    public abstract MachineDAO machineDAO();

    public abstract ClientDAO clientDAO();
    public abstract MachinePartDAO machinePartDAO();
    public abstract MachineConsumablesDAO machineConsumablesDAO();

    public abstract WorkerDAO workerDAO();

    public abstract TaskDAO taskDAO();
    public abstract PartDAO partDAO();

    public abstract ProductDAO productDAO();

    private static volatile Database database;

    //We need to make sure that only one instance of database is returned
    //This method will check if an instance of database already exists or not, if not it will create one.

    public static Database getDatabase(final Context context) {
        if (database == null) {
            synchronized (Database.class) {
                if (database == null) {
                    database = Room.databaseBuilder(context.getApplicationContext(), Database.class,"activity_database").fallbackToDestructiveMigration().build();
                }
            }
       }
        return database;
    }
}
