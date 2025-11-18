package com.dhds.dhdsTracking.Database.Activity;


import android.content.Context;
import android.widget.Toast;

import androidx.room.Room;

public class ActivityRepository {

    private String DB_NAME ="activitydb";
    private Database database;
    Context context;

    public ActivityRepository(Context context) {
     this.context = context;
     database = Room.databaseBuilder(context, Database.class,DB_NAME).build();
        Toast.makeText(context,"Database created...",Toast.LENGTH_LONG).show();
    }
}
