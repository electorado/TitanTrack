package com.titantrack.repository;

import android.app.Application;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.titantrack.database.AppDatabase;
import com.titantrack.database.daos.ExerciseDao;
import com.titantrack.models.Exercise;
import com.titantrack.network.RetrofitClient;
import com.titantrack.network.TitanTrackApiService;
import com.titantrack.network.models.ExerciseApiResponse;
import com.titantrack.network.models.ExerciseDto;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Patrón Repositorio: Única Fuente de la Verdad (Single Source of Truth) para el Catálogo de Ejercicios.
 * Centraliza la decisión de acceso a datos: sincroniza con la API REST vía Retrofit y gestiona
 * el respaldo local en SQLite (Room) con flujos reactivos expuestos mediante LiveData.
 */
public class ExerciseRepository {

    private static final String TAG = "ExerciseRepository";
    private static volatile ExerciseRepository instance;

    private final ExerciseDao exerciseDao;
    private final TitanTrackApiService apiService;

    private final MutableLiveData<List<Exercise>> exercisesLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoadingLiveData = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessageLiveData = new MutableLiveData<>();

    private ExerciseRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        this.exerciseDao = db.exerciseDao();
        this.apiService = RetrofitClient.getInstance().getApiService();
    }

    public static ExerciseRepository getInstance(Application application) {
        if (instance == null) {
            synchronized (ExerciseRepository.class) {
                if (instance == null) {
                    instance = new ExerciseRepository(application);
                }
            }
        }
        return instance;
    }

    public LiveData<List<Exercise>> getExercises() {
        return exercisesLiveData;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoadingLiveData;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessageLiveData;
    }

    /**
     * Sincronización asíncrona non-blocking con la API REST.
     * Si la petición remota tiene éxito, actualiza el LiveData y la base de datos Room.
     * Ante pérdida de conectividad o error HTTP, activa la degradación grácil a Room.
     */
    public void fetchRemoteExercises() {
        isLoadingLiveData.setValue(true);
        Log.d(TAG, "Solicitando catálogo remoto a la API REST...");

        apiService.getExercisesCatalog().enqueue(new Callback<ExerciseApiResponse>() {
            @Override
            public void onResponse(@NonNull Call<ExerciseApiResponse> call,
                                   @NonNull Response<ExerciseApiResponse> response) {
                isLoadingLiveData.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    List<ExerciseDto> dtoList = response.body().getResults();
                    List<Exercise> remoteExercises = new ArrayList<>();
                    if (dtoList != null) {
                        for (ExerciseDto dto : dtoList) {
                            remoteExercises.add(dto.toExercise());
                        }
                    }
                    Log.d(TAG, "Catálogo recibido con éxito de la API. Ejercicios: " + remoteExercises.size());
                    exercisesLiveData.setValue(remoteExercises);

                    // Caché asíncrono en base de datos local Room
                    AppDatabase.databaseWriteExecutor.execute(() -> {
                        exerciseDao.insertAll(remoteExercises);
                    });
                } else {
                    Log.w(TAG, "Respuesta HTTP no satisfactoria (" + response.code() + "). Activando fallback local.");
                    loadLocalExercisesFallback();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ExerciseApiResponse> call, @NonNull Throwable t) {
                isLoadingLiveData.setValue(false);
                Log.e(TAG, "Fallo de comunicación en red: " + t.getMessage() + ". Activando fallback local.");
                errorMessageLiveData.setValue("Sin conexión al servidor remoto. Mostrando catálogo local.");
                loadLocalExercisesFallback();
            }
        });
    }

    /**
     * Recupera el catálogo desde la persistencia SQLite (Room) garantizando resiliencia offline.
     */
    public void loadLocalExercisesFallback() {
        isLoadingLiveData.postValue(true);
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Exercise> local = exerciseDao.getAllExercises();
            if (local == null || local.isEmpty()) {
                local = com.titantrack.models.MockDataProvider.getExcercisesCatalog();
            }
            exercisesLiveData.postValue(local);
            isLoadingLiveData.postValue(false);
        });
    }
}
