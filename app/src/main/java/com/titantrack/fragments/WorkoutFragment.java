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

        svWorkoutContainer = view.findViewById(R.id.svWorkoutContainer);

        // Inicialización de componentes del temporizador
        tvTimerDisplay = view.findViewById(R.id.tvTimerDisplay);
        btnStartTimer = view.findViewById(R.id.btnStartTimer);
        btnResetTimer = view.findViewById(R.id.btnResetTimer);

        // Inicialización de componentes de series dinámicas
        llSetsContainer = view.findViewById(R.id.llSetsContainer);
        btnAddSet = view.findViewById(R.id.btnAddSet);
        btnSaveWorkout = view.findViewById(R.id.btnSaveWorkout);

        // Eventos del Temporizador
        btnStartTimer.setOnClickListener(v -> {
            if (isTimerRunning) {
                pauseTimer();
            } else {
                startTimer();
            }
        });

        btnResetTimer.setOnClickListener(v -> resetTimer());

        // Eventos de Formulario Dinámico
        btnAddSet.setOnClickListener(v -> addNewSetRow());

        btnSaveWorkout.setOnClickListener(v -> validateAndCaptureData());

        // Inicializar con la primera serie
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

    private void validateAndCaptureData() {
        List<WorkoutSet> capturedSets = new ArrayList<>();
        int count = llSetsContainer.getChildCount();

        if (count == 0) {
            Toast.makeText(requireContext(), "Agrega al menos una serie", Toast.LENGTH_SHORT).show();
            return;
        }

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
                // Normalización: si el usuario usa coma (ej. "62,5"), se convierte a punto ("62.5")
                weightStr = weightStr.replace(',', '.');

                double weight = Double.parseDouble(weightStr);
                int reps = Integer.parseInt(repsStr);
                capturedSets.add(new WorkoutSet(i + 1, weight, reps));
            } catch (NumberFormatException e) {
                Toast.makeText(requireContext(), "Formato numérico inválido en serie " + (i + 1), Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Datos capturados listos para persistencia
        Toast.makeText(requireContext(), "Registradas " + capturedSets.size() + " series con éxito", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Evitar fugas de memoria cancelando el timer al destruir la vista
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}