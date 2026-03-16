package com.knowzy.app.history;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.knowzy.app.R;
import com.knowzy.app.data.AppDatabase;
import com.knowzy.app.data.HistoryItem;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private HistoryAdapter adapter;
    private final List<HistoryItem> historyList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        recyclerView = findViewById(R.id.historyRecycler);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HistoryAdapter(historyList);
        recyclerView.setAdapter(adapter);

        loadHistory();
    }

    private void loadHistory() {

        Executors.newSingleThreadExecutor().execute(() -> {

            List<HistoryItem> data = AppDatabase
                    .getInstance(getApplicationContext())
                    .historyDao()
                    .getAll();

            runOnUiThread(() -> {
                historyList.clear();
                historyList.addAll(data);
                adapter.notifyDataSetChanged();
            });
        });
    }
}