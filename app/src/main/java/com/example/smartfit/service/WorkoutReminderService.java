package com.example.smartfit.service;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;
import androidx.annotation.Nullable;

/**
 * SERVICE - Background service for workout reminders
 *
 * Demonstrates:
 * - Service lifecycle (onCreate, onStartCommand, onDestroy)
 * - Context usage (this vs getApplicationContext())
 * - Running background tasks
 */
public class WorkoutReminderService extends Service {

    private static final String TAG = "WorkoutReminderService";
    private boolean isServiceRunning = false;

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "onCreate() - Service created");

        // this: refers to this Service instance
        // getApplicationContext(): refers to entire application context
        Log.d(TAG, "Service context: " + this);
        Log.d(TAG, "Application context: " + getApplicationContext());
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "onStartCommand() - Service started");

        isServiceRunning = true;

        // Get data from intent
        if (intent != null) {
            String action = intent.getAction();
            Log.d(TAG, "Service action: " + action);
        }

        // START_STICKY: Service will be recreated if killed by system
        // START_NOT_STICKY: Service won't be recreated
        // START_REDELIVER_INTENT: Service recreated with same intent
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy() - Service destroyed");
        isServiceRunning = false;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        // Return null for unbound service
        // Return IBinder for bound service
        return null;
    }

    /**
     * EXPLANATION: this vs getApplicationContext()
     *
     * 1. this:
     *    - Refers to current Service instance
     *    - Tied to Service lifecycle
     *    - Dies when Service is destroyed
     *    - Use for: Service-specific operations
     *
     * 2. getApplicationContext():
     *    - Refers to entire Application context
     *    - Lives as long as application lives
     *    - Survives Activity/Service destruction
     *    - Use for: Long-lived operations, singletons
     *
     * Example:
     * - Use 'this' for showing notifications from this service
     * - Use 'getApplicationContext()' for database operations that outlive service
     */
}