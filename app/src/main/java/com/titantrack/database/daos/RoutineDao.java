package com.titantrack.database.daos;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.titantrack.models.Routine;
import java.util.List;

@Dao
public interface RoutineDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertRoutine(Routine routine);

    @Update
    void updateRoutine(Routine routine);

    @Delete
    void deleteRoutine(Routine routine);

    @Query("SELECT * FROM routines WHERE user_id = :userId ORDER BY id DESC")
    List<Routine> getRoutinesByUserId(long userId);

    @Query("SELECT * FROM routines ORDER BY id DESC")
    List<Routine> getAllRoutines();

    @Query("SELECT * FROM routines WHERE id = :routineId LIMIT 1")
    Routine getRoutineById(long routineId);
}
