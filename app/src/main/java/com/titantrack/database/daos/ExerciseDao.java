package com.titantrack.database.daos;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.titantrack.models.Exercise;
import java.util.List;

@Dao
public interface ExerciseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertExercise(Exercise exercise);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Exercise> exercises);

    @Query("SELECT * FROM exercises ORDER BY id ASC")
    List<Exercise> getAllExercises();

    @Query("SELECT * FROM exercises WHERE id = :exerciseId LIMIT 1")
    Exercise getExerciseById(long exerciseId);

    @Query("SELECT * FROM exercises WHERE muscle_group = :muscleGroup")
    List<Exercise> getExercisesByMuscleGroup(String muscleGroup);
}