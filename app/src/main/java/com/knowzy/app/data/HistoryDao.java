package com.knowzy.app.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface HistoryDao {

    @Insert
    void insert(HistoryItem item);

    @Query("SELECT * FROM history ORDER BY timestamp DESC")
    List<HistoryItem> getAll();

    @Query("DELETE FROM history")
    void clearAll();
}