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
    public static final int DATABASE_VERSION = 2; // Make sure this is incremented
    public static final String DATABASE_NAME = "HappyHabits.db";
    private static final String TAG = "HabitDbHelper"; // Added a TAG for logging consistency

    // SQL_CREATE_HABIT_TABLE (using your defined constants from HabitContract)
    private static final String SQL_CREATE_HABIT_TABLE =
            "CREATE TABLE " + HabitContract.HabitEntry.TABLE_NAME + " (" +
                    HabitContract.HabitEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    HabitContract.HabitEntry.COLUMN_NAME_NAME + " TEXT NOT NULL," +
                    HabitContract.HabitEntry.COLUMN_NAME_VIZ + " TEXT NOT NULL," +
                    HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION + " TEXT," +
                    HabitContract.HabitEntry.COLUMN_NAME_GOAL + " TEXT," +
                    HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME + " TEXT)";

    // SQL_CREATE_SCORE_TABLE (using your defined constants from HabitContract)
    private static final String SQL_CREATE_SCORE_TABLE =
            "CREATE TABLE " + HabitContract.ScoreEntry.TABLE_NAME + " (" +
                    HabitContract.ScoreEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    HabitContract.ScoreEntry.COLUMN_NAME_HABIT_ID_FK + " INTEGER NOT NULL," +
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
        if (oldVersion < 2) {
            String alterTableSQL = "ALTER TABLE " + HabitContract.HabitEntry.TABLE_NAME +
                    " ADD COLUMN " + HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME + " TEXT";
            try {
                db.execSQL(alterTableSQL);
                Log.d(TAG, "Column " + HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME + " added to " + HabitContract.HabitEntry.TABLE_NAME);
            } catch (Exception e) {
                Log.e(TAG, "Error upgrading database by adding column: " + e.getMessage());
            }
        }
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
            ContentValues habit1Values = new ContentValues();
            habit1Values.put(HabitContract.HabitEntry.COLUMN_NAME_NAME, "Happy Life Tracker");
            habit1Values.put(HabitContract.HabitEntry.COLUMN_NAME_VIZ, "line");
            habit1Values.put(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION, "Using Jim Collin's method, this tracks your best and most difficult day on a scale from -2 to 2 (-2, -1, 0, 1, 2)");
            habit1Values.put(HabitContract.HabitEntry.COLUMN_NAME_GOAL, "Increasingly have more 'positive' days than 'negative' days over a long period of time");
            habit1Values.put(HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME, "icn_happy_face");
            db.insert(HabitContract.HabitEntry.TABLE_NAME, null, habit1Values);

            ContentValues habit2Values = new ContentValues();
            habit2Values.put(HabitContract.HabitEntry.COLUMN_NAME_NAME, "Study Time Tracker");
            habit2Values.put(HabitContract.HabitEntry.COLUMN_NAME_VIZ, "bar");
            habit2Values.put(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION, "This tracks how many minutes per day a user can dedicate towards studying");
            habit2Values.put(HabitContract.HabitEntry.COLUMN_NAME_GOAL, "During the school year, a user can see the days and how much they've studied");
            habit2Values.put(HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME, "icn_study_books");
            db.insert(HabitContract.HabitEntry.TABLE_NAME, null, habit2Values);

            ContentValues habit3Values = new ContentValues();
            habit3Values.put(HabitContract.HabitEntry.COLUMN_NAME_NAME, "Water Consumption");
            habit3Values.put(HabitContract.HabitEntry.COLUMN_NAME_VIZ, "bar");
            habit3Values.put(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION, "Track the amount of water on a daily basis");
            habit3Values.put(HabitContract.HabitEntry.COLUMN_NAME_GOAL, "Maintain a steady average of 3-4 bottles of water per day");
            habit3Values.put(HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME, "icn_water");
            db.insert(HabitContract.HabitEntry.TABLE_NAME, null, habit3Values);

            db.setTransactionSuccessful();
            Log.d(TAG, "Initial habits populated.");
        } finally {
            db.endTransaction();
        }
    }

    // --- Helper Methods for Habits ---
    public long insertHabit(String name, String viz, String description, String goal, String imageResourceName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(HabitContract.HabitEntry.COLUMN_NAME_NAME, name);
        values.put(HabitContract.HabitEntry.COLUMN_NAME_VIZ, viz);
        values.put(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION, description);
        values.put(HabitContract.HabitEntry.COLUMN_NAME_GOAL, goal);
        values.put(HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME, imageResourceName);
        long newRowId = db.insert(HabitContract.HabitEntry.TABLE_NAME, null, values);
        Log.d(TAG, "Inserted habit: " + name + " with image: " + imageResourceName + ", Row ID: " + newRowId);
        return newRowId;
    }

    public List<Habit> getAllHabits() {
        List<Habit> habits = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(
                    HabitContract.HabitEntry.TABLE_NAME, null, null, null, null, null,
                    HabitContract.HabitEntry._ID + " ASC"
            );

            if (cursor != null) {
                while (cursor.moveToNext()) {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry._ID));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_NAME));
                    String viz = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_VIZ));
                    String description = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION));
                    String goal = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_GOAL));
                    String imageResourceName = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME));
                    if (imageResourceName == null) {
                        imageResourceName = "default_icon"; // Fallback
                    }
                    habits.add(new Habit(id, name, viz, description, goal, imageResourceName));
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

    public ArrayList<HabitScore> getHabitScoresByHabitIdAndTimeRange(int id, String startTimeStamp, String endTimeStamp) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        ArrayList<HabitScore> habitScores = new ArrayList<>();

        List<String> selectionParts = new ArrayList<>();
        List<String> selectionArgsList = new ArrayList<>();

// Always filter by habit ID
        selectionParts.add(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_ID_FK + " = ?");
        selectionArgsList.add(String.valueOf(id));

// Conditionally add timestamp filters
        if (startTimeStamp != null) {
            selectionParts.add(HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP + " >= ?");
            selectionArgsList.add(startTimeStamp);
        }

        if (endTimeStamp != null) {
            selectionParts.add(HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP + " <= ?");
            selectionArgsList.add(endTimeStamp);
        }

// Join conditions with AND
        String selection = String.join(" AND ", selectionParts);
        String[] selectionArgs = selectionArgsList.toArray(new String[0]);

        try {
            cursor = db.query(
                    HabitContract.ScoreEntry.TABLE_NAME,
                    null,
                    selection,
                    selectionArgs,
                    null,
                    null,
                    null
            );

            while (cursor.moveToNext()) {
                int habitScoreId = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry._ID));
                int habitId = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_ID_FK));
                String habitName = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_NAME));
                int score = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_SCORE));
                String explanation = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_EXPLANATION));
                String timestamp = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP));

                HabitScore habitScore = new HabitScore(habitScoreId, habitId, habitName, score, explanation, timestamp);
                habitScores.add(habitScore);
                Log.d(TAG, "getHabitById: Found habit: " + habitName + " with ID: " + habitScoreId);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error while trying to get habit by ID from database", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return habitScores;
    }


    public Habit getHabitById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        Habit habit = null;

        String selection = HabitContract.HabitEntry._ID + " = ?";
        String[] selectionArgs = { String.valueOf(id) };

        try {
            cursor = db.query(
                    HabitContract.HabitEntry.TABLE_NAME, // The table to query
                    null,                         // The array of columns to return (null to return all)
                    selection,                    // The columns for the WHERE clause
                    selectionArgs,                // The values for the WHERE clause
                    null,                         // Don't group the rows
                    null,                         // Don't filter by row groups
                    null                          // The sort order
            );

            if (cursor != null && cursor.moveToFirst()) {
                // Assuming your Habit constructor matches these parameters and order
                int habitId = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry._ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_NAME));
                String viz = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_VIZ));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION));
                String goal = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_GOAL));
                String imageResourceName = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME));

                if (imageResourceName == null) {
                    imageResourceName = "default_icon"; // Fallback, consistent with getAllHabits
                }
                habit = new Habit(habitId, name, viz, description, goal, imageResourceName);
                Log.d(TAG, "getHabitById: Found habit: " + name + " with ID: " + habitId);
            } else {
                Log.w(TAG, "getHabitById: No habit found with ID: " + id);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error while trying to get habit by ID from database", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            // db.close(); // Do not close the db here if the helper is managed by an Activity/Service
        }
        return habit;
    }

    public int updateHabit(int id, String name, String vizType, String description, String goal, String iconName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(HabitContract.HabitEntry.COLUMN_NAME_NAME, name);
        values.put(HabitContract.HabitEntry.COLUMN_NAME_VIZ, vizType);
        values.put(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION, description);
        values.put(HabitContract.HabitEntry.COLUMN_NAME_GOAL, goal);
        values.put(HabitContract.HabitEntry.COLUMN_NAME_IMAGE_RESOURCE_NAME, iconName);

        // Which row to update, based on the ID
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
                Log.d(TAG, "updateHabit: Successfully updated habit with ID: " + id + ". Name: " + name);
            } else {
                Log.w(TAG, "updateHabit: Failed to update habit with ID: " + id + ". No rows affected (habit might not exist).");
            }
        } catch (Exception e) {
            Log.e(TAG, "updateHabit: Error updating habit with ID: " + id, e);
        }
        // db.close(); // Do not close the db here if the helper is managed by an Activity/Service
        return rowsAffected;
    }

    // In HabitDbHelper.java

// ... (other methods)

    /**
     * Retrieves a single HabitScore by its ID.
     * @param scoreId The ID of the score to retrieve.
     * @return The HabitScore object, or null if not found.
     */
    public HabitScore getScoreById(int scoreId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        HabitScore habitScore = null;

        String selection = HabitContract.ScoreEntry._ID + " = ?";
        String[] selectionArgs = { String.valueOf(scoreId) };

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
                Log.w(TAG, "getScoreById: No score found with ID: " + scoreId);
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


    /**
     * Deletes a specific score entry from the database.
     *
     * @param scoreId The ID of the score to delete.
     * @return true if the score was deleted successfully, false otherwise.
     */
    public boolean deleteScore(int scoreId) {
        SQLiteDatabase db = this.getWritableDatabase();
        String whereClause = BaseColumns._ID + " = ?";
        String[] whereArgs = {String.valueOf(scoreId)};
        int rowsDeleted = 0;

        Log.d("HabitDbHelper_DEBUG", "Attempting to delete score with ID: " + scoreId);

        try {
            db.beginTransaction();
            rowsDeleted = db.delete(HabitContract.ScoreEntry.TABLE_NAME, whereClause, whereArgs); // Use your actual table name
            if (rowsDeleted > 0) {
                db.setTransactionSuccessful();
                Log.d("HabitDbHelper_DEBUG", "Successfully deleted " + rowsDeleted + " row(s) for score ID: " + scoreId);
            } else {
                Log.w("HabitDbHelper_DEBUG", "No rows deleted for score ID: " + scoreId + ". Score might not exist.");
            }
        } catch (Exception e) {
            Log.e("HabitDbHelper_DEBUG", "Error deleting score with ID: " + scoreId, e);
        } finally {
            db.endTransaction();
        }
        return rowsDeleted > 0;
    }

    /**
     * Updates an existing score in the database.
     * @param scoreId The ID of the score to update.
     * @param newScore The new score value.
     * @param newExplanation The new explanation.
     * @return The number of rows affected (should be 1 if successful, 0 otherwise).
     */
    public int updateScore(int scoreId, int newScore, String newExplanation) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(HabitContract.ScoreEntry.COLUMN_NAME_SCORE, newScore);
        values.put(HabitContract.ScoreEntry.COLUMN_NAME_EXPLANATION, newExplanation);
        // You might also want to update a "last_modified_timestamp" here if you add such a column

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

// ... (rest of HabitDbHelper.java)



    // --- Helper Methods for Scores ---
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
        Log.d(TAG, "Inserted score for habit ID " + habitIdFk + ", Row ID: " + newRowId);
        return newRowId;
    }

    public List<HabitScore> getScoresForHabit(int habitIdFk) {
        List<HabitScore> scores = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = HabitContract.ScoreEntry.COLUMN_NAME_HABIT_ID_FK + " = ?";
        String[] selectionArgs = { String.valueOf(habitIdFk) };
        String sortOrder = HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP + " DESC";
        Cursor cursor = null;

        try {
            cursor = db.query(
                    HabitContract.ScoreEntry.TABLE_NAME, null, selection, selectionArgs,
                    null, null, sortOrder
            );

            if (cursor != null) {
                while(cursor.moveToNext()) {
                    int scoreId = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry._ID));
                    // habitIdFk is already known from the method parameter
                    String habitName = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_NAME));
                    int scoreValue = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_SCORE));
                    String explanation = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_EXPLANATION));
                    String timestamp = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP));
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

    /**
     * Retrieves all scores from the score_table.
     * Note: This method retrieves the habit name as stored (denormalized) in the score_table.
     * If you wanted to always fetch the latest habit name from the habit_table,
     * you would perform a JOIN here similar to how it might be done in other SQL queries.
     * However, your current schema stores habit_name directly in score_table.
     * @return A list of all HabitScore objects.
     */
    public List<HabitScore> getAllScores() {
        List<HabitScore> scoreList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        String sortOrder = HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP + " DESC";

        try {
            cursor = db.query(
                    HabitContract.ScoreEntry.TABLE_NAME,
                    null,
                    null,
                    null,
                    null,
                    null,
                    sortOrder
            );

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int scoreId = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry._ID));
                    int habitIdFk = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_ID_FK));
                    String habitName = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_NAME));
                    int scoreValue = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_SCORE));
                    String explanation = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_EXPLANATION));
                    String timestamp = cursor.getString(cursor.getColumnIndexOrThrow(HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP));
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
                    null, // No selection criteria, get all
                    null, // No selection arguments
                    null, // No group by
                    null, // No filter by row groups
                    HabitContract.HabitEntry.COLUMN_NAME_NAME + " ASC" // Optional: order them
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
            Log.e("HabitDbHelper", "Error fetching all habit names", e);
            // Optionally, handle or rethrow
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            // db.close(); // Generally not recommended to close here if dbHelper is a singleton or long-lived
        }
        Log.d("HabitDbHelper", "Fetched habit names: " + habitNames.toString());
        return habitNames;
    }

    /**
     * Retrieves the ID of a habit given its name.
     *
     * @param habitName The name of the habit to search for.
     * @return The ID of the habit, or -1 if not found.
     */
    public int getHabitIdByName(String habitName) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        int habitId = -1;

        String selection = HabitContract.HabitEntry.COLUMN_NAME_NAME + " = ?";
        String[] selectionArgs = { habitName };

        try {
            cursor = db.query(
                    HabitContract.HabitEntry.TABLE_NAME, // The table to query
                    new String[]{HabitContract.HabitEntry._ID}, // Only get the ID
                    selection,                    // The columns for the WHERE clause
                    selectionArgs,                // The values for the WHERE clause
                    null,                         // Don't group the rows
                    null,                         // Don't filter by row groups
                    null                          // The sort order
            );

            if (cursor != null && cursor.moveToFirst()) {
                habitId = cursor.getInt(cursor.getColumnIndexOrThrow(HabitContract.HabitEntry._ID));
                Log.d(TAG, "getHabitIdByName: Found habit ID: " + habitId + " for name: " + habitName);
            } else {
                Log.w(TAG, "getHabitIdByName: No habit found with name: " + habitName);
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