package com.example.happyhabits.alarms; // Correct package

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.example.happyhabits.HomeActivity;
import com.example.happyhabits.R; // For notification icon
// Import AddDataActivity if you want to navigate there specifically for a habit
import com.example.happyhabits.AddDataActivity;


public class AlarmReceiver extends BroadcastReceiver {

    private static final String TAG = "AlarmReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "Alarm received!");

        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Retrieve data from the intent (set in HabitAlarmScheduler)
        int reminderId = intent.getIntExtra(HabitAlarmScheduler.REMINDER_ID_EXTRA, 0); // Default 0 if not found
        String title = intent.getStringExtra(HabitAlarmScheduler.REMINDER_TITLE_EXTRA);
        String message = intent.getStringExtra(HabitAlarmScheduler.REMINDER_MESSAGE_EXTRA);
        long habitId = intent.getLongExtra(HabitAlarmScheduler.HABIT_ID_EXTRA, -1L); // Default -1 if not found

        if (title == null || message == null) {
            Log.e(TAG, "AlarmReceiver: Title or message is null. Using default. Reminder ID: " + reminderId);
            title = "Habit Reminder"; // Fallback title
            message = "Time to check in on your habit!"; // Fallback message
        } else {
            Log.d(TAG, "AlarmReceiver - Received: ID=" + reminderId + ", Title='" + title + "', Message='" + message + "', HabitID=" + habitId);
        }

        // --- Create an intent that will open your app when the notification is tapped ---
        Intent notificationTapIntent;
        if (habitId != -1L) {
            // If a specific habitId is provided, navigate to AddDataActivity (or your detail screen)
            // pre-selecting that habit.
            Log.d(TAG, "Creating intent to open AddDataActivity for habit ID: " + habitId);
            notificationTapIntent = new Intent(context, AddDataActivity.class);
            notificationTapIntent.putExtra(AddDataActivity.EXTRA_SELECTED_HABIT_ID, (int) habitId); // Cast to int if AddDataActivity expects int
            // Ensure AddDataActivity handles this extra to pre-select the habit.
        } else {
            // Default: open the MainActivity (or your main screen)
            Log.d(TAG, "Creating intent to open MainActivity (default).");
            notificationTapIntent = new Intent(context, HomeActivity.class);
        }
        notificationTapIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        // Using reminderId as part of the requestCode to ensure PendingIntent uniqueness per notification.
        // This is important if you have multiple notifications and want their tap actions to be distinct.
        int pendingIntentRequestCode = reminderId + (int)System.currentTimeMillis(); // Make it reasonably unique

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent pendingActivityIntent = PendingIntent.getActivity(context, pendingIntentRequestCode,
                notificationTapIntent, flags);


        // --- Build the notification ---
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, HabitAlarmScheduler.DEFAULT_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground) // REPLACE with your actual notification icon
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH) // Or PRIORITY_DEFAULT
                .setContentIntent(pendingActivityIntent) // Set the intent that will fire when the user taps the notification
                .setAutoCancel(true); // Automatically removes the notification when the user taps it

        // Show the notification
        // Use the reminderId as the notification ID. This allows you to update or cancel this specific notification later if needed.
        if (notificationManager != null) {
            try {
                notificationManager.notify(reminderId, builder.build());
                Log.i(TAG, "Notification shown for reminderId: " + reminderId);
            } catch (Exception e) {
                Log.e(TAG, "Error showing notification for reminderId: " + reminderId, e);
            }
        } else {
            Log.e(TAG, "NotificationManager was null, cannot show notification for reminderId: " + reminderId);
        }

        // **IMPORTANT for true MONTHLY repeating or complex schedules:**
        // If this alarm was for a monthly schedule (or any schedule that `AlarmManager.setRepeating`
        // doesn't handle precisely), you would calculate the next alarm time here and
        // use HabitAlarmScheduler to schedule the *next single exact alarm*.
        // Example (Conceptual - you'd need to flesh out the logic for monthly):
        // if (isMonthlyAlarm(reminderId)) { // You'd need a way to identify monthly alarms
        //     Calendar nextAlarmTime = calculateNextMonthlyOccurrence(dayOfMonth, hour, minute);
        //     HabitAlarmScheduler scheduler = new HabitAlarmScheduler(context);
        //     scheduler.scheduleMonthlyAlarm(reminderId, nextAlarmTime.get(Calendar.DAY_OF_MONTH), ..., title, message, habitId);
        //     Log.d(TAG, "Rescheduled monthly alarm for ID: " + reminderId);
        // }
    }
}
