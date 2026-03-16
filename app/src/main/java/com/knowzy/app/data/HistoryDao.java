package com.knowzy.app.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface HistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(HistoryItem item);

    @Query("SELECT * FROM history ORDER BY timestamp DESC")
    List<HistoryItem> getAll();

    @Query("SELECT * FROM history ORDER BY timestamp DESC LIMIT :limit")
    List<HistoryItem> getRecent(int limit);

    @Query("DELETE FROM history")
    void clearAll();

    @Query("DELETE FROM history WHERE id = :id")
    void deleteById(int id);

    @Query("SELECT * FROM history WHERE text LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    List<HistoryItem> search(String query);

    @Query("DELETE FROM history WHERE id NOT IN (SELECT id FROM history ORDER BY timestamp DESC LIMIT :maxItems)")
    void trimHistory(int maxItems);
}