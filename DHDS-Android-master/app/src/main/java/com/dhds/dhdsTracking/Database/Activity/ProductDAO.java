package com.dhds.dhdsTracking.Database.Activity;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.dhds.dhdsTracking.data.ViewModel.ActivityViewModel;
import com.dhds.dhdsTracking.data.model.DeliveringProductQuantityEntity;
import com.dhds.dhdsTracking.data.model.MachineClientProductEntity;
import com.dhds.dhdsTracking.data.model.ProductEntity;
import com.dhds.dhdsTracking.data.model.ReceivedMachinePartQuantityEntity;
import com.dhds.dhdsTracking.data.model.ReceivedPartQuantityEntity;
import com.dhds.dhdsTracking.data.model.ReceivedProductQuantityEntity;

import java.util.List;

@Dao
public interface ProductDAO {
//This application will use DAO to talk with the com.example.myapplication.Database based on Objects

    @Insert
    void insert(ProductEntity product);

    @Query("SELECT * FROM product ORDER BY id")
    LiveData<List<ProductEntity>> getAllProducts();

    @Query("Select * from product where id =:id")
    LiveData<ProductEntity> getProductUsingId(int id);

    @Query("Select * from product where id =:id")
    ProductEntity getSingleProductUsingId(int id);


    @Query("DELETE FROM product")
    void truncateTable();

    @Query("Select count(1) from machineClientProduct where machineId= :machineId and clientId= :clientId")
    int getCount(int machineId,int clientId);

    @Query("Select * from machineClientProduct where machineId= :machineId and clientId= :clientId")
    LiveData<List<MachineClientProductEntity>> getMachineClientProductUsingId(int machineId,int clientId);

    @Query("Select * from machineClientProduct where machineId= :machineId and clientId= :clientId")
    List<MachineClientProductEntity> getMachineClientProductUsingIdList(int machineId,int clientId);

    @Insert
    void insert(DeliveringProductQuantityEntity deliveringProductQuantityEntity);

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
    LiveData<List<ActivityViewModel.AllPartsDelivered>> getAllProductsForDeliveringForMachine();

    @Delete
    void Delete(DeliveringProductQuantityEntity deliveringProductQuantityEntity);

    @Query("Delete from deliveringProductCount where androidId =:activityId")
    void DeleteDeliveredProductQuantityForActivity(int activityId);

    @Query("Select * from deliveringProductCount where androidId =:activityId")
    List<DeliveringProductQuantityEntity> getAllDeliveringProductForActivity(int activityId);

    @Query("Select * from receivedProductCount where androidId =:activityId")
    List<ReceivedProductQuantityEntity> getAllReceivedProductForActivity(int activityId);
}
