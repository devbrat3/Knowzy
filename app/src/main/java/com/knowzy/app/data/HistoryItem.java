package com.knowzy.app.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "history")
public class HistoryItem {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String type;
    public String text;
    public String result;
    public long timestamp;
}