package com.titantrack.utils;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import com.titantrack.R;
import com.titantrack.view.activities.DashboardActivity;

/**
 * Utilidad centralizada para la gestión de alertas y notificaciones locales (Push)
 * mediante NotificationManager y canales de notificación compatibles con Android 8.0+ (API 26+).
 */
public class NotificationHelper {

    public static final String CHANNEL_ID = "titantrack_training_reminders";
    private static final String CHANNEL_NAME = "Recordatorios de Entrenamiento";
    private static final String CHANNEL_DESC = "Alertas diarias para sesiones de entrenamiento en TitanTrack";
    private static final int NOTIFICATION_ID_DAILY = 1001;

    private NotificationHelper() {
        // Clase de utilidad estática
    }

    /**
     * Registra el canal de notificaciones en el sistema operativo (requerido en API 26+).
     */
    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription(CHANNEL_DESC);
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    /**
     * Dispara la notificación local con el recordatorio diario de entrenamiento.
     */
    public static void showDailyWorkoutReminder(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        createNotificationChannel(context);

        Intent intent = new Intent(context, DashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_nav_workout)
                .setContentTitle("TitanTrack Fitness")
                .setContentText("Es hora de tu entrenamiento diario")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.notify(NOTIFICATION_ID_DAILY, builder.build());
        }
    }
}
