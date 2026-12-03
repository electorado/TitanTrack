package com.titantrack.view.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.titantrack.R;
import com.titantrack.models.WorkoutSessionSummary;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private List<WorkoutSessionSummary> sessionList = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy - HH:mm",
            Locale.getDefault());

    public void updateData(List<WorkoutSessionSummary> newSessions) {
        this.sessionList = newSessions != null ? newSessions : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history_card, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        WorkoutSessionSummary session = sessionList.get(position);

        holder.tvSessionDate.setText(dateFormat.format(new Date(session.getSessionTimestamp())));
        holder.tvTotalSets.setText(session.getTotalSets() + " series");
        holder.tvTotalVolume.setText(String.format(Locale.getDefault(), "%.1f kg",
                session.getTotalVolume()));
    }

    @Override
    public int getItemCount() {
        return sessionList.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        final TextView tvSessionDate;
        final TextView tvTotalSets;
        final TextView tvTotalVolume;

        HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSessionDate = itemView.findViewById(R.id.tvSessionDate);
            tvTotalSets = itemView.findViewById(R.id.tvTotalSets);
            tvTotalVolume = itemView.findViewById(R.id.tvTotalVolume);
        }
    }
}