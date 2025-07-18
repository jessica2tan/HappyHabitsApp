package com.example.happyhabits.database;

import android.provider.BaseColumns;

public final class HabitContract {
    private HabitContract() {}

    public static class HabitEntry implements BaseColumns {
        public static final String TABLE_NAME = "habit_table";
        public static final String COLUMN_NAME_HABIT_ID = "HabitID";  // Primary Key
        public static final String COLUMN_NAME_NAME = "Name";
        public static final String COLUMN_NAME_ICONCOLOR = "IconColor";
        public static final String COLUMN_NAME_DESCRIPTION = "Description";
        public static final String COLUMN_NAME_GOAL = "Goal";
        public static final String COLUMN_NAME_IMAGE_RESOURCE_NAME = "ImageResourceName";
    }

    public static class ScoreEntry implements BaseColumns {
        public static final String TABLE_NAME = "score_table";
        public static final String COLUMN_NAME_HABIT_ID_FK = "HabitID"; // Foreign Key
        public static final String COLUMN_NAME_HABIT_NAME = "HabitName";
        public static final String COLUMN_NAME_SCORE = "Score";
        public static final String COLUMN_NAME_EXPLANATION = "Explanation";
        public static final String COLUMN_NAME_TIMESTAMP = "Timestamp";
    }
}