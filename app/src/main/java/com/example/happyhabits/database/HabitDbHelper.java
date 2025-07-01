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
    public static final int DATABASE_VERSION = 2; // Make sure this is incremented
    public static final String DATABASE_NAME = "HappyHabits.db";

    // Corrected SQL_CREATE_HABIT_TABLE
    private static final String SQL_CREATE_HABIT_TABLE =
            "CREATE TABLE " + HabitContract.HabitEntry.TABLE_NAME + " (" +
                    HabitContract.HabitEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    HabitContract.HabitEntry.COLUMN_NAME_NAME + " TEXT NOT NULL," +
                    HabitContract.HabitEntry.COLUMN_NAME_VIZ + " TEXT NOT NULL," +
                    HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION + " TEXT," +
                    HabitContract.HabitEntry.COLUMN_NAME_GOAL + " TEXT," + // <<< ADDED COMMA HERE
                    HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME + " TEXT)"; // <<< CORRECTED

    private static final String SQL_CREATE_SCORE_TABLE =
            "CREATE TABLE " + HabitContract.ScoreEntry.TABLE_NAME + " (" +
                    HabitContract.ScoreEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    HabitContract.ScoreEntry.COLUMN_NAME_HABIT_ID_FK + " INTEGER NOT NULL," +
                    HabitContract.ScoreEntry.COLUMN_NAME_HABIT_NAME + " TEXT," +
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

    // --- ADDED MISSING onCreate METHOD ---
    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d("HabitDbHelper", "Creating tables for version: " + DATABASE_VERSION);
        db.execSQL(SQL_CREATE_HABIT_TABLE);
        db.execSQL(SQL_CREATE_SCORE_TABLE);
        Log.d("HabitDbHelper", "Database tables created.");
        populateInitialHabits(db); // Call populateInitialHabits here
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d("HabitDbHelper", "Upgrading database from version " + oldVersion + " to " + newVersion);
        if (oldVersion < 2) { // Check if upgrading from a version before the image column was added
            String alterTableSQL = "ALTER TABLE " + HabitContract.HabitEntry.TABLE_NAME +
                    " ADD COLUMN " + HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME + " TEXT";
            try {
                db.execSQL(alterTableSQL);
                Log.d("HabitDbHelper", "Column " + HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME + " added to " + HabitContract.HabitEntry.TABLE_NAME);

                // Optional: Populate new column for existing rows if needed
                // ContentValues defaultImageValues = new ContentValues();
                // defaultImageValues.put(HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME, "default_icon"); // ensure default_icon.png exists
                // db.update(HabitContract.HabitEntry.TABLE_NAME, defaultImageValues, null, null);
                // Log.d("HabitDbHelper", "Populated existing rows with default image name.");

            } catch (Exception e) {
                Log.e("HabitDbHelper", "Error upgrading database by adding column: " + e.getMessage());
                // If ALTER fails, you might fall back to dropping and recreating,
                // but this will lose data. For development, this might be acceptable.
                // db.execSQL(SQL_DELETE_SCORE_TABLE);
                // db.execSQL(SQL_DELETE_HABIT_TABLE);
                // onCreate(db);
            }
        }
        // If you had a version 3, you would add:
        // if (oldVersion < 3) { /* changes for version 3 */ }
    }

    // --- REMOVED DUPLICATE onDowngrade ---
    // The onDowngrade that calls onUpgrade is usually not what you want.
    // A simple destructive downgrade is often:
    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w("HabitDbHelper", "Downgrading database from version " + oldVersion + " to " + newVersion + ". This will clear all data.");
        db.execSQL(SQL_DELETE_SCORE_TABLE);
        db.execSQL(SQL_DELETE_HABIT_TABLE);
        onCreate(db); // Recreate tables with the new (lower) version schema (though this usually means the latest schema)
    }


    private void populateInitialHabits(SQLiteDatabase db) {
        db.beginTransaction();
        try {
            // Habit 1
            ContentValues habit1Values = new ContentValues();
            // Let _ID be auto-incremented by SQLite, don't set it manually unless you have a specific reason
            // habit1Values.put(HabitContract.HabitEntry._ID, 1);
            habit1Values.put(HabitContract.HabitEntry.COLUMN_NAME_NAME, "Happy Life Tracker");
            habit1Values.put(HabitContract.HabitEntry.COLUMN_NAME_VIZ, "line");
            habit1Values.put(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION, "Using Jim Collin's method, this tracks your best and most difficult day on a scale from -2 to 2 (-2, -1, 0, 1, 2)");
            habit1Values.put(HabitContract.HabitEntry.COLUMN_NAME_GOAL, "Increasingly have more 'positive' days than 'negative' days over a long period of time");
            habit1Values.put(HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME, "icn_happy_face"); // Use valid resource names (e.g., ic_happy_face)
            db.insert(HabitContract.HabitEntry.TABLE_NAME, null, habit1Values);

            // Habit 2
            ContentValues habit2Values = new ContentValues();
            habit2Values.put(HabitContract.HabitEntry.COLUMN_NAME_NAME, "Study Time Tracker");
            habit2Values.put(HabitContract.HabitEntry.COLUMN_NAME_VIZ, "bar");
            habit2Values.put(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION, "This tracks how many minutes per day a user can dedicate towards studying");
            habit2Values.put(HabitContract.HabitEntry.COLUMN_NAME_GOAL, "During the school year, a user can see the days and how much they've studied");
            habit2Values.put(HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME, "icn_study_books"); // Use valid resource names
            db.insert(HabitContract.HabitEntry.TABLE_NAME, null, habit2Values);

            // Habit 3
            ContentValues habit3Values = new ContentValues();
            habit3Values.put(HabitContract.HabitEntry.COLUMN_NAME_NAME, "Water Consumption");
            habit3Values.put(HabitContract.HabitEntry.COLUMN_NAME_VIZ, "bar");
            habit3Values.put(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION, "Track the amount of water on a daily basis");
            habit3Values.put(HabitContract.HabitEntry.COLUMN_NAME_GOAL, "Maintain a steady average of 3-4 bottles of water per day");
            habit3Values.put(HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME, "icn_heart"); // Use valid resource names
            db.insert(HabitContract.HabitEntry.TABLE_NAME, null, habit3Values);

            db.setTransactionSuccessful();
            Log.d("HabitDbHelper", "Initial habits populated.");
        } finally {
            db.endTransaction();
        }
    }

    // Helper Methods for Habits

    // --- UPDATED insertHabit METHOD ---
    public long insertHabit(String name, String viz, String description, String goal, String imageResourceName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(HabitContract.HabitEntry.COLUMN_NAME_NAME, name);
        values.put(HabitContract.HabitEntry.COLUMN_NAME_VIZ, viz);
        values.put(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION, description);
        values.put(HabitContract.HabitEntry.COLUMN_NAME_GOAL, goal);
        values.put(HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME, imageResourceName); // Add image name
        long newRowId = db.insert(HabitContract.HabitEntry.TABLE_NAME, null, values);
        Log.d("HabitDbHelper", "Inserted habit: " + name + " with image: " + imageResourceName + ", Row ID: " + newRowId);
        return newRowId;
    }

    // --- UPDATED getAllHabits METHOD ---
    public List<Habit> getAllHabits() {
        List<Habit> habits = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null; // Initialize to null
        try {
            cursor = db.query(
                    HabitContract.HabitEntry.TABLE_NAME,
                    null, // Get all columns
                    null,
                    null,
                    null,
                    null,
                    HabitContract.HabitEntry._ID + " ASC"
            );

            if (cursor != null) {
                while (cursor.moveToNext()) {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry._ID));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_NAME));
                    String viz = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_VIZ));
                    String description = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION));
                    String goal = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_GOAL));
                    // Get image resource name, provide a default if it's null in the DB for some reason
                    String imageResourceName = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME));
                    if (imageResourceName == null) {
                        imageResourceName = "default_icon"; // A fallback default icon name
                    }
                    habits.add(new Habit(id, name, viz, description, goal, imageResourceName)); // Pass image name
                }
            }
        } catch (Exception e) {
            Log.e("HabitDbHelper", "Error while trying to get habits from database", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return habits;
    }

    // Helper Methods for Scores (No changes needed here for the image feature)

    public long insertScore(int habitIdFk, String habitName, int score, String explanation) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_ID_FK, habitIdFk);
        values.put(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_NAME, habitName); // Denormalized name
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
        Cursor cursor = null; // Initialize to null

        try {
            cursor = db.query(
                    HabitContract.ScoreEntry.TABLE_NAME,
                    null, // Get all columns
                    selection,
                    selectionArgs,
                    null,
                    null,
                    sortOrder
            );

            if (cursor != null) {
                while(cursor.moveToNext()) {
                    int scoreId = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry._ID));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_NAME));
                    int scoreValue = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_SCORE));
                    String explanation = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_EXPLANATION));
                    String timestamp = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP));
                    scores.add(new HabitScore(scoreId, habitIdFk, name, scoreValue, explanation, timestamp));
                }
            }
        } catch (Exception e) {
            Log.e("HabitDbHelper", "Error while trying to get scores for habit from database", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return scores;
    }
}