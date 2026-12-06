package com.titantrack.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.titantrack.database.AppDatabase;
import com.titantrack.database.daos.RoutineDao;
import com.titantrack.database.daos.UserDao;
import com.titantrack.models.Routine;
import com.titantrack.models.User;
import java.util.List;

/**
 * Patrón Repositorio para la gestión de rutinas de entrenamiento y persistencia en Room.
 */
public class RoutineRepository {

    private static volatile RoutineRepository instance;
    private final RoutineDao routineDao;
    private final UserDao userDao;
    private final MutableLiveData<List<Routine>> routinesLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);

    private RoutineRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        this.routineDao = db.routineDao();
        this.userDao = db.userDao();
    }

    public static RoutineRepository getInstance(Application application) {
        if (instance == null) {
            synchronized (RoutineRepository.class) {
                if (instance == null) {
                    instance = new RoutineRepository(application);
                }
            }
        }
        return instance;
    }

    public LiveData<List<Routine>> getRoutines() {
        return routinesLiveData;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoadingLiveData;
    }

    /**
     * Carga asíncrona de rutinas desde la base de datos local SQLite (Room) hacia el LiveData.
     */
    public void loadRoutines() {
        isLoadingLiveData.postValue(true);
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Routine> routines = routineDao.getAllRoutines();
            routinesLiveData.postValue(routines);
            isLoadingLiveData.postValue(false);
        });
    }

    /**
     * Inserción asíncrona de una nueva rutina garantizando la integridad referencial con el usuario.
     */
    public void insertRoutine(Routine routine, Runnable onComplete) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            if (userDao.getUserById(routine.getUserId()) == null) {
                User defaultUser = new User(
                        "Demo Athlete",
                        "demo@titantrack.com",
                        "password123",
                        "metric",
                        System.currentTimeMillis()
                );
                defaultUser.setId(routine.getUserId());
                userDao.insertUser(defaultUser);
            }
            routineDao.insertRoutine(routine);
            loadRoutines();
            if (onComplete != null) {
                onComplete.run();
            }
        });
    }
}
