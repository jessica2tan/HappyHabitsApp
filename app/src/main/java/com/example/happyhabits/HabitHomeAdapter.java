package com.example.happyhabits; // Or your adapter package

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color; // Import for Color.parseColor
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat; // Import for ImageViewCompat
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
        void onHabitClick(int position); // Keep if used, otherwise can be removed if only habit object is needed
    }

    public HabitHomeAdapter(Context context, List<Habit> habitList, OnHabitClickListener listener) {
        this.context = context;
        this.habitList = habitList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HabitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // It's slightly more conventional to get context from parent in onCreateViewHolder
        // but using the member 'context' is also fine.
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_habit_home, parent, false);
        return new HabitViewHolder(view); // ViewHolder will set its own click listener internally based on adapter position
    }

    @Override
    public void onBindViewHolder(@NonNull HabitViewHolder holder, int position) {
        Habit currentHabit = habitList.get(position);
        holder.textViewHabitName.setText(currentHabit.getName());

        // 1. Set the Icon Drawable
        String iconResourceName = currentHabit.getImageResourceName();
        if (iconResourceName != null && !iconResourceName.isEmpty()) {
            int imageResId = context.getResources().getIdentifier(iconResourceName.trim(), "drawable", context.getPackageName());
            if (imageResId != 0) {
                // It's good practice to get the drawable first if you're going to tint it.
                Drawable iconDrawable = ContextCompat.getDrawable(context, imageResId);
                holder.imageViewHabitIcon.setImageDrawable(iconDrawable);
            } else {
                Log.w(TAG, "Drawable resource not found for item: " + iconResourceName + ". Using default.");
                // Set a default/placeholder icon if the specific one isn't found
                holder.imageViewHabitIcon.setImageResource(R.drawable.icon7); // Ensure you have ic_default_habit
            }
        } else {
            Log.w(TAG, "Icon name is null or empty for habit: " + currentHabit.getName() + ". Using default.");
            holder.imageViewHabitIcon.setImageResource(R.drawable.icon7); // Ensure you have ic_default_habit
        }

        // 2. Apply the Color Tint from Hex String
        String hexColor = currentHabit.getIconColorHex();
        if (hexColor != null && !hexColor.isEmpty()) {
            try {
                // Ensure hexColor string starts with '#' for Color.parseColor,
                // or handle cases where it might be missing.
                String formattedHexColor = hexColor.startsWith("#") ? hexColor : "#" + hexColor;
                int colorToApply = Color.parseColor(formattedHexColor); // Parse the hex string

                ImageViewCompat.setImageTintList(holder.imageViewHabitIcon, ColorStateList.valueOf(colorToApply));
                Log.d(TAG, "Tinting icon for " + currentHabit.getName() + " with HEX: " + formattedHexColor);

            } catch (IllegalArgumentException e) {
                Log.e(TAG, "Invalid hex color string: '" + hexColor + "' for habit: " + currentHabit.getName() + ". Clearing tint.", e);
                ImageViewCompat.setImageTintList(holder.imageViewHabitIcon, null); // Clear tint on error
            } catch (Exception e) {
                Log.e(TAG, "Error applying tint for habit: " + currentHabit.getName() + " with HEX: " + hexColor, e);
                ImageViewCompat.setImageTintList(holder.imageViewHabitIcon, null); // Clear tint on other errors
            }
        } else {
            // No color specified, or it's an empty string. Clear any previous tint.
            ImageViewCompat.setImageTintList(holder.imageViewHabitIcon, null);
            Log.d(TAG, "No color hex specified for habit: " + currentHabit.getName() + ". Clearing tint.");
        }

        // Set the click listener for the entire item view in ViewHolder for better practice
        // (already done in your ViewHolder if it takes the listener)
        // If not, you can do it here:
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                // You can call both if your HomeActivity implements both, or choose one.
                // It's often cleaner to pass the object directly.
                listener.onHabitClick(currentHabit);
                // listener.onHabitClick(holder.getAdapterPosition()); // If you still need position
            }
        });
    }

    @Override
    public int getItemCount() {
        return habitList == null ? 0 : habitList.size();
    }

    public void setHabits(List<Habit> newHabits) {
        this.habitList = newHabits;
        notifyDataSetChanged(); // For better performance, consider using DiffUtil
    }

    // ViewHolder class
    static class HabitViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewHabitIcon;
        TextView textViewHabitName;
        // You could also pass the OnHabitClickListener and the list to the ViewHolder
        // constructor if you want to set the listener directly on itemView here,
        // which is a common pattern. For now, the way it's done in onBindViewHolder is also fine.

        public HabitViewHolder(@NonNull View itemView) {
            super(itemView);
            // Ensure these IDs match your item_habit_home.xml
            imageViewHabitIcon = itemView.findViewById(R.id.imageViewHabitIconHome);
            textViewHabitName = itemView.findViewById(R.id.textViewHabitNameHome);

            // Example of setting listener in ViewHolder (alternative to setting in onBindViewHolder):
            /*
            itemView.setOnClickListener(v -> {
                if (listener != null) { // 'listener' would need to be passed to ViewHolder
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onHabitClick(habitList.get(position)); // 'habitList' also passed or accessed via adapter
                    }
                }
            });
            */
        }
    }
}
