package com.knowzy.app.history;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.knowzy.app.R;
import com.knowzy.app.data.HistoryItem;

import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private List<HistoryItem> historyList;

    public HistoryAdapter(List<HistoryItem> historyList) {
        this.historyList = historyList;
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

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        HistoryItem item = historyList.get(position);

        holder.type.setText(item.type);
        holder.text.setText(item.text);
        holder.result.setText(item.result);
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }
}