package com.titantrack.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.titantrack.models.WorkoutSessionSummary;
import com.titantrack.repository.WorkoutRepository;
import java.util.List;

/**
 * ViewModel para el historial de entrenamientos.
 * Expone flujos reactivos de resúmenes de sesión mediante LiveData.
 */
public class HistoryViewModel extends AndroidViewModel {

    private final WorkoutRepository workoutRepository;
    private final long currentUserId = 1L;

    public HistoryViewModel(@NonNull Application application) {
        super(application);
        this.workoutRepository = WorkoutRepository.getInstance(application);
    }

    public LiveData<List<WorkoutSessionSummary>> getWorkoutSummaries() {
        return workoutRepository.getWorkoutSummaries();
    }

    public void loadHistory() {
        workoutRepository.loadWorkoutSummaries(currentUserId);
    }
}
