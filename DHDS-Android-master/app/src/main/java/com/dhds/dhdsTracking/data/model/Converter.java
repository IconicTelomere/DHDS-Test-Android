package com.dhds.dhdsTracking.data.model;

import androidx.room.TypeConverter;

import java.util.Date;

public class Converter {

    @TypeConverter
    public static Date fromTimestamp(Long value) {
        return value == null ? null : new Date(value);
    }
    @TypeConverter
    public static Long dateToTimestamp(Date date) {
        return date == null ? null : date.getTime();
    }
    @TypeConverter()
    public static int fromActivityStatus(ActivityEntity.ActivityStatus status){
        return status.getValue();
    }
    @TypeConverter()
    public static ActivityEntity.ActivityStatus toActivityStatus(int code){
        return (ActivityEntity.ActivityStatus.values()[code]);
    }
}
