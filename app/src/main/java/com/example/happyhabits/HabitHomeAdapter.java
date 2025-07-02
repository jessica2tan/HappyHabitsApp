package com.example.happyhabits; // Or your adapter package

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.happyhabits.model.Habit;
import java.util.List;

public class HabitHomeAdapter extends RecyclerView.Adapter<HabitHomeAdapter.HabitViewHolder> {

    private static final String TAG = "HabitHomeAdapter";
    private List<Habit> habitList;
    private Context context;
    private OnHabitClickListener listener; // For click handling

    // Interface for click events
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
        View view = LayoutInflater.from(context).inflate(R.layout.item_habit_home, parent, false);
        return new HabitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HabitViewHolder holder, int position) {
        Habit habit = habitList.get(position);
        holder.textViewHabitName.setText(habit.getName());

        String iconName = habit.getImageResourceName();
        if (iconName != null && !iconName.isEmpty()) {
            int imageResId = context.getResources().getIdentifier(iconName.trim(), "drawable", context.getPackageName());
            if (imageResId != 0) {
                holder.imageViewHabitIcon.setImageResource(imageResId);
            } else {
                Log.w(TAG, "Drawable resource not found for item: " + iconName);
                // Set a default/placeholder icon if the specific one isn't found
                holder.imageViewHabitIcon.setImageResource(R.drawable.ic_launcher_foreground); // Change to your preferred default
            }
        } else {
            Log.w(TAG, "Icon name is null or empty for habit: " + habit.getName());
            holder.imageViewHabitIcon.setImageResource(R.drawable.ic_launcher_foreground); // Default for null/empty
        }

        // Set the click listener for the entire item view
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onHabitClick(habit);
            }
        });
    }

    @Override
    public int getItemCount() {
        return habitList == null ? 0 : habitList.size();
    }

    // Method to update the list of habits in the adapter
    public void setHabits(List<Habit> newHabits) {
        this.habitList = newHabits;
        notifyDataSetChanged(); // Notify the RecyclerView to refresh
    }

    // ViewHolder class
    static class HabitViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewHabitIcon;
        TextView textViewHabitName;

        public HabitViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewHabitIcon = itemView.findViewById(R.id.imageViewHabitIconHome);
            textViewHabitName = itemView.findViewById(R.id.textViewHabitNameHome);
        }
    }
}