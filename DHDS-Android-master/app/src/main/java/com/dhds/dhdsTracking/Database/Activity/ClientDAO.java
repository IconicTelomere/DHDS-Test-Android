package com.dhds.dhdsTracking.Database.Activity;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.dhds.dhdsTracking.data.model.ClientEntity;

import java.util.List;

@Dao
public interface ClientDAO {
//This application will use DAO to talk with the com.example.myapplication.Database based on Objects

    @Insert
    void insert(ClientEntity client);

    @Query("SELECT * FROM client ORDER BY id")
    LiveData<List<ClientEntity>> getAllClients();

    @Query("Select * from client where id =:id")
    LiveData<ClientEntity> getClientUsingId(int id);

    @Query("Select * from client where id=:id")
    ClientEntity getSingleClientUsingId(int id);

    @Query("DELETE FROM client")
    void truncateTable();


}
