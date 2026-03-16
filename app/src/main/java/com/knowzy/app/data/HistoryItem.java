package com.knowzy.app.data;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "history",
        indices = {
                @Index(value = {"timestamp"}),
                @Index(value = {"type"})
        }
)
public class HistoryItem {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "type")
    public String type;

    @ColumnInfo(name = "text")
    public String text;

    @ColumnInfo(name = "result")
    public String result;

    @ColumnInfo(name = "timestamp")
    public long timestamp;

    public HistoryItem() {
    }

    public HistoryItem(String type, String text, String result, long timestamp) {
        this.type = type;
        this.text = text;
        this.result = result;
        this.timestamp = timestamp;
    }
}