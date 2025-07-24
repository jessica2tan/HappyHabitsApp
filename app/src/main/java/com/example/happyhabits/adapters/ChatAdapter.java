package com.example.happyhabits.adapters; // Or your preferred package for adapters

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.happyhabits.R;
import com.example.happyhabits.model.ChatMessage; // Make sure this import is correct
import com.nitish.typewriterview.TypeWriterView;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.MessageViewHolder> {

    private static final String TAG = "ChatAdapter";
    private static final int VIEW_TYPE_USER_MESSAGE = 1;
    private static final int VIEW_TYPE_AI_MESSAGE = 2;

    private List<ChatMessage> messages;

    public ChatAdapter(List<ChatMessage> messages) {
        this.messages = messages;
    }

    @Override
    public int getItemViewType(int position) {
        ChatMessage message = messages.get(position);
        if (message.getSender() == ChatMessage.Sender.USER) {
            return VIEW_TYPE_USER_MESSAGE;
        } else {
            return VIEW_TYPE_AI_MESSAGE;
        }
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        if (viewType == VIEW_TYPE_USER_MESSAGE) {
            view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_chat_message_user, parent, false);
        } else { // VIEW_TYPE_AI_MESSAGE
            view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_chat_message_ai, parent, false);
        }
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position)  {
        ChatMessage message = messages.get(position);

        // Call the bind method to set the common text first
        holder.bind(message);

        if (message.getSender() == ChatMessage.Sender.AI) {
            // Ensure aiLayout is not null before using, though with correct XMLs it should be fine
            if (holder.aiLayout != null) {
                holder.aiLayout.setVisibility(View.VISIBLE);
            } else {
                Log.e(TAG, "aiLayout is null for AI message at position " + position + ". Check item_chat_message_ai.xml.");
            }

            // Handle TypeWriterView for AI messages
            // Assumes R.id.message_text_view in item_chat_message_ai.xml is a TypeWriterView
            if (holder.messageTextView instanceof TypeWriterView) {
                TypeWriterView aiTextView = (TypeWriterView) holder.messageTextView;

                // Animate only the last message if it's new and marked for animation
                // The text is already set by holder.bind(), animation happens on top.
                if (position == messages.size() - 1 && message.isAnimating()) {
                    aiTextView.setCharacterDelay(20); // adjust speed as needed
                    aiTextView.animateText(message.getMessage());
                    message.setAnimating(false); // Reset animation flag after it starts
                }
                // No 'else { aiTextView.setText(message.getMessage()); }' is strictly needed here
                // because holder.bind(message) already set the text.
                // However, if animateText() doesn't preserve the full text before animating,
                // or if you want to explicitly ensure it's set if not animating, you could add it.
                // For TypeWriterView, usually animateText or setText is used, not both for the same update.
            } else if (holder.messageTextView != null) {
                // Fallback if it's an AI message but the view isn't a TypeWriterView
                // This shouldn't happen if your item_chat_message_ai.xml is correct.
                Log.w(TAG, "AI message at position " + position + " has a TextView instead of TypeWriterView.");
                // Text already set by holder.bind(message)
            }

        } else { // User Message
            // Ensure aiLayout is not null before using (it should be found if added to user XML)
            if (holder.aiLayout != null) {
                holder.aiLayout.setVisibility(View.GONE);
            } else {
                Log.e(TAG, "aiLayout is null for User message at position " + position + ". Check item_chat_message_user.xml if you expect it.");
            }
            // The user message text is already set by holder.bind(message).
            // No specific logic needed here for messageTextView if it's a standard TextView.
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class MessageViewHolder extends RecyclerView.ViewHolder {
        // Use TextView as the base type, as item_chat_message_user.xml likely uses a standard TextView
        // and item_chat_message_ai.xml uses a TypeWriterView (which extends TextView)
        TextView messageTextView;
        LinearLayout aiLayout; // This should now be found in both layouts

        MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageTextView = itemView.findViewById(R.id.message_text_view);
            aiLayout = itemView.findViewById(R.id.aiLayout);

            // Defensive checks (optional, good for debugging layout issues)
            if (messageTextView == null) {
                Log.e(TAG, "ViewHolder: messageTextView is null. Check layout for R.id.message_text_view.");
            }
            if (aiLayout == null) {
                // This might log if you decide not to add aiLayout to user_item.xml, which is fine
                // if onBindViewHolder handles the null case. But if you DID add it, this helps catch issues.
                Log.w(TAG, "ViewHolder: aiLayout is null. This is expected if the current item type doesn't have it (e.g., user layout without it).");
            }
        }

        void bind(ChatMessage message) {
            if (messageTextView != null && message != null && message.getMessage() != null) {
                messageTextView.setText(message.getMessage());
            } else {
                Log.e(TAG, "bind: Cannot set text. messageTextView or message/message.getMessage() is null.");
                if (messageTextView != null) {
                    messageTextView.setText(""); // Clear text if message is problematic
                }
            }
        }
    }

    // Helper method to add a new message and notify the adapter
    public void addMessage(ChatMessage message) {
        messages.add(message);
        // Notify that an item has been inserted at the last position
        notifyItemInserted(messages.size() - 1);
    }

    // You might also want a method to add a list of messages
    public void addMessages(List<ChatMessage> newMessages) {
        int startPosition = messages.size();
        messages.addAll(newMessages);
        notifyItemRangeInserted(startPosition, newMessages.size());
    }

    // Method to clear messages
    public void clearMessages() {
        int size = messages.size();
        messages.clear();
        notifyItemRangeRemoved(0, size);
    }
}
