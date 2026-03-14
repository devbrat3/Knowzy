package com.knowzy.app.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {HistoryItem.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    public abstract HistoryDao historyDao();

    public static synchronized AppDatabase getInstance(Context context){

        if(instance == null){

            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    AppDatabase.class,
                    "knowzy_db"
            ).allowMainThreadQueries().build();
        }

        return instance;
    }
}