package com.titantrack.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.titantrack.database.AppDatabase;
import com.titantrack.database.daos.WorkoutLogDao;
import com.titantrack.models.WorkoutLog;
import com.titantrack.models.WorkoutSessionSummary;
import java.util.List;

/**
 * Patrón Repositorio para la gestión de registros de entrenamiento e historial en Room.
 */
public class WorkoutRepository {

    private static volatile WorkoutRepository instance;
    private final WorkoutLogDao workoutLogDao;
    private final MutableLiveData<List<WorkoutSessionSummary>> summariesLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isSavingLiveData = new MutableLiveData<>(false);

    private WorkoutRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        this.workoutLogDao = db.workoutLogDao();
    }

    public static WorkoutRepository getInstance(Application application) {
        if (instance == null) {
            synchronized (WorkoutRepository.class) {
                if (instance == null) {
                    instance = new WorkoutRepository(application);
                }
            }
        }
        return instance;
    }

    public LiveData<List<WorkoutSessionSummary>> getWorkoutSummaries() {
        return summariesLiveData;
    }

    public LiveData<Boolean> getIsSaving() {
        return isSavingLiveData;
    }

    /**
     * Carga asíncrona de resúmenes de sesiones de entrenamiento agrupadas por usuario.
     */
    public void loadWorkoutSummaries(long userId) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<WorkoutSessionSummary> summaries = workoutLogDao.getWorkoutSummariesByUser(userId);
            summariesLiveData.postValue(summaries);
        });
    }

    /**
     * Inserción en lote de series completadas durante la sesión de entrenamiento.
     */
    public void saveWorkoutLogs(List<WorkoutLog> logs, Runnable onComplete) {
        isSavingLiveData.postValue(true);
        AppDatabase.databaseWriteExecutor.execute(() -> {
            workoutLogDao.insertAllLogs(logs);
            isSavingLiveData.postValue(false);
            if (onComplete != null) {
                onComplete.run();
            }
        });
    }
}
