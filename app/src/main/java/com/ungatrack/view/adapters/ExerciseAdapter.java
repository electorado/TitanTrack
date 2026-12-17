package com.ungatrack.view.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.ungatrack.R;
import com.ungatrack.models.Exercise;
import java.util.List;

public class ExerciseAdapter extends RecyclerView.Adapter<ExerciseAdapter.ExerciseViewHolder> {

    private List<Exercise> exerciseList;

    public ExerciseAdapter(List<Exercise> exerciseList) {
        this.exerciseList = exerciseList != null ? exerciseList : new java.util.ArrayList<>();
    }

    /**
     * Actualiza la lista de datos del catálogo dinámico (remoto o local) y notifica al RecyclerView.
     */
    public void setExercises(List<Exercise> newExercises) {
        this.exerciseList = newExercises != null ? newExercises : new java.util.ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ExerciseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_exercise_card, parent, false);
        return new ExerciseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExerciseViewHolder holder, int position) {
        Exercise exercise = exerciseList.get(position);
        holder.bind(exercise);
    }

    @Override
    public int getItemCount() {
        return exerciseList != null ? exerciseList.size() : 0;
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

        public void bind(Exercise exercise) {
            tvName.setText(exercise.getName());
            tvMuscle.setText(exercise.getMuscleGroup());
            String setsRepsText = exercise.getSets() + " x " + exercise.getReps();
            tvSetsReps.setText(setsRepsText);

            // Carga asíncrona delegada en Glide: soporta tanto URLs remotas (REST API) como drawables locales
            Object imageSource;
            if (exercise.getImageUrl() != null && !exercise.getImageUrl().trim().isEmpty()) {
                imageSource = exercise.getImageUrl();
            } else if (exercise.getIconResId() != 0) {
                imageSource = exercise.getIconResId();
            } else {
                imageSource = R.drawable.ic_nav_workout;
            }

            Glide.with(itemView.getContext())
                    .load(imageSource)
                    .override(20, 20)
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_broken_image)
                    .centerCrop()
                    .into(ivIcon);
        }
    }
}