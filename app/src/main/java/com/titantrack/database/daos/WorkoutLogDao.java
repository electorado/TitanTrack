package com.titantrack.database.daos;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.titantrack.models.WorkoutLog;
import java.util.List;

@Dao
public interface WorkoutLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertWorkoutLog(WorkoutLog workoutLog);

    @Query("SELECT * FROM workout_logs WHERE user_id = :userId ORDER BY timestamp DESC")
    List<WorkoutLog> getLogsByUserId(long userId);

    @Query("SELECT * FROM workout_logs WHERE exercise_id = :exerciseId ORDER BY timestamp DESC")
    List<WorkoutLog> getLogsByExerciseId(long exerciseId);
}