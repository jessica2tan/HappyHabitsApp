package com.example.happyhabits.database;

import android.provider.BaseColumns;

public final class HabitContract {
    // private constructor
    private HabitContract() {}

    /* Inner class that defining the habit_table contents */
    public static class HabitEntry implements BaseColumns {
        public static final String TABLE_NAME = "habit_table";
        public static final String COLUMN_NAME_NAME = "Name";
        public static final String COLUMN_NAME_VIZ = "Viz";
        public static final String COLUMN_NAME_DESCRIPTION = "Description";
        public static final String COLUMN_NAME_GOAL = "Goal";
        public static final String COLUMN_NAME_IMAGE_RESOURCE_NAME = "ImageResourceName";
    }

    /* Inner class that defining the score_table contents */
    public static class ScoreEntry implements BaseColumns {
        public static final String TABLE_NAME = "score_table";
        public static final String COLUMN_NAME_HABIT_ID_FK = "HabitID"; // Foreign Key
        public static final String COLUMN_NAME_HABIT_NAME = "HabitName";
        public static final String COLUMN_NAME_SCORE = "Score";
        public static final String COLUMN_NAME_EXPLANATION = "Explanation";
        public static final String COLUMN_NAME_TIMESTAMP = "Timestamp";
    }
}