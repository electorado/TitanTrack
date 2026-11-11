package com.titantrack.fragments;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.titantrack.R;
import com.titantrack.database.AppDatabase;
import com.titantrack.models.WorkoutLog;
import com.titantrack.models.WorkoutSet;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class WorkoutFragment extends Fragment {

    private ScrollView svWorkoutContainer;
    // Vistas del Temporizador
    private TextView tvTimerDisplay;
    private Button btnStartTimer;
    private Button btnResetTimer;

    // Control de Concurrencia
    private CountDownTimer countDownTimer;
    private static final long DEFAULT_REST_TIME_MS = 60000; // 60 segundos
    private long timeLeftInMillis = DEFAULT_REST_TIME_MS;
    private boolean isTimerRunning = false;

    // Vistas Dinámicas
    private LinearLayout llSetsContainer;
    private Button btnAddSet;
    private Button btnSaveWorkout;

    // Capa de Persistencia Room
    private AppDatabase db;
    private long currentUserId = 1L;      // Usuario por defecto autenticado
    private final long currentExerciseId = 1L;  // Ejercicio base para la sesión

    public WorkoutFragment() {
        // Constructor público vacío requerido por el framework
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_workout, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Inicialización de base de datos Room
        db = AppDatabase.getInstance(requireContext());

        // 2. Recuperación de la sesión autenticada desde SharedPreferences
        android.content.SharedPreferences prefs = requireContext().getSharedPreferences("TitanTrackPrefs", android.content.Context.MODE_PRIVATE);
        currentUserId = prefs.getLong("logged_user_id", 1L);

        // 3. Inicialización de contenedores y vistas
        svWorkoutContainer = view.findViewById(R.id.svWorkoutContainer);

        // Componentes del temporizador
        tvTimerDisplay = view.findViewById(R.id.tvTimerDisplay);
        btnStartTimer = view.findViewById(R.id.btnStartTimer);
        btnResetTimer = view.findViewById(R.id.btnResetTimer);

        // Componentes de series dinámicas
        llSetsContainer = view.findViewById(R.id.llSetsContainer);
        btnAddSet = view.findViewById(R.id.btnAddSet);
        btnSaveWorkout = view.findViewById(R.id.btnSaveWorkout);

        // 4. Eventos del Temporizador
        btnStartTimer.setOnClickListener(v -> {
            if (isTimerRunning) {
                pauseTimer();
            } else {
                startTimer();
            }
        });

        btnResetTimer.setOnClickListener(v -> resetTimer());

        // 5. Eventos de Formulario Dinámico
        btnAddSet.setOnClickListener(v -> addNewSetRow());

        btnSaveWorkout.setOnClickListener(v -> validateAndCaptureData());

        // 6. Configuración inicial de la sesión
        addNewSetRow();
        updateCountDownText();
    }

    // --- FASE 1: CONTROL TEMPORAL ---

    private void startTimer() {
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateCountDownText();
            }

            @Override
            public void onFinish() {
                isTimerRunning = false;
                btnStartTimer.setText("Iniciar 60s");
                Toast.makeText(requireContext(), "¡Descanso finalizado!", Toast.LENGTH_SHORT).show();
            }
        }.start();

        isTimerRunning = true;
        btnStartTimer.setText("Pausar");
    }

    private void pauseTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isTimerRunning = false;
        btnStartTimer.setText("Continuar");
    }

    private void resetTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isTimerRunning = false;
        timeLeftInMillis = DEFAULT_REST_TIME_MS;
        updateCountDownText();
        btnStartTimer.setText("Iniciar 60s");
    }

    private void updateCountDownText() {
        int seconds = (int) (timeLeftInMillis / 1000) % 60;
        int minutes = (int) (timeLeftInMillis / 1000) / 60;
        String formattedTime = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        tvTimerDisplay.setText(formattedTime);
    }

    // --- FASE 2: GENERACIÓN DE VISTAS DINÁMICAS ---

    private void addNewSetRow() {
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        View setView = inflater.inflate(R.layout.item_workout_set, llSetsContainer, false);

        int nextSetNumber = llSetsContainer.getChildCount() + 1;

        TextView tvSetIndex = setView.findViewById(R.id.tvSetIndex);
        ImageButton btnRemove = setView.findViewById(R.id.btnRemoveSet);

        tvSetIndex.setText(String.valueOf(nextSetNumber));

        btnRemove.setOnClickListener(v -> {
            llSetsContainer.removeView(setView);
            reindexSets();
        });

        llSetsContainer.addView(setView);

        // Desplaza el ScrollView hasta el fondo para mantener visibles los botones y la nueva fila
        if (svWorkoutContainer != null) {
            svWorkoutContainer.post(() -> svWorkoutContainer.fullScroll(View.FOCUS_DOWN));
        }
    }

    private void reindexSets() {
        int count = llSetsContainer.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = llSetsContainer.getChildAt(i);
            TextView tvSetIndex = child.findViewById(R.id.tvSetIndex);
            tvSetIndex.setText(String.valueOf(i + 1));
        }
    }

    // --- FASE 3: VALIDACIÓN, CÁLCULO Y PERSISTENCIA TRANSACCIONAL (ROOM) ---

    private void validateAndCaptureData() {
        int count = llSetsContainer.getChildCount();

        if (count == 0) {
            Toast.makeText(requireContext(), "Agrega al menos una serie", Toast.LENGTH_SHORT).show();
            return;
        }

        List<WorkoutLog> logsToPersist = new ArrayList<>();
        long sessionTimestamp = System.currentTimeMillis();
        double calculatedTotalVolume = 0.0;

        for (int i = 0; i < count; i++) {
            View row = llSetsContainer.getChildAt(i);
            EditText etWeight = row.findViewById(R.id.etSetWeight);
            EditText etReps = row.findViewById(R.id.etSetReps);

            String weightStr = etWeight.getText() != null ? etWeight.getText().toString().trim() : "";
            String repsStr = etReps.getText() != null ? etReps.getText().toString().trim() : "";

            if (TextUtils.isEmpty(weightStr) || TextUtils.isEmpty(repsStr)) {
                Toast.makeText(requireContext(), "Completa peso y repeticiones en la serie " + (i + 1), Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                weightStr = weightStr.replace(',', '.');
                double weight = Double.parseDouble(weightStr);
                int reps = Integer.parseInt(repsStr);

                if (weight < 0 || reps <= 0) {
                    Toast.makeText(requireContext(), "Valores inválidos en la serie " + (i + 1), Toast.LENGTH_SHORT).show();
                    return;
                }

                calculatedTotalVolume += (weight * reps);

                // Instancia directa de la entidad relacional WorkoutLog
                WorkoutLog log = new WorkoutLog(
                        currentUserId,
                        currentExerciseId,
                        sessionTimestamp,
                        i + 1,          // completedSets (índice correlativo)
                        reps,           // completedReps
                        weight,         // weightUsed
                        "Serie " + (i + 1) + " guardada" // notes
                );
                logsToPersist.add(log);

            } catch (NumberFormatException e) {
                Toast.makeText(requireContext(), "Formato numérico inválido en serie " + (i + 1), Toast.LENGTH_SHORT).show();
                return;
            }
        }

        final double finalVolume = calculatedTotalVolume;

        // Despacho transaccional asíncrono fuera del UI Thread
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                android.util.Log.d("TITAN_DB", "Iniciando inserción de " + logsToPersist.size() + " registros...");
                db.workoutLogDao().insertAllLogs(logsToPersist);
                android.util.Log.d("TITAN_DB", "Inserción completada con éxito en SQLite.");

                if (isAdded() && getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(requireContext(),
                                "Sesión guardada en SQLite. Volumen: " + String.format(Locale.getDefault(), "%.1f kg", finalVolume),
                                Toast.LENGTH_LONG).show();

                        llSetsContainer.removeAllViews();
                        addNewSetRow();
                        resetTimer();
                    });
                }
            } catch (Exception e) {
                android.util.Log.e("TITAN_DB", "ERROR CRÍTICO AL INSERTAR EN ROOM: " + e.getMessage(), e);
                if (isAdded() && getActivity() != null) {
                    getActivity().runOnUiThread(() ->
                            Toast.makeText(requireContext(), "Error de persistencia: " + e.getMessage(), Toast.LENGTH_LONG).show()
                    );
                }
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}