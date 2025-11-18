package com.dhds.dhdsTracking.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Data class that captures user information for logged in users retrieved from LoginRepository
 */
@Entity(tableName = "loggedInUser")
public class LoggedInUser {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String userName;
    private String token;
    public LoggedInUser(String userName, String token) {
        this.userName = userName;
        this.token = token;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUserName() {
        return userName;
    }

    public String getToken(){return token;}
}