package com.titantrack.view.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.titantrack.R;
import com.titantrack.view.adapters.ExerciseAdapter;
import com.titantrack.view.adapters.RoutineAdapter;
import com.titantrack.viewmodel.RoutinesViewModel;

/**
 * Capa de Presentación (Vista) refactorizada bajo el patrón MVVM.
 * Desacoplada de accesos a base de datos o llamadas de red; delega exclusivamente
 * en RoutinesViewModel y reacciona a los flujos de datos reactivos mediante Observers de LiveData.
 */
public class RoutinesFragment extends Fragment {

    private RecyclerView rvRoutines;
    private RoutineAdapter routineAdapter;
    private ExerciseAdapter exerciseAdapter;
    private MaterialButtonToggleGroup toggleGroup;
    private FloatingActionButton fabAdd;
    private ProgressBar progressBar;

    // ViewModel desacoplado
    private RoutinesViewModel routinesViewModel;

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

        // Inicialización del ViewModel
        routinesViewModel = new ViewModelProvider(this).get(RoutinesViewModel.class);

        // Referencia al RecyclerView del layout
        rvRoutines = view.findViewById(R.id.rv_exercises);
        rvRoutines.setHasFixedSize(true);
        rvRoutines.setLayoutManager(new LinearLayoutManager(requireContext()));

        routineAdapter = new RoutineAdapter();
        rvRoutines.setAdapter(routineAdapter);

        progressBar = view.findViewById(R.id.progress_bar_exercises);

        // Configuración del botón flotante para crear nueva rutina
        fabAdd = view.findViewById(R.id.fab_add_routine);
        if (fabAdd != null) {
            fabAdd.setOnClickListener(v -> showCreateRoutineDialog());
        }

        // Selector dinámico de vista: Mis Rutinas vs Catálogo de Ejercicios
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

        // Suscripción de Observadores (Patrón Observer con LiveData)
        setupObservers();

        // Carga inicial reactiva
        routinesViewModel.loadRoutines();
    }

    /**
     * Configuración del Patrón Observador: La vista se suscribe a los LiveData expuestos
     * por el ViewModel para reaccionar inmediatamente ante cambios en el modelo de datos.
     */
    private void setupObservers() {
        // Observador de Rutinas
        routinesViewModel.getRoutines().observe(getViewLifecycleOwner(), routines -> {
            if (routines != null) {
                routineAdapter.setRoutines(routines);
            }
        });

        // Observador del Catálogo Global de Ejercicios (Remoto / Fallback)
        routinesViewModel.getExercises().observe(getViewLifecycleOwner(), exercises -> {
            if (exercises != null) {
                if (exerciseAdapter == null) {
                    exerciseAdapter = new ExerciseAdapter(exercises);
                    rvRoutines.setAdapter(exerciseAdapter);
                } else {
                    exerciseAdapter.setExercises(exercises);
                    rvRoutines.setAdapter(exerciseAdapter);
                }
            }
        });

        // Observador del estado de carga (ProgressBar reactiva)
        routinesViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (progressBar != null) {
                progressBar.setVisibility(Boolean.TRUE.equals(isLoading) ? View.VISIBLE : View.GONE);
            }
        });

        // Observador de mensajes informativos al usuario
        routinesViewModel.getToastMessage().observe(getViewLifecycleOwner(), message -> {
            if (message != null && !message.isEmpty() && isAdded()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void switchToRoutinesView() {
        if (fabAdd != null) fabAdd.setVisibility(View.VISIBLE);
        if (progressBar != null) progressBar.setVisibility(View.GONE);
        rvRoutines.setAdapter(routineAdapter);
        routinesViewModel.loadRoutines();
    }

    private void switchToExercisesCatalogView() {
        if (fabAdd != null) fabAdd.setVisibility(View.GONE);
        routinesViewModel.loadExercisesCatalog();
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

                    // Delegación limpia en el ViewModel
                    routinesViewModel.addRoutine(name, desc, diff);
                })
                .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                .show();
    }
}
