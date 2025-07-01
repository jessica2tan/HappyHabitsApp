package com.example.happyhabits.database; // Or a more appropriate package like com.example.happyhabits.util

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class DummyData {

    private static final String TAG = "DummyDataUtil";

    // Helper to convert your date strings to SQLite compatible format
    private static String formatTimestamp(String dateString) {
        try {
            // Define the input format based on your dummy data
            SimpleDateFormat inputSdf = new SimpleDateFormat("M/d/yy h:mma", Locale.US);
            inputSdf.setTimeZone(TimeZone.getTimeZone("UTC")); // Or your local timezone if that's what the dummy data implies
            Date date = inputSdf.parse(dateString);

            // Define the output format for SQLite (YYYY-MM-DD HH:MM:SS)
            SimpleDateFormat outputSdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            return outputSdf.format(date);
        } catch (ParseException e) {
            Log.e(TAG, "Error parsing date: " + dateString, e);
            // Fallback to current time or handle error as appropriate
            SimpleDateFormat outputSdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            return outputSdf.format(new Date());
        }
    }

    public static void populateDummyScores(HabitDbHelper dbHelper) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        Object[][] dummyScoresData = {
                // HabitID_FK, HabitName, Score, Explanation, Timestamp
                {3, "Water Consumption", 1, "", "7/1/25 7:30am"},
                {2, "Study Time Tracker", 2, "Got an outline done for my ethics paper", "7/1/25 3:00pm"},
                {1, "Happy Life Tracker", 2, "Had a GREAT day!  Met up with my best friend.", "7/1/25 6:00pm"},
                {1, "Happy Life Tracker", -2, "I had a difficult conversation with my older sibling, and I'm still fuming about it.", "7/2/25 6:00pm"},
                {1, "Happy Life Tracker", 0, "Typical work day - nothing too exciting or interesting", "7/3/25 6:00pm"},
                {1, "Happy Life Tracker", 1, "Had THE best sushi at Matsuhisa… but it was pretty expensive", "7/4/25 6:00pm"},
                {1, "Happy Life Tracker", -1, "Due to some traffic accidents, I made it late to class", "7/5/25 6:00pm"},
                {3, "Water Consumption", 1, "", "7/2/25 7:30am"},
                {3, "Water Consumption", 1, "", "7/2/25 8:30am"},
                {3, "Water Consumption", 1, "", "7/3/25 7:30am"},
                {3, "Water Consumption", 1, "", "7/3/25 8:30am"},
                {3, "Water Consumption", 1, "", "7/3/25 5:30pm"},
                {3, "Water Consumption", 1, "", "7/4/25 9:30am"},
                {3, "Water Consumption", 1, "", "7/4/25 11:30am"},
                {3, "Water Consumption", 1, "", "7/4/25 1:30pm"},
                {3, "Water Consumption", 1, "", "7/4/25 4:30pm"},
                {3, "Water Consumption", 1, "", "7/5/25 7:30am"},
                {3, "Water Consumption", 1, "", "7/5/25 10:30am"},
                {3, "Water Consumption", 1, "", "7/5/25 11:30am"},
                {3, "Water Consumption", 1, "", "7/5/25 1:30pm"},
                {3, "Water Consumption", 1, "", "7/5/25 5:30pm"},
                {2, "Study Time Tracker", 3, "Studied for my CS exam", "7/2/25 9:00am"},
                {2, "Study Time Tracker", 2, "Finished my the main points for my Ethics paper", "7/2/25 4:00pm"},
                {2, "Study Time Tracker", 2, "Finished my Math homework", "7/3/25 9:00am"},
                {2, "Study Time Tracker", 2, "Got through my cheat sheet for my CS exam", "7/3/25 4:00pm"},
                {2, "Study Time Tracker", 5, "Studied for my CS exam", "7/4/25 5:00pm"}, // Note: 2025 in timestamp
                {2, "Study Time Tracker", 3, "Finished my first draft of my Ethics paper", "7/5/25 2:00pm"}, // Note: 2025 in timestamp
                {2, "Study Time Tracker", 2, "Got through my Math homework", "7/5/25 4:00pm"}
        };

        db.beginTransaction();
        try {
            // Check if scores already exist to avoid duplicates if this method is called multiple times
            // This is a simple check; for production, you might need a more robust "first run" flag.
            if (isScoreTableEmpty(db)) {
                Log.d(TAG, "Score table is empty, populating dummy scores.");
                for (Object[] scoreData : dummyScoresData) {
                    ContentValues values = new ContentValues();
                    values.put(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_ID_FK, (Integer) scoreData[0]);
                    values.put(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_NAME, (String) scoreData[1]);
                    values.put(HabitContract.ScoreEntry.COLUMN_NAME_SCORE, (Integer) scoreData[2]);
                    values.put(HabitContract.ScoreEntry.COLUMN_NAME_EXPLANATION, (String) scoreData[3]);
                    values.put(HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP, formatTimestamp((String) scoreData[4]));

                    db.insert(HabitContract.ScoreEntry.TABLE_NAME, null, values);
                }
                db.setTransactionSuccessful();
                Log.d(TAG, "Dummy scores populated successfully.");
            } else {
                Log.d(TAG, "Score table already contains data. Skipping dummy score population.");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error populating dummy scores", e);
        } finally {
            db.endTransaction();
            // db.close(); // The helper will manage closing the db, or the calling context.
        }
    }

    private static boolean isScoreTableEmpty(SQLiteDatabase db) {
        // A try-with-resources statement ensures the Cursor is closed.
        try (android.database.Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + HabitContract.ScoreEntry.TABLE_NAME, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(0) == 0;
            }
        }
        return true; // Assume empty if query fails or cursor is null
    }

    // Optional: Method to clear all scores (for easy reset during testing)
    public static void clearAllScores(HabitDbHelper dbHelper) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(HabitContract.ScoreEntry.TABLE_NAME, null, null);
            db.setTransactionSuccessful();
            Log.d(TAG, "All scores cleared from score_table.");
        } catch (Exception e) {
            Log.e(TAG, "Error clearing scores", e);
        } finally {
            db.endTransaction();
            // db.close();
        }
    }
}