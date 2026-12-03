package com.titantrack.view.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.titantrack.R;
import com.titantrack.models.Routine;

import java.util.ArrayList;
import java.util.List;

public class RoutineAdapter extends RecyclerView.Adapter<RoutineAdapter.RoutineViewHolder> {

    private List<Routine> routineList = new ArrayList<>();

    @NonNull
    @Override
    public RoutineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_routine, parent, false);
        return new RoutineViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoutineViewHolder holder, int position) {
        Routine routine = routineList.get(position);
        holder.bind(routine);
    }

    @Override
    public int getItemCount() {
        return routineList.size();
    }

    public void setRoutines(List<Routine> routines) {
        this.routineList = routines;
        notifyDataSetChanged();
    }

    public void addRoutine(Routine routine) {
        this.routineList.add(0, routine);
        notifyItemInserted(0);
    }

    static class RoutineViewHolder extends RecyclerView.ViewHolder {

        private TextView tvRoutineName;
        private TextView tvRoutineDescription;
        private TextView tvDifficultyLevel;

        public RoutineViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoutineName = itemView.findViewById(R.id.tvRoutineName);
            tvRoutineDescription = itemView.findViewById(R.id.tvRoutineDescription);
            tvDifficultyLevel = itemView.findViewById(R.id.tvDifficultyLevel);
        }

        public void bind(Routine routine) {
            tvRoutineName.setText(routine.getName());
            tvRoutineDescription.setText(routine.getDescription());
            tvDifficultyLevel.setText(routine.getDifficultyLevel());
        }
    }
}
