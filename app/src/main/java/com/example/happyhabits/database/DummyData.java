package com.example.happyhabits.database;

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

    private static String formatTimestamp(String dateString) {
        try {
            SimpleDateFormat inputSdf = new SimpleDateFormat("M/d/yy h:mma", Locale.US);
            inputSdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date date = inputSdf.parse(dateString);
            SimpleDateFormat outputSdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            return outputSdf.format(date);
        } catch (ParseException e) {
            Log.e(TAG, "Error parsing date: " + dateString, e);
            SimpleDateFormat outputSdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            return outputSdf.format(new Date());
        }
    }

    public static void populateDummyScores(HabitDbHelper dbHelper) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        Object[][] dummyScoresData = {
                {3, "Water Consumption", 1, "", "7/25/25 7:30am"},
                {2, "Study Time Tracker", 2, "Got an outline done for my ethics paper", "7/25/25 3:00pm"},
                {1, "Happy Life Tracker", 2, "I got to teach my favorite students today, Jessica and Stephen.  They sat in the front row, and were super engaged as always.", "7/22/25 6:00pm"},
                {1, "Happy Life Tracker", 0, "Typical work day - nothing too exciting or interesting", "7/23/25 6:00pm"},
                {1, "Happy Life Tracker", 2, "I got to teach my favorite students today, Jessica and Stephen.  They ask THE BEST questions!!", "7/24/25 6:00pm"},
                {1, "Happy Life Tracker", -2, "I had a difficult conversation with a student today, and I feel really bad about their situation", "7/25/25 6:00pm"},
                {1, "Happy Life Tracker", 1, "Had THE best sushi at Matsuhisa… but it was pretty expensive", "7/26/25 6:00pm"},
                {1, "Happy Life Tracker", 2, "Just finished grading my FAVORITE students' (Jessica & Stephen) homework - 110% for both!! They're so smart!!", "7/27/25 6:00pm"},
                {1, "Happy Life Tracker", -1, "Due to some traffic accidents, I was late to office hours", "7/28/25 6:00pm"},
                {1, "Happy Life Tracker", 2, "Jessica and Stephen, my FAVORITE students are presenting their project today.  SO EXCITED!!!", "7/29/25 6:00pm"},
                {3, "Water Consumption", 1, "", "7/26/25 7:30am"},
                {3, "Water Consumption", 2, "", "7/26/25 8:30am"},
                {3, "Water Consumption", 3, "", "7/27/25 7:30am"},
                {3, "Water Consumption", 4, "", "7/27/25 8:30am"},
                {3, "Water Consumption", 5, "", "7/27/25 5:30pm"},
                {3, "Water Consumption", 4, "", "7/28/25 9:30am"},
                {3, "Water Consumption", 3, "", "7/28/25 11:30am"},
                {3, "Water Consumption", 2, "", "7/28/25 1:30pm"},
                {3, "Water Consumption", 1, "", "7/28/25 4:30pm"},
                {3, "Water Consumption", 2, "", "7/29/25 7:30am"},
                {3, "Water Consumption", 3, "", "7/29/25 10:30am"},
                {3, "Water Consumption", 4, "", "7/29/25 11:30am"},
                {3, "Water Consumption", 5, "", "7/29/25 1:30pm"},
                {3, "Water Consumption", 4, "", "7/29/25 5:30pm"},
                {2, "Study Time Tracker", 3, "Studied for my CS exam", "7/26/25 9:00am"},
                {2, "Study Time Tracker", 2, "Finished my the main points for my Ethics paper", "7/26/25 4:00pm"},
                {2, "Study Time Tracker", 2, "Finished my Math homework", "7/27/25 9:00am"},
                {2, "Study Time Tracker", 2, "Got through my cheat sheet for my CS exam", "7/27/25 4:00pm"},
                {2, "Study Time Tracker", 5, "Studied for my CS exam", "7/28/25 5:00pm"},
                {2, "Study Time Tracker", 3, "Finished my first draft of my Ethics paper", "7/29/25 2:00pm"},
                {2, "Study Time Tracker", 2, "Got through my Math homework", "7/29/25 4:00pm"}
        };

        db.beginTransaction();
        try {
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
        }
    }

    private static boolean isScoreTableEmpty(SQLiteDatabase db) {
        try (android.database.Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + HabitContract.ScoreEntry.TABLE_NAME, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(0) == 0;
            }
        }
        return true;
    }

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

        }
    }
}