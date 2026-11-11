package com.titantrack.database.daos;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.titantrack.models.WorkoutLog;
import com.titantrack.models.WorkoutSessionSummary;

import java.util.List;

@Dao
public interface WorkoutLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertWorkoutLog(WorkoutLog workoutLog);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAllLogs(List<WorkoutLog> workoutLogs);

    @Query("SELECT * FROM workout_logs WHERE user_id = :userId ORDER BY timestamp DESC")
    List<WorkoutLog> getLogsByUserId(long userId);

    @Query("SELECT * FROM workout_logs WHERE exercise_id = :exerciseId ORDER BY timestamp DESC")
    List<WorkoutLog> getLogsByExerciseId(long exerciseId);

    // Consulta de agregación para el Historial (agrupada por fecha/sesión)
    @Query("SELECT timestamp AS session_timestamp, " +
            "SUM(weight_used * completed_reps) AS total_volume, " +
            "COUNT(id) AS total_sets " +
            "FROM workout_logs " +
            "WHERE user_id = :userId " +
            "GROUP BY timestamp " +
            "ORDER BY timestamp DESC")
    List<WorkoutSessionSummary> getWorkoutSummariesByUser(long userId);

    // Consulta para calcular el volumen total acumulado histórico del usuario
    @Query("SELECT COALESCE(SUM(weight_used * completed_reps), 0.0) FROM workout_logs WHERE user_id = :userId")
    double getTotalVolumeLifted(long userId);
}