/*
                                 HAPPY HABITS!!
                                ================
by Jessica Tan and Stephen Newcomb
July 29th, 2025
CSCI 5211
PLEASE NOTE: This app was created on Android Studio Narwhal | 2025.1.1 Patch 1
             We've noticed you're running Meerkat, and this app may not run on
             older versions of Android Studio

 */

package com.example.happyhabits;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.happyhabits.model.Habit;

import java.util.List;

public class HabitHomeAdapter extends RecyclerView.Adapter<HabitHomeAdapter.HabitViewHolder> {

    private static final String TAG = "HabitHomeAdapter";
    private List<Habit> habitList;
    private Context context;
    private OnHabitClickListener listener;

    public interface OnHabitClickListener {
        void onHabitClick(Habit habit);
        void onHabitClick(int position);
    }

    public HabitHomeAdapter(Context context, List<Habit> habitList, OnHabitClickListener listener) {
        this.context = context;
        this.habitList = habitList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HabitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_habit_home, parent, false);
        return new HabitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HabitViewHolder holder, int position) {
        Habit currentHabit = habitList.get(position);
        holder.textViewHabitName.setText(currentHabit.getName());

        String iconResourceName = currentHabit.getImageResourceName();
        if (iconResourceName != null && !iconResourceName.isEmpty()) {
            int imageResId = context.getResources().getIdentifier(iconResourceName.trim(), "drawable", context.getPackageName());
            if (imageResId != 0) {
                Drawable iconDrawable = ContextCompat.getDrawable(context, imageResId);
                holder.imageViewHabitIcon.setImageDrawable(iconDrawable);
            } else {
                Log.w(TAG, "Drawable resource not found for item: " + iconResourceName + ". Using default.");
                holder.imageViewHabitIcon.setImageResource(R.drawable.icon7);
            }
        } else {
            Log.w(TAG, "Icon name is null or empty for habit: " + currentHabit.getName() + ". Using default.");
            holder.imageViewHabitIcon.setImageResource(R.drawable.icon7);
        }

        String hexColor = currentHabit.getIconColorHex();
        if (hexColor != null && !hexColor.isEmpty()) {
            try {
                String formattedHexColor = hexColor.startsWith("#") ? hexColor : "#" + hexColor;
                int colorToApply = Color.parseColor(formattedHexColor);

                ImageViewCompat.setImageTintList(holder.imageViewHabitIcon, ColorStateList.valueOf(colorToApply));
                Log.d(TAG, "Tinting icon for " + currentHabit.getName() + " with HEX: " + formattedHexColor);

            } catch (IllegalArgumentException e) {
                Log.e(TAG, "Invalid hex color string: '" + hexColor + "' for habit: " + currentHabit.getName() + ". Clearing tint.", e);
                ImageViewCompat.setImageTintList(holder.imageViewHabitIcon, null);
            } catch (Exception e) {
                Log.e(TAG, "Error applying tint for habit: " + currentHabit.getName() + " with HEX: " + hexColor, e);
                ImageViewCompat.setImageTintList(holder.imageViewHabitIcon, null);
            }
        } else {
            ImageViewCompat.setImageTintList(holder.imageViewHabitIcon, null);
            Log.d(TAG, "No color hex specified for habit: " + currentHabit.getName() + ". Clearing tint.");
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onHabitClick(currentHabit);
                // listener.onHabitClick(holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return habitList == null ? 0 : habitList.size();
    }

    public void setHabits(List<Habit> newHabits) {
        this.habitList = newHabits;
        notifyDataSetChanged();
    }

    static class HabitViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewHabitIcon;
        TextView textViewHabitName;

        public HabitViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewHabitIcon = itemView.findViewById(R.id.imageViewHabitIconHome);
            textViewHabitName = itemView.findViewById(R.id.textViewHabitNameHome);

            /*
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onHabitClick(habitList.get(position));
                    }
                }
            });
            */
        }
    }
}
