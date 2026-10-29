package com.titantrack.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.titantrack.database.daos.ExerciseDao;
import com.titantrack.database.daos.RoutineDao;
import com.titantrack.database.daos.UserDao;
import com.titantrack.database.daos.WorkoutLogDao;
import com.titantrack.models.Exercise;
import com.titantrack.models.MockDataProvider;
import com.titantrack.models.Routine;
import com.titantrack.models.User;
import com.titantrack.models.WorkoutLog;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {User.class, Routine.class, Exercise.class, WorkoutLog.class},
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "titantrack_database.db";
    private static volatile AppDatabase instance;

    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public abstract UserDao userDao();
    public abstract RoutineDao routineDao();
    public abstract ExerciseDao exerciseDao();
    public abstract WorkoutLogDao workoutLogDao();

    public static AppDatabase getInstance(final Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DATABASE_NAME
                            )
                            .addCallback(roomDatabaseCallback)
                            .build();
                }
            }
        }
        return instance;
    }

    private static final RoomDatabase.Callback roomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);

            // Inserción síncrona directa sobre SQLite para garantizar el usuario con id=1
            ContentValues userValues = new ContentValues();
            userValues.put("id", 1L);
            userValues.put("name", "Demo Athlete");
            userValues.put("email", "demo@titantrack.com");
            userValues.put("password_hash", "paSSword#123");
            userValues.put("unit_system", "metric");
            userValues.put("created_at", System.currentTimeMillis());
            db.insert("users", SQLiteDatabase.CONFLICT_REPLACE, userValues);

            // Poblado asíncrono del catálogo de ejercicios
            databaseWriteExecutor.execute(() -> {
                AppDatabase database = instance;
                if (database != null) {
                    database.exerciseDao().insertAll(MockDataProvider.getExcercisesCatalog());
                }
            });
        }
    };
}