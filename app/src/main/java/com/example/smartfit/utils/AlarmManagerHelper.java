package com.example.smartfit.utils;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import com.example.smartfit.service.WorkoutReminderReceiver;
import java.util.Calendar;

/**
 * HELPER CLASS - Manages AlarmManager for scheduling reminders
 *
 * Demonstrates:
 * - AlarmManager usage
 * - Scheduling repeating tasks
 * - PendingIntent creation
 */
public class AlarmManagerHelper {

    private static final String TAG = "AlarmManagerHelper";
    private static final int ALARM_REQUEST_CODE = 100;

    /**
     * Schedule daily workout reminder at specific time
     *
     * @param context Application or Activity context
     * @param hour Hour of day (0-23)
     * @param minute Minute (0-59)
     */
    public static void scheduleDailyReminder(Context context, int hour, int minute) {
        // Get AlarmManager system service
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        if (alarmManager == null) {
            Log.e(TAG, "AlarmManager not available");
            return;
        }

        // Create intent for BroadcastReceiver
        Intent intent = new Intent(context, WorkoutReminderReceiver.class);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                ALARM_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Set alarm time
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(System.currentTimeMillis());
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        // If time has already passed today, schedule for tomorrow
        if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        // Schedule repeating alarm (every 24 hours)
        alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY,
                pendingIntent
        );

        Log.d(TAG, "Daily reminder scheduled at " + hour + ":" + minute);
    }

    /**
     * Cancel scheduled reminders
     */
    public static void cancelReminders(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        if (alarmManager != null) {
            Intent intent = new Intent(context, WorkoutReminderReceiver.class);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    ALARM_REQUEST_CODE,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            alarmManager.cancel(pendingIntent);
            Log.d(TAG, "Reminders cancelled");
        }
    }

    /**
     * CONTEXT USAGE EXPLANATION:
     *
     * In this helper class, we accept Context as parameter.
     *
     * When calling from Activity:
     *   AlarmManagerHelper.scheduleDailyReminder(this, 20, 0);
     *   - 'this' = Activity context
     *
     * When calling from Service:
     *   AlarmManagerHelper.scheduleDailyReminder(this, 20, 0);
     *   - 'this' = Service context
     *
     * When calling from Application:
     *   AlarmManagerHelper.scheduleDailyReminder(getApplicationContext(), 20, 0);
     *   - getApplicationContext() = Application context (recommended for alarms)
     *
     * BEST PRACTICE for AlarmManager:
     * Use getApplicationContext() because alarms should survive activity destruction
     */
}