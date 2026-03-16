package com.knowzy.app.history;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.knowzy.app.R;
import com.knowzy.app.data.HistoryItem;

import java.util.ArrayList;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private final List<HistoryItem> historyList = new ArrayList<>();

    public HistoryAdapter(List<HistoryItem> data) {
        if (data != null) {
            historyList.addAll(data);
        }
    }

    public void updateData(List<HistoryItem> newData) {
        historyList.clear();
        if (newData != null) {
            historyList.addAll(newData);
        }
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView type;
        TextView text;
        TextView result;

        public ViewHolder(View view) {
            super(view);
            type = view.findViewById(R.id.historyType);
            text = view.findViewById(R.id.historyText);
            result = view.findViewById(R.id.historyResult);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        HistoryItem item = historyList.get(position);

        holder.type.setText(item.type != null ? item.type : "");
        holder.text.setText(item.text != null ? item.text : "");
        holder.result.setText(item.result != null ? item.result : "");
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }
}