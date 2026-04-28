package com.example.trackizer.database.type_converters

import androidx.room.TypeConverter
import java.util.Date

class TimestampConverter {
    /*static DateFormat df = new SimpleDateFormat(AppUtil.DATE_FORMAT_SERVER);

   @TypeConverter
   public static Date fromTimestamp(String value) {
       if (value != null) {
           try {
               return df.parse(value);
           } catch (ParseException e) {
               e.printStackTrace();
           }
           return null;
       } else {
           return null;
       }
   }*/
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}