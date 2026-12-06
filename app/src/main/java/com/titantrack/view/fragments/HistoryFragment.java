package com.titantrack.view.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.titantrack.R;
import com.titantrack.view.adapters.HistoryAdapter;
import com.titantrack.viewmodel.HistoryViewModel;

/**
 * Vista de Historial refactorizada a MVVM.
 * Se suscribe a los resúmenes reactivos de entrenamiento emitidos por HistoryViewModel.
 */
public class HistoryFragment extends Fragment {

    private RecyclerView rvHistory;
    private HistoryAdapter adapter;
    private HistoryViewModel historyViewModel;

    public HistoryFragment() {
        // Constructor público vacío requerido
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Inicialización de la vista
        rvHistory = view.findViewById(R.id.rvHistory);
        rvHistory.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new HistoryAdapter();
        rvHistory.setAdapter(adapter);

        // Inicialización del ViewModel
        historyViewModel = new ViewModelProvider(this).get(HistoryViewModel.class);

        // Suscripción reactiva mediante el patrón Observer
        historyViewModel.getWorkoutSummaries().observe(getViewLifecycleOwner(), summaries -> {
            if (summaries != null && adapter != null) {
                adapter.updateData(summaries);
            }
        });

        // Carga inicial
        historyViewModel.loadHistory();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (historyViewModel != null) {
            historyViewModel.loadHistory();
        }
    }
}
