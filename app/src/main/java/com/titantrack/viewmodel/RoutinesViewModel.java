package com.titantrack.viewmodel;

import android.app.Application;
import android.text.TextUtils;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.titantrack.models.Exercise;
import com.titantrack.models.Routine;
import com.titantrack.repository.ExerciseRepository;
import com.titantrack.repository.RoutineRepository;
import java.util.List;

/**
 * ViewModel corporativo para el módulo de Rutinas y Catálogo de Ejercicios.
 * Aísla toda la lógica de negocio y estado reactivo de las vistas (RoutinesFragment),
 * garantizando la supervivencia de los datos ante cambios de configuración (rotación de pantalla).
 */
public class RoutinesViewModel extends AndroidViewModel {

    private final RoutineRepository routineRepository;
    private final ExerciseRepository exerciseRepository;

    private final MutableLiveData<String> toastMessageLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> routineCreatedLiveData = new MutableLiveData<>(false);
    private final long currentUserId = 1L;

    public RoutinesViewModel(@NonNull Application application) {
        super(application);
        this.routineRepository = RoutineRepository.getInstance(application);
        this.exerciseRepository = ExerciseRepository.getInstance(application);
    }

    public LiveData<List<Routine>> getRoutines() {
        return routineRepository.getRoutines();
    }

    public LiveData<List<Exercise>> getExercises() {
        return exerciseRepository.getExercises();
    }

    public LiveData<Boolean> getIsLoading() {
        return exerciseRepository.getIsLoading();
    }

    public LiveData<String> getToastMessage() {
        return toastMessageLiveData;
    }

    public LiveData<Boolean> getRoutineCreated() {
        return routineCreatedLiveData;
    }

    /**
     * Dispara la carga de rutinas desde el repositorio.
     */
    public void loadRoutines() {
        routineRepository.loadRoutines();
    }

    /**
     * Dispara la sincronización del catálogo remoto de ejercicios con la API REST.
     */
    public void loadExercisesCatalog() {
        exerciseRepository.fetchRemoteExercises();
    }

    /**
     * Valida y crea una nueva rutina de forma asíncrona delegando en el repositorio.
     */
    public void addRoutine(String name, String description, String difficulty) {
        if (TextUtils.isEmpty(name)) {
            toastMessageLiveData.setValue("El nombre de la rutina es obligatorio");
            return;
        }

        Routine routine = new Routine(currentUserId, name.trim(), description.trim(), difficulty.trim());
        routineRepository.insertRoutine(routine, () -> {
            toastMessageLiveData.postValue("Rutina creada con éxito");
            routineCreatedLiveData.postValue(true);
        });
    }

    public void resetRoutineCreatedEvent() {
        routineCreatedLiveData.setValue(false);
    }
}
