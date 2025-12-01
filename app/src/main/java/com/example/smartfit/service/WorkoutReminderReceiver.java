package com.example.smartfit.service;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import com.example.smartfit.R;
import com.example.smartfit.view.HomeActivity;

/**
 * BROADCAST RECEIVER - Receives scheduled alarms and shows notifications
 *
 * Demonstrates:
 * - BroadcastReceiver implementation
 * - Notification creation
 * - Context usage in receiver
 */
public class WorkoutReminderReceiver extends BroadcastReceiver {

    private static final String TAG = "WorkoutReminderReceiver";
    private static final String CHANNEL_ID = "workout_reminders";
    private static final int NOTIFICATION_ID = 1001;

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "onReceive() - Alarm triggered");

        /**
         * IMPORTANT: In BroadcastReceiver, we receive Context as parameter
         * - We don't use 'this' (receiver instance)
         * - We use 'context' parameter (can be activity or application context)
         */

        // Show workout reminder notification
        showWorkoutReminder(context);
    }

    private void showWorkoutReminder(Context context) {
        // Create notification channel (required for Android 8.0+)
        createNotificationChannel(context);

        // Create intent to open app when notification is tapped
        Intent intent = new Intent(context, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE
        );

        // Build notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_home) // Use your app icon
                .setContentTitle("SmartFit Reminder")
                .setContentText("Time for your workout! 💪")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        // Show notification
        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (notificationManager != null) {
            notificationManager.notify(NOTIFICATION_ID, builder.build());
            Log.d(TAG, "Notification shown successfully");
        }
    }

    private void createNotificationChannel(Context context) {
        // Only needed for Android 8.0 (API 26) and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Workout Reminders";
            String description = "Daily workout reminder notifications";
            int importance = NotificationManager.IMPORTANCE_HIGH;

            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager =
                    context.getSystemService(NotificationManager.class);

            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }
}