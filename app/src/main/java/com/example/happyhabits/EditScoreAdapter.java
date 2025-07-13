package com.example.happyhabits; // Make sure this package is correct

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.happyhabits.model.HabitScore; // Your HabitScore model

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EditScoreAdapter extends RecyclerView.Adapter<EditScoreAdapter.ScoreViewHolder> {

    private final Context context;
    private List<HabitScore> scoresList;
    private final OnScoreInteractionListener listener;

    // Interface for click handling
    public interface OnScoreInteractionListener {
        void onEditScoreClicked(HabitScore scoreEntry, int position);
        void onDeleteScoreClicked(HabitScore scoreEntry, int position);
    }

    public EditScoreAdapter(Context context, List<HabitScore> scoresList, OnScoreInteractionListener listener) {
        this.context = context;
        this.scoresList = scoresList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ScoreViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_edit_score, parent, false);
        return new ScoreViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ScoreViewHolder holder, int position) {
        HabitScore currentScore = scoresList.get(position);

        holder.textViewScoreValue.setText(String.format(Locale.getDefault(), "Score: %d", currentScore.getScore()));
        holder.textViewExplanation.setText(currentScore.getExplanation() != null ? currentScore.getExplanation() : "No explanation provided.");

        // Format the timestamp for display
        // Assuming currentScore.getTimestamp() returns a String like "yyyy-MM-dd HH:mm:ss"
        // Adjust inputFormat if your timestamp string is different
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault());
        try {
            Date date = inputFormat.parse(currentScore.getTimestamp());
            if (date != null) {
                holder.textViewTimestamp.setText(outputFormat.format(date));
            } else {
                holder.textViewTimestamp.setText("Invalid date");
            }
        } catch (ParseException e) {
            holder.textViewTimestamp.setText(currentScore.getTimestamp()); // Fallback to raw timestamp if parsing fails
            // Log.e("EditScoreAdapter", "Error parsing timestamp: " + currentScore.getTimestamp(), e);
        }


        holder.buttonEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditScoreClicked(currentScore, holder.getAdapterPosition());
            }
        });

        holder.buttonDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteScoreClicked(currentScore, holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return scoresList == null ? 0 : scoresList.size();
    }

    // Method to update the list of scores in the adapter
    public void setScores(List<HabitScore> newScores) {
        this.scoresList.clear();
        if (newScores != null) {
            this.scoresList.addAll(newScores);
        }
        notifyDataSetChanged(); // Notifies the RecyclerView to refresh
    }


    static class ScoreViewHolder extends RecyclerView.ViewHolder {
        TextView textViewScoreValue;
        TextView textViewTimestamp;
        TextView textViewExplanation;
        ImageButton buttonEdit;
        ImageButton buttonDelete;

        public ScoreViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewScoreValue = itemView.findViewById(R.id.textViewItemScoreValue);
            textViewTimestamp = itemView.findViewById(R.id.textViewItemScoreTimestamp);
            textViewExplanation = itemView.findViewById(R.id.textViewItemScoreExplanation);
            buttonEdit = itemView.findViewById(R.id.buttonItemEditScore);
            buttonDelete = itemView.findViewById(R.id.buttonItemDeleteScore);
        }
    }
}
