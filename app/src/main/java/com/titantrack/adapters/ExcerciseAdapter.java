package com.titantrack.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.titantrack.R;
import com.titantrack.models.Excercise;
import java.util.List;

public class ExcerciseAdapter extends RecyclerView.Adapter<ExcerciseAdapter.ExerciseViewHolder> {

    private final List<Excercise> excerciseList;

    public ExcerciseAdapter(List<Excercise> excerciseList) {
        this.excerciseList = excerciseList;
    }

    @NonNull
    @Override
    public ExerciseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_excercise_card, parent, false);
        return new ExerciseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExerciseViewHolder holder, int position) {
        Excercise excercise = excerciseList.get(position);
        holder.bind(excercise);
    }

    @Override
    public int getItemCount() {
        return excerciseList != null ? excerciseList.size() : 0;
    }

    public static class ExerciseViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivIcon;
        private final TextView tvName;
        private final TextView tvMuscle;
        private final TextView tvSetsReps;

        public ExerciseViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.iv_exercise_icon);
            tvName = itemView.findViewById(R.id.tv_exercise_name);
            tvMuscle = itemView.findViewById(R.id.tv_exercise_muscle);
            tvSetsReps = itemView.findViewById(R.id.tv_exercise_sets_reps);
        }

        public void bind(Excercise excercise) {
            tvName.setText(excercise.getName());
            tvMuscle.setText(excercise.getMuscleGroup());
            String setsRepsText = excercise.getSets() + " x " + excercise.getReps();
            tvSetsReps.setText(setsRepsText);
            ivIcon.setImageResource(excercise.getIconResId());
        }
    }
}