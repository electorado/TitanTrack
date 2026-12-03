package com.titantrack.view.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.titantrack.R;
import com.titantrack.view.adapters.ExerciseAdapter;
import com.titantrack.view.adapters.RoutineAdapter;
import com.titantrack.database.AppDatabase;
import com.titantrack.models.Exercise;
import com.titantrack.models.Routine;
import com.titantrack.models.User;
import com.titantrack.network.RetrofitClient;
import com.titantrack.network.models.ExerciseApiResponse;
import com.titantrack.network.models.ExerciseDto;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RoutinesFragment extends Fragment {

    private static final String TAG = "TitanTrackNetwork";

    private RecyclerView rvRoutines;
    private RoutineAdapter routineAdapter;
    private ExerciseAdapter exerciseAdapter;
    private MaterialButtonToggleGroup toggleGroup;
    private FloatingActionButton fabAdd;
    private ProgressBar progressBar;
    private AppDatabase db;
    private final long currentUserId = 1L;

    public RoutinesFragment() {
        // Constructor público vacío requerido por el framework
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_routines, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Referencia al RecyclerView del layout (usando el ID existente rv_exercises)
        rvRoutines = view.findViewById(R.id.rv_exercises);
        rvRoutines.setHasFixedSize(true);
        rvRoutines.setLayoutManager(new LinearLayoutManager(requireContext()));

        routineAdapter = new RoutineAdapter();
        rvRoutines.setAdapter(routineAdapter);

        db = AppDatabase.getInstance(requireContext());

        progressBar = view.findViewById(R.id.progress_bar_exercises);

        // Configuración del botón flotante para crear nueva rutina
        fabAdd = view.findViewById(R.id.fab_add_routine);
        if (fabAdd != null) {
            fabAdd.setOnClickListener(v -> showCreateRoutineDialog());
        }

        // Selector dinámico de vista: Mis Rutinas (SQLite) vs Catálogo de Ejercicios (Glide)
        toggleGroup = view.findViewById(R.id.toggle_group_routines);
        if (toggleGroup != null) {
            toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
                if (!isChecked) return;
                if (checkedId == R.id.btn_tab_routines) {
                    switchToRoutinesView();
                } else if (checkedId == R.id.btn_tab_exercises) {
                    switchToExercisesCatalogView();
                }
            });
        }

        // Lectura asíncrona inicial de Room
        loadRoutinesFromDatabase();
    }

    private void switchToRoutinesView() {
        if (fabAdd != null) fabAdd.setVisibility(View.VISIBLE);
        if (progressBar != null) progressBar.setVisibility(View.GONE);
        rvRoutines.setAdapter(routineAdapter);
        loadRoutinesFromDatabase();
    }

    private void switchToExercisesCatalogView() {
        if (fabAdd != null) fabAdd.setVisibility(View.GONE);
        fetchRemoteExercisesCatalog();
    }

    /**
     * Ejecuta una petición HTTP asíncrona non-blocking con Retrofit para obtener el catálogo remoto.
     * El procesamiento I/O corre en hilos secundarios aislados para prevenir bloqueos (ANR),
     * y el volcado de datos se sincroniza automáticamente en el UI Thread.
     */
    private void fetchRemoteExercisesCatalog() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

        Log.d(TAG, "Disparando petición HTTP GET asíncrona a la API REST...");
        RetrofitClient.getInstance().getApiService().getExercisesCatalog().enqueue(new Callback<ExerciseApiResponse>() {
            @Override
            public void onResponse(@NonNull Call<ExerciseApiResponse> call, @NonNull Response<ExerciseApiResponse> response) {
                if (!isAdded()) return;

                if (progressBar != null) {
                    progressBar.setVisibility(View.GONE);
                }

                if (response.isSuccessful() && response.body() != null) {
                    ExerciseApiResponse apiResponse = response.body();
                    Log.d(TAG, "Respuesta HTTP " + response.code() + " OK recibida con éxito. " +
                            "Carga útil (payload) parseada: " + apiResponse.getCount() + " ejercicios.");

                    List<ExerciseDto> dtoList = apiResponse.getResults();
                    List<Exercise> domainExercises = new ArrayList<>();
                    if (dtoList != null) {
                        for (ExerciseDto dto : dtoList) {
                            domainExercises.add(dto.toExercise());
                        }
                    }

                    // Volcado inmediato al adaptador en el hilo principal
                    requireActivity().runOnUiThread(() -> {
                        if (exerciseAdapter == null) {
                            exerciseAdapter = new ExerciseAdapter(domainExercises);
                            rvRoutines.setAdapter(exerciseAdapter);
                        } else {
                            exerciseAdapter.setExercises(domainExercises);
                            rvRoutines.setAdapter(exerciseAdapter);
                        }
                    });
                } else {
                    Log.w(TAG, "Respuesta HTTP no exitosa. Código: " + response.code() + ". Activando fallback local.");
                    loadLocalExercisesFallback();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ExerciseApiResponse> call, @NonNull Throwable t) {
                if (!isAdded()) return;

                if (progressBar != null) {
                    progressBar.setVisibility(View.GONE);
                }

                Log.e(TAG, "Excepción en petición asíncrona de red: " + t.getMessage() + ". Activando fallback local.", t);
                loadLocalExercisesFallback();
            }
        });
    }

    private void loadLocalExercisesFallback() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Exercise> exercises = db.exerciseDao().getAllExercises();
            if (exercises == null || exercises.isEmpty()) {
                exercises = com.titantrack.models.MockDataProvider.getExcercisesCatalog();
            }
            List<Exercise> finalExercises = exercises;
            if (isAdded()) {
                requireActivity().runOnUiThread(() -> {
                    if (exerciseAdapter == null) {
                        exerciseAdapter = new ExerciseAdapter(finalExercises);
                        rvRoutines.setAdapter(exerciseAdapter);
                    } else {
                        exerciseAdapter.setExercises(finalExercises);
                        rvRoutines.setAdapter(exerciseAdapter);
                    }
                });
            }
        });
    }

    private void loadRoutinesFromDatabase() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Routine> routines = db.routineDao().getAllRoutines();
            if (isAdded()) {
                requireActivity().runOnUiThread(() -> routineAdapter.setRoutines(routines));
            }
        });
    }

    private void showCreateRoutineDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_routine, null);
        TextInputEditText etName = dialogView.findViewById(R.id.etRoutineName);
        TextInputEditText etDesc = dialogView.findViewById(R.id.etRoutineDescription);
        TextInputEditText etDiff = dialogView.findViewById(R.id.etDifficultyLevel);

        new AlertDialog.Builder(requireContext())
                .setTitle("Nueva Rutina Personalizada")
                .setView(dialogView)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String name = etName.getText() != null ? etName.getText().toString().trim() : "";
                    String desc = etDesc.getText() != null ? etDesc.getText().toString().trim() : "";
                    String diff = etDiff.getText() != null ? etDiff.getText().toString().trim() : "";

                    if (TextUtils.isEmpty(name)) {
                        Toast.makeText(requireContext(), "El nombre es obligatorio", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Routine newRoutine = new Routine(currentUserId, name, desc, diff);

                    // Transacción asíncrona de guardado en SQLite
                    AppDatabase.databaseWriteExecutor.execute(() -> {
                        // Comprobación de seguridad: garantizar que el usuario exista
                        if (db.userDao().getUserById(currentUserId) == null) {
                            User defaultUser = new User(
                                    "Pablo Moncayo Vega",
                                    "pamoncayo@gmail.com",
                                    "password123",
                                    "metric",
                                    System.currentTimeMillis()
                            );
                            defaultUser.setId(currentUserId);
                            db.userDao().insertUser(defaultUser);
                        }

                        // Inserción de la rutina
                        long insertedId = db.routineDao().insertRoutine(newRoutine);
                        newRoutine.setId(insertedId);

                        // Actualización de la interfaz en el hilo principal
                        if (isAdded()) {
                            requireActivity().runOnUiThread(() -> {
                                routineAdapter.addRoutine(newRoutine);
                                rvRoutines.scrollToPosition(0);
                                Toast.makeText(
                                        requireContext(),
                                        R.string.msg_routine_saved_success,
                                        Toast.LENGTH_SHORT
                                ).show();
                            });
                        }
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}