package com.titantrack.database;

import android.content.Context;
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

    // Executor secundario para transacciones fuera del hilo de la UI
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    // Métodos abstractos para obtener los DAOs
    public abstract UserDao userDao();
    public abstract RoutineDao routineDao();
    public abstract ExerciseDao exerciseDao();
    public abstract WorkoutLogDao workoutLogDao();

    // Singleton sincronizado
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

    // Callback de población inicial (Seeding)
    private static final RoomDatabase.Callback roomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                if (instance != null) {
                    ExerciseDao exerciseDao = instance.exerciseDao();
                    // Inserción masiva del catálogo de ejercicios inicial
                    exerciseDao.insertAll(MockDataProvider.getExcercisesCatalog());
                }
            });
        }
    };
}