package com.example.happyhabits.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.provider.BaseColumns;
import android.util.Log;

import com.example.happyhabits.model.Habit;
import com.example.happyhabits.model.HabitScore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HabitDbHelper extends SQLiteOpenHelper {
    // IMPORTANT: Increment this if you are making schema changes like renaming a column
    // Assuming version 2 was for IMAGE_RESOURCE_NAME. Now we go to 3 for IconColor.
    public static final int DATABASE_VERSION = 3;
    public static final String DATABASE_NAME = "HappyHabits.db";
    private static final String TAG = "HabitDbHelper";

    // SQL_CREATE_HABIT_TABLE
    // HabitContract.HabitEntry.COLUMN_NAME_VIZ now resolves to "IconColor"
    // This definition is correct for NEW installations.
    private static final String SQL_CREATE_HABIT_TABLE =
            "CREATE TABLE " + HabitContract.HabitEntry.TABLE_NAME + " (" +
                    HabitContract.HabitEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT," + // Using _ID as standard PK
                    HabitContract.HabitEntry.COLUMN_NAME_NAME + " TEXT NOT NULL," +
                    HabitContract.HabitEntry.COLUMN_NAME_VIZ + " TEXT," + // This will be the "IconColor" column. Making it nullable.
                    HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION + " TEXT," +
                    HabitContract.HabitEntry.COLUMN_NAME_GOAL + " TEXT," +
                    HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME + " TEXT)";

    // SQL_CREATE_SCORE_TABLE
    private static final String SQL_CREATE_SCORE_TABLE =
            "CREATE TABLE " + HabitContract.ScoreEntry.TABLE_NAME + " (" +
                    HabitContract.ScoreEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT," + // Using _ID as standard PK
                    HabitContract.ScoreEntry.COLUMN_NAME_HABIT_ID_FK + " INTEGER NOT NULL," + // Foreign key to habit_table._ID
                    HabitContract.ScoreEntry.COLUMN_NAME_HABIT_NAME + " TEXT," + // Denormalized: habit name stored in score table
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
        Log.d(TAG, "Creating tables for version: " + DATABASE_VERSION);
        db.execSQL(SQL_CREATE_HABIT_TABLE);
        db.execSQL(SQL_CREATE_SCORE_TABLE);
        Log.d(TAG, "Database tables created.");
        populateInitialHabits(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d(TAG, "Upgrading database from version " + oldVersion + " to " + newVersion);

        // Iteratively apply upgrades
        if (oldVersion < 2) {
            // Upgrade path from version 1 to 2 (adding IMAGE_RESOURCE_NAME)
            String alterTableAddImageSQL = "ALTER TABLE " + HabitContract.HabitEntry.TABLE_NAME +
                    " ADD COLUMN " + HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME + " TEXT";
            try {
                db.execSQL(alterTableAddImageSQL);
                Log.d(TAG, "V1->V2: Column " + HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME + " added to " + HabitContract.HabitEntry.TABLE_NAME);
            } catch (Exception e) {
                Log.e(TAG, "V1->V2: Error upgrading database by adding column " + HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME + ": " + e.getMessage());
            }
        }

        if (oldVersion < 3) {
            // Upgrade path for versions older than 3 (renaming "Viz" to "IconColor")
            // The old actual column name was "Viz". The new name is "IconColor"
            // (which is the value of HabitContract.HabitEntry.COLUMN_NAME_VIZ)
            String oldPhysicalColumnName = "Viz"; // The actual name in the DB schema for oldVersion < 3

            try {
                // Check if the old column "Viz" exists and the new column "IconColor" does not, to be absolutely safe,
                // though RENAME COLUMN is generally okay.
                // For simplicity here, we proceed with the rename.
                // If this fails because "Viz" doesn't exist or "IconColor" already does, the catch block will log it.
                db.execSQL("ALTER TABLE " + HabitContract.HabitEntry.TABLE_NAME +
                        " RENAME COLUMN " + oldPhysicalColumnName + " TO " + HabitContract.HabitEntry.COLUMN_NAME_VIZ);
                Log.d(TAG, "V2->V3: Column " + oldPhysicalColumnName + " renamed to " + HabitContract.HabitEntry.COLUMN_NAME_VIZ);
            } catch (Exception e) {
                Log.e(TAG, "V2->V3: Error renaming column " + oldPhysicalColumnName + " to " + HabitContract.HabitEntry.COLUMN_NAME_VIZ +
                        ". It might have been already renamed or the old column didn't exist. Error: " + e.getMessage());
                // Consider more sophisticated checks if needed, e.g., querying PRAGMA table_info.
            }
        }
        // Add further "if (oldVersion < X)" blocks for future upgrades
    }

    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "Downgrading database from version " + oldVersion + " to " + newVersion + ". This will clear all data.");
        db.execSQL(SQL_DELETE_SCORE_TABLE);
        db.execSQL(SQL_DELETE_HABIT_TABLE);
        onCreate(db);
    }

    private void populateInitialHabits(SQLiteDatabase db) {
        db.beginTransaction();
        try {
            // Default color if none specified, e.g., a light gray for new habits if not provided
            String defaultColorHex = "#CCCCCC"; // Light Gray as a fallback string

            ContentValues habit1Values = new ContentValues();
            habit1Values.put(HabitContract.HabitEntry.COLUMN_NAME_NAME, "Happy Life Tracker");
            habit1Values.put(HabitContract.HabitEntry.COLUMN_NAME_VIZ, "#4CAF50"); // Green
            habit1Values.put(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION, "Using Jim Collin's method, this tracks your best and most difficult day on a scale from -2 to 2 (-2, -1, 0, 1, 2)");
            habit1Values.put(HabitContract.HabitEntry.COLUMN_NAME_GOAL, "Increasingly have more 'positive' days than 'negative' days over a long period of time");
            habit1Values.put(HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME, "icn_happy_face");
            db.insert(HabitContract.HabitEntry.TABLE_NAME, null, habit1Values);

            ContentValues habit2Values = new ContentValues();
            habit2Values.put(HabitContract.HabitEntry.COLUMN_NAME_NAME, "Study Time Tracker");
            habit2Values.put(HabitContract.HabitEntry.COLUMN_NAME_VIZ, "#2196F3"); // Blue
            habit2Values.put(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION, "This tracks how many minutes per day a user can dedicate towards studying");
            habit2Values.put(HabitContract.HabitEntry.COLUMN_NAME_GOAL, "During the school year, a user can see the days and how much they've studied");
            habit2Values.put(HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME, "icn_study_books");
            db.insert(HabitContract.HabitEntry.TABLE_NAME, null, habit2Values);

            ContentValues habit3Values = new ContentValues();
            habit3Values.put(HabitContract.HabitEntry.COLUMN_NAME_NAME, "Water Consumption");
            habit3Values.put(HabitContract.HabitEntry.COLUMN_NAME_VIZ, "#FFC107"); // Amber
            habit3Values.put(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION, "Track the amount of water on a daily basis");
            habit3Values.put(HabitContract.HabitEntry.COLUMN_NAME_GOAL, "Maintain a steady average of 3-4 bottles of water per day");
            habit3Values.put(HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME, "icn_water");
            db.insert(HabitContract.HabitEntry.TABLE_NAME, null, habit3Values);

            db.setTransactionSuccessful();
            Log.d(TAG, "Initial habits populated with icon colors.");
        } finally {
            db.endTransaction();
        }
    }

    // --- Helper Methods for Habits ---
    public long insertHabit(String name, String iconColor, String description, String goal, String imageResourceName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(HabitContract.HabitEntry.COLUMN_NAME_NAME, name);
        values.put(HabitContract.HabitEntry.COLUMN_NAME_VIZ, iconColor); // Store iconColor in COLUMN_NAME_VIZ
        values.put(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION, description);
        values.put(HabitContract.HabitEntry.COLUMN_NAME_GOAL, goal);
        values.put(HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME, imageResourceName);
        long newRowId = db.insert(HabitContract.HabitEntry.TABLE_NAME, null, values);
        Log.d(TAG, "Inserted habit: " + name + " with color: " + iconColor + ", Image: " + imageResourceName + ", Row ID: " + newRowId);
        return newRowId;
    }

    public List<Habit> getAllHabits() {
        List<Habit> habits = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(
                    HabitContract.HabitEntry.TABLE_NAME, null, null, null, null, null,
                    HabitContract.HabitEntry._ID + " ASC" // Order by ID
            );

            if (cursor != null) {
                int idCol = cursor.getColumnIndexOrThrow(HabitContract.HabitEntry._ID);
                int nameCol = cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_NAME);
                int iconColorCol = cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_VIZ); // For IconColor
                int descCol = cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION);
                int goalCol = cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_GOAL);
                int imgResCol = cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME);

                while (cursor.moveToNext()) {
                    int id = cursor.getInt(idCol);
                    String name = cursor.getString(nameCol);
                    String iconColor = cursor.getString(iconColorCol); // Retrieve the color
                    String description = cursor.getString(descCol);
                    String goal = cursor.getString(goalCol);
                    String imageResourceName = cursor.getString(imgResCol);

                    if (imageResourceName == null) {
                        imageResourceName = "default_icon"; // Default icon if not set
                    }
                    if (iconColor == null || iconColor.isEmpty()) {
                        iconColor = "#CCCCCC"; // Default color if not set (e.g., light gray)
                    }
                    // IMPORTANT: Ensure your Habit model constructor accepts iconColor as the third parameter now.
                    // e.g., new Habit(int id, String name, String iconColor, String description, String goal, String imageResourceName)
                    habits.add(new Habit(id, name, iconColor, description, goal, imageResourceName));
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error while trying to get habits from database", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return habits;
    }

    public Habit getHabitById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        Habit habit = null;

        String selection = HabitContract.HabitEntry._ID + " = ?";
        String[] selectionArgs = { String.valueOf(id) };

        try {
            cursor = db.query(
                    HabitContract.HabitEntry.TABLE_NAME,
                    null, // All columns
                    selection,
                    selectionArgs,
                    null, null, null
            );

            if (cursor != null && cursor.moveToFirst()) {
                int habitId = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry._ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_NAME));
                String iconColor = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_VIZ)); // For IconColor
                String description = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION));
                String goal = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_GOAL));
                String imageResourceName = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME));

                if (imageResourceName == null) {
                    imageResourceName = "default_icon";
                }
                if (iconColor == null || iconColor.isEmpty()) {
                    iconColor = "#CCCCCC"; // Default color
                }
                // IMPORTANT: Ensure your Habit model constructor accepts iconColor.
                habit = new Habit(habitId, name, iconColor, description, goal, imageResourceName);
                Log.d(TAG, "getHabitById: Found habit: " + name + " with ID: " + habitId + " Color: " + iconColor);
            } else {
                Log.w(TAG, "getHabitById: No habit found with ID: " + id);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error while trying to get habit by ID from database", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return habit;
    }

    // Parameter 'iconColor' is used for COLUMN_NAME_VIZ
    public int updateHabit(int id, String name, String iconColor, String description, String goal, String imageResourceName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(HabitContract.HabitEntry.COLUMN_NAME_NAME, name);
        values.put(HabitContract.HabitEntry.COLUMN_NAME_VIZ, iconColor); // Use COLUMN_NAME_VIZ for iconColor
        values.put(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION, description);
        values.put(HabitContract.HabitEntry.COLUMN_NAME_GOAL, goal);
        values.put(HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME, imageResourceName);

        String selection = HabitContract.HabitEntry._ID + " = ?";
        String[] selectionArgs = { String.valueOf(id) };

        int rowsAffected = 0;
        try {
            rowsAffected = db.update(
                    HabitContract.HabitEntry.TABLE_NAME,
                    values,
                    selection,
                    selectionArgs);

            if (rowsAffected > 0) {
                Log.d(TAG, "updateHabit: Successfully updated habit ID: " + id + ". Name: " + name + " Color: " + iconColor);
            } else {
                Log.w(TAG, "updateHabit: Failed to update habit ID: " + id);
            }
        } catch (Exception e) {
            Log.e(TAG, "updateHabit: Error updating habit ID: " + id, e);
        }
        return rowsAffected;
    }

    // --- Helper Methods for Scores ---
    // (These methods are assumed to be correct as per your previous file and mostly unchanged by the habit color feature)

    public ArrayList<HabitScore> getHabitScoresByHabitIdAndTimeRange(int habitIdFkParam, String startTimeStamp, String endTimeStamp) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        ArrayList<HabitScore> habitScores = new ArrayList<>();

        List<String> selectionParts = new ArrayList<>();
        List<String> selectionArgsList = new ArrayList<>();

        selectionParts.add(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_ID_FK + " = ?");
        selectionArgsList.add(String.valueOf(habitIdFkParam));

        if (startTimeStamp != null && !startTimeStamp.isEmpty()) {
            selectionParts.add(HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP + " >= ?");
            selectionArgsList.add(startTimeStamp);
        }

        if (endTimeStamp != null && !endTimeStamp.isEmpty()) {
            selectionParts.add(HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP + " <= ?");
            selectionArgsList.add(endTimeStamp);
        }

        String selection = String.join(" AND ", selectionParts);
        String[] selectionArgs = selectionArgsList.toArray(new String[0]);
        String sortOrder = HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP + " ASC"; // Or DESC depending on needs

        try {
            cursor = db.query(
                    HabitContract.ScoreEntry.TABLE_NAME,
                    null, // All columns
                    selection,
                    selectionArgs,
                    null, null, sortOrder
            );

            if (cursor != null) {
                int idCol = cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry._ID);
                int habitIdFkCol = cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_ID_FK); // Though it's filtered, good to have if needed
                int habitNameCol = cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_NAME);
                int scoreCol = cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_SCORE);
                int explanationCol = cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_EXPLANATION);
                int timestampCol = cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP);

                while (cursor.moveToNext()) {
                    int scoreId = cursor.getInt(idCol);
                    int habitIdFk = cursor.getInt(habitIdFkCol);
                    String habitName = cursor.getString(habitNameCol);
                    int score = cursor.getInt(scoreCol);
                    String explanation = cursor.getString(explanationCol);
                    String timestamp = cursor.getString(timestampCol);

                    HabitScore habitScore = new HabitScore(scoreId, habitIdFk, habitName, score, explanation, timestamp);
                    habitScores.add(habitScore);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in getHabitScoresByHabitIdAndTimeRange", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return habitScores;
    }


    public HabitScore getScoreById(int scoreIdParam) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        HabitScore habitScore = null;

        String selection = HabitContract.ScoreEntry._ID + " = ?";
        String[] selectionArgs = { String.valueOf(scoreIdParam) };

        try {
            cursor = db.query(
                    HabitContract.ScoreEntry.TABLE_NAME,
                    null, // All columns
                    selection,
                    selectionArgs,
                    null, null, null
            );

            if (cursor != null && cursor.moveToFirst()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry._ID));
                int habitIdFk = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_ID_FK));
                String habitName = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_NAME));
                int scoreValue = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_SCORE));
                String explanation = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_EXPLANATION));
                String timestamp = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP));
                habitScore = new HabitScore(id, habitIdFk, habitName, scoreValue, explanation, timestamp);
                Log.d(TAG, "getScoreById: Found score ID: " + id + " for habit: " + habitName);
            } else {
                Log.w(TAG, "getScoreById: No score found with ID: " + scoreIdParam);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error while trying to get score by ID from database", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return habitScore;
    }

    public boolean deleteScore(int scoreId) {
        SQLiteDatabase db = this.getWritableDatabase();
        String whereClause = HabitContract.ScoreEntry._ID + " = ?";
        String[] whereArgs = {String.valueOf(scoreId)};
        int rowsDeleted = 0;

        Log.d(TAG, "Attempting to delete score with ID: " + scoreId);
        try {
            db.beginTransaction();
            rowsDeleted = db.delete(HabitContract.ScoreEntry.TABLE_NAME, whereClause, whereArgs);
            if (rowsDeleted > 0) {
                db.setTransactionSuccessful();
                Log.d(TAG, "Successfully deleted " + rowsDeleted + " row(s) for score ID: " + scoreId);
            } else {
                Log.w(TAG, "No rows deleted for score ID: " + scoreId + ". Score might not exist.");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error deleting score with ID: " + scoreId, e);
        } finally {
            db.endTransaction(); // Always end transaction
        }
        return rowsDeleted > 0;
    }

    public int updateScore(int scoreId, int newScore, String newExplanation) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(HabitContract.ScoreEntry.COLUMN_NAME_SCORE, newScore);
        values.put(HabitContract.ScoreEntry.COLUMN_NAME_EXPLANATION, newExplanation);
        // Consider adding a last_modified_timestamp column and updating it here

        String selection = HabitContract.ScoreEntry._ID + " = ?";
        String[] selectionArgs = { String.valueOf(scoreId) };

        int rowsAffected = 0;
        try {
            rowsAffected = db.update(
                    HabitContract.ScoreEntry.TABLE_NAME,
                    values,
                    selection,
                    selectionArgs
            );
            if (rowsAffected > 0) {
                Log.d(TAG, "updateScore: Successfully updated score ID: " + scoreId);
            } else {
                Log.w(TAG, "updateScore: Failed to update score ID: " + scoreId + ". Score not found or data unchanged.");
            }
        } catch (Exception e) {
            Log.e(TAG, "updateScore: Error updating score ID: " + scoreId, e);
        }
        return rowsAffected;
    }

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

        long newRowId = -1; // Default to -1 to indicate failure
        try {
            newRowId = db.insertOrThrow(HabitContract.ScoreEntry.TABLE_NAME, null, values); // Use insertOrThrow to catch errors
            Log.d(TAG, "Inserted score for habit ID " + habitIdFk + ", Row ID: " + newRowId);
        } catch (Exception e) {
            Log.e(TAG, "Error inserting score for habit ID " + habitIdFk, e);
        }
        return newRowId;
    }

    public List<HabitScore> getScoresForHabit(int habitIdFkParam) {
        List<HabitScore> scores = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = HabitContract.ScoreEntry.COLUMN_NAME_HABIT_ID_FK + " = ?";
        String[] selectionArgs = { String.valueOf(habitIdFkParam) };
        String sortOrder = HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP + " DESC";
        Cursor cursor = null;

        try {
            cursor = db.query(
                    HabitContract.ScoreEntry.TABLE_NAME, null, selection, selectionArgs,
                    null, null, sortOrder
            );

            if (cursor != null) {
                int scoreIdCol = cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry._ID);
                int habitIdFkColInner = cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_ID_FK);
                int habitNameCol = cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_NAME);
                int scoreValCol = cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_SCORE);
                int explanationCol = cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_EXPLANATION);
                int timestampCol = cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP);

                while(cursor.moveToNext()) {
                    int scoreId = cursor.getInt(scoreIdCol);
                    int habitIdFk = cursor.getInt(habitIdFkColInner); // or use habitIdFkParam
                    String habitName = cursor.getString(habitNameCol);
                    int scoreValue = cursor.getInt(scoreValCol);
                    String explanation = cursor.getString(explanationCol);
                    String timestamp = cursor.getString(timestampCol);
                    scores.add(new HabitScore(scoreId, habitIdFk, habitName, scoreValue, explanation, timestamp));
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error while trying to get scores for habit from database", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return scores;
    }

    public List<HabitScore> getAllScores() {
        List<HabitScore> scoreList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        String sortOrder = HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP + " DESC";

        try {
            cursor = db.query(
                    HabitContract.ScoreEntry.TABLE_NAME,
                    null, null, null, null, null, sortOrder
            );

            if (cursor != null && cursor.moveToFirst()) { // Check moveToFirst for safety
                int scoreIdCol = cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry._ID);
                int habitIdFkCol = cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_ID_FK);
                int habitNameCol = cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_NAME);
                int scoreValCol = cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_SCORE);
                int explanationCol = cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_EXPLANATION);
                int timestampCol = cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP);
                do {
                    int scoreId = cursor.getInt(scoreIdCol);
                    int habitIdFk = cursor.getInt(habitIdFkCol);
                    String habitName = cursor.getString(habitNameCol);
                    int scoreValue = cursor.getInt(scoreValCol);
                    String explanation = cursor.getString(explanationCol);
                    String timestamp = cursor.getString(timestampCol);
                    HabitScore habitScore = new HabitScore(scoreId, habitIdFk, habitName, scoreValue, explanation, timestamp);
                    scoreList.add(habitScore);
                } while (cursor.moveToNext());
            } else {
                Log.d(TAG, "getAllScores: No scores found in the database.");
            }
        } catch (Exception e) {
            Log.e(TAG, "getAllScores: Error while trying to get scores from database", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        Log.d(TAG, "getAllScores: Returning " + scoreList.size() + " scores.");
        return scoreList;
    }

    public List<String> getAllHabitNames() {
        List<String> habitNames = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(
                    HabitContract.HabitEntry.TABLE_NAME,
                    new String[]{HabitContract.HabitEntry.COLUMN_NAME_NAME},
                    null, null, null, null,
                    HabitContract.HabitEntry.COLUMN_NAME_NAME + " ASC"
            );

            if (cursor != null) {
                int nameColumnIndex = cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_NAME);
                while (cursor.moveToNext()) {
                    String name = cursor.getString(nameColumnIndex);
                    if (name != null && !name.isEmpty()) {
                        habitNames.add(name);
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error fetching all habit names", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        Log.d(TAG, "Fetched habit names: " + habitNames.toString());
        return habitNames;
    }

    public int getHabitIdByName(String habitNameParam) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        int habitId = -1; // Default to -1 if not found

        String selection = HabitContract.HabitEntry.COLUMN_NAME_NAME + " = ?";
        String[] selectionArgs = { habitNameParam };

        try {
            cursor = db.query(
                    HabitContract.HabitEntry.TABLE_NAME,
                    new String[]{HabitContract.HabitEntry._ID}, // Only get the ID
                    selection,
                    selectionArgs,
                    null, null, null
            );

            if (cursor != null && cursor.moveToFirst()) {
                habitId = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry._ID));
                Log.d(TAG, "getHabitIdByName: Found habit ID: " + habitId + " for name: " + habitNameParam);
            } else {
                Log.w(TAG, "getHabitIdByName: No habit found with name: " + habitNameParam);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error while trying to get habit ID by name from database", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return habitId;
    }
}
