package com.titantrack.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.titantrack.R;
import com.titantrack.adapters.ExcerciseAdapter;
import com.titantrack.models.MockDataProvider;

public class RoutinesFragment extends Fragment {

    private RecyclerView rvExercises;
    private ExcerciseAdapter excerciseAdapter;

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

        rvExercises = view.findViewById(R.id.rv_exercises);

        // Optimización de renderizado cuando la lista no altera sus dimensiones globales
        rvExercises.setHasFixedSize(true);

        // Disposición lineal vertical
        rvExercises.setLayoutManager(new LinearLayoutManager(requireContext()));

        // Inicialización y asignación del adaptador con el catálogo simulado
        excerciseAdapter = new ExcerciseAdapter(MockDataProvider.getExcercisesCatalog());
        rvExercises.setAdapter(excerciseAdapter);
    }
}