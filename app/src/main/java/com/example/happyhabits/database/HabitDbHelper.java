package com.example.happyhabits.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.happyhabits.model.Habit;
import com.example.happyhabits.model.HabitScore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HabitDbHelper extends SQLiteOpenHelper {
    public static final int DATABASE_VERSION = 1;
    public static final String DATABASE_NAME = "HappyHabits.db";
    private static final String SQL_CREATE_HABIT_TABLE =
            "CREATE TABLE " + HabitContract.HabitEntry.TABLE_NAME + " (" +
                    HabitContract.HabitEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT," + // HabitID
                    HabitContract.HabitEntry.COLUMN_NAME_NAME + " TEXT NOT NULL," +
                    HabitContract.HabitEntry.COLUMN_NAME_VIZ + " TEXT NOT NULL," +
                    HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION + " TEXT," +
                    HabitContract.HabitEntry.COLUMN_NAME_GOAL + " TEXT)";
    private static final String SQL_CREATE_SCORE_TABLE =
            "CREATE TABLE " + HabitContract.ScoreEntry.TABLE_NAME + " (" +
                    HabitContract.ScoreEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT," + // ScoreID
                    HabitContract.ScoreEntry.COLUMN_NAME_HABIT_ID_FK + " INTEGER NOT NULL," +
                    HabitContract.ScoreEntry.COLUMN_NAME_HABIT_NAME + " TEXT," + // Denormalized
                    HabitContract.ScoreEntry.COLUMN_NAME_SCORE + " INTEGER NOT NULL," +
                    HabitContract.ScoreEntry.COLUMN_NAME_EXPLANATION + " TEXT," +
                    HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP + " TEXT NOT NULL," +
                    "FOREIGN KEY(" + HabitContract.ScoreEntry.COLUMN_NAME_HABIT_ID_FK + ") REFERENCES " +
                    HabitContract.HabitEntry.TABLE_NAME + "(" + HabitContract.HabitEntry._ID + ") ON DELETE CASCADE)";
    private static final String SQL_DELETE_HABIT_TABLE =
            "DROP TABLE IF EXISTS " + HabitContract.HabitEntry.TABLE_NAME;
    private static final String SQL_DELETE_SCORE_TABLE =
            "DROP TABLE IF EXISTS " + HabitContract.ScoreEntry.TABLE_NAME;
    public HabitDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_HABIT_TABLE);
        db.execSQL(SQL_CREATE_SCORE_TABLE);
        Log.d("HabitDbHelper", "Database tables created.");
        populateInitialHabits(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // This database is only a cache for online data, so its upgrade policy is
        // to simply to discard the data and start over
        db.execSQL(SQL_DELETE_SCORE_TABLE);
        db.execSQL(SQL_DELETE_HABIT_TABLE);
        onCreate(db);
        Log.d("HabitDbHelper", "Database upgraded from version " + oldVersion + " to " + newVersion);
    }

    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        onUpgrade(db, oldVersion, newVersion);
    }

    private void populateInitialHabits(SQLiteDatabase db) {
        db.beginTransaction();
        try {
            // Habit 1
            ContentValues habit1Values = new ContentValues();
            habit1Values.put(HabitContract.HabitEntry._ID, 1); // Explicitly setting ID
            habit1Values.put(HabitContract.HabitEntry.COLUMN_NAME_NAME, "Happy Life Tracker");
            habit1Values.put(HabitContract.HabitEntry.COLUMN_NAME_VIZ, "line");
            habit1Values.put(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION, "Using Jim Collin's method, this tracks your best and most difficult day on a scale from -2 to 2 (-2, -1, 0, 1, 2)");
            habit1Values.put(HabitContract.HabitEntry.COLUMN_NAME_GOAL, "Increasingly have more 'positive' days than 'negative' days over a long period of time");
            db.insert(HabitContract.HabitEntry.TABLE_NAME, null, habit1Values);

            // Habit 2
            ContentValues habit2Values = new ContentValues();
            habit2Values.put(HabitContract.HabitEntry._ID, 2); // Explicitly setting ID
            habit2Values.put(HabitContract.HabitEntry.COLUMN_NAME_NAME, "Study Time Tracker");
            habit2Values.put(HabitContract.HabitEntry.COLUMN_NAME_VIZ, "bar");
            habit2Values.put(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION, "This tracks how many minutes per day a user can dedicate towards studying");
            habit2Values.put(HabitContract.HabitEntry.COLUMN_NAME_GOAL, "During the school year, a user can see the days and how much they've studied");
            db.insert(HabitContract.HabitEntry.TABLE_NAME, null, habit2Values);

            // Habit 3
            ContentValues habit3Values = new ContentValues();
            habit3Values.put(HabitContract.HabitEntry._ID, 3); // Explicitly setting ID
            habit3Values.put(HabitContract.HabitEntry.COLUMN_NAME_NAME, "Water Consumption");
            habit3Values.put(HabitContract.HabitEntry.COLUMN_NAME_VIZ, "bar");
            habit3Values.put(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION, "Track the amount of water on a daily basis");
            habit3Values.put(HabitContract.HabitEntry.COLUMN_NAME_GOAL, "Maintain a steady average of 3-4 bottles of water per day");
            db.insert(HabitContract.HabitEntry.TABLE_NAME, null, habit3Values);

            db.setTransactionSuccessful();
            Log.d("HabitDbHelper", "Initial habits populated.");
        } finally {
            db.endTransaction();
        }
    }

    // Helper Methods for Habits

    public long insertHabit(String name, String viz, String description, String goal) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(HabitContract.HabitEntry.COLUMN_NAME_NAME, name);
        values.put(HabitContract.HabitEntry.COLUMN_NAME_VIZ, viz);
        values.put(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION, description);
        values.put(HabitContract.HabitEntry.COLUMN_NAME_GOAL, goal);
        long newRowId = db.insert(HabitContract.HabitEntry.TABLE_NAME, null, values);
        return newRowId;
    }

    public List<Habit> getAllHabits() {
        List<Habit> habits = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                HabitContract.HabitEntry.TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                HabitContract.HabitEntry._ID + " ASC"
        );

        while (cursor.moveToNext()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry._ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_NAME));
            String viz = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_VIZ));
            String description = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION));
            String goal = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_GOAL));
            habits.add(new Habit(id, name, viz, description, goal));
        }
        cursor.close();
        return habits;
    }

    // Helper Methods for Scores

    public long insertScore(int habitIdFk, String habitName, int score, String explanation) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_ID_FK, habitIdFk);
        values.put(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_NAME, habitName);
        values.put(HabitContract.ScoreEntry.COLUMN_NAME_SCORE, score);
        values.put(HabitContract.ScoreEntry.COLUMN_NAME_EXPLANATION, explanation);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        String timestamp = sdf.format(new Date());
        values.put(HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP, timestamp);

        long newRowId = db.insert(HabitContract.ScoreEntry.TABLE_NAME, null, values);
        return newRowId;
    }

    public List<HabitScore> getScoresForHabit(int habitIdFk) {
        List<HabitScore> scores = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = HabitContract.ScoreEntry.COLUMN_NAME_HABIT_ID_FK + " = ?";
        String[] selectionArgs = { String.valueOf(habitIdFk) };
        String sortOrder = HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP + " DESC";

        Cursor cursor = db.query(
                HabitContract.ScoreEntry.TABLE_NAME,
                null,
                selection,
                selectionArgs,
                null,
                null,
                sortOrder
        );

        while(cursor.moveToNext()) {
            int scoreId = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry._ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_NAME));
            int scoreValue = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_SCORE));
            String explanation = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_EXPLANATION));
            String timestamp = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP));
            scores.add(new HabitScore(scoreId, habitIdFk, name, scoreValue, explanation, timestamp));
        }
        cursor.close();
        return scores;
    }
}