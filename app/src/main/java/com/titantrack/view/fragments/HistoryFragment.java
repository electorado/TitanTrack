package com.titantrack.view.fragments;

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
import com.titantrack.view.adapters.HistoryAdapter;
import com.titantrack.database.AppDatabase;
import com.titantrack.models.WorkoutSessionSummary;

import java.util.List;

public class HistoryFragment extends Fragment {

    private RecyclerView rvHistory;
    private HistoryAdapter adapter;
    private AppDatabase db;
    private final long currentUserId = 1L; // ID por defecto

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

        db = AppDatabase.getInstance(requireContext());
        rvHistory = view.findViewById(R.id.rvHistory);
        rvHistory.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new HistoryAdapter();
        rvHistory.setAdapter(adapter);

        loadHistoryData();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadHistoryData();
    }

    private void loadHistoryData() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<WorkoutSessionSummary> summaries = db.workoutLogDao().getWorkoutSummariesByUser(currentUserId);
            if (isAdded() && getActivity() != null) {
                getActivity().runOnUiThread(() -> adapter.updateData(summaries));
            }
        });
    }
}
