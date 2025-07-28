package com.example.happyhabits.adapters;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.happyhabits.R;
import com.example.happyhabits.model.ChatMessage;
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
        } else {
            view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_chat_message_ai, parent, false);
        }
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position)  {
        ChatMessage message = messages.get(position);
        holder.bind(message);
        if (message.getSender() == ChatMessage.Sender.AI) {
            if (holder.aiLayout != null) {
                holder.aiLayout.setVisibility(View.VISIBLE);
            } else {
                Log.e(TAG, "aiLayout is null for AI message at position " + position + ". Check item_chat_message_ai.xml.");
            }

            if (holder.messageTextView instanceof TypeWriterView) {
                TypeWriterView aiTextView = (TypeWriterView) holder.messageTextView;

                if (position == messages.size() - 1 && message.isAnimating()) {
                    aiTextView.setCharacterDelay(20); // adjust speed as needed
                    aiTextView.animateText(message.getMessage());
                    message.setAnimating(false); // Reset animation flag after it starts
                }

            } else if (holder.messageTextView != null) {
                Log.w(TAG, "AI message at position " + position + " has a TextView instead of TypeWriterView.");
            }

        } else {
            if (holder.aiLayout != null) {
                holder.aiLayout.setVisibility(View.GONE);
            } else {
                Log.e(TAG, "aiLayout is null for User message at position " + position + ". Check item_chat_message_user.xml if you expect it.");
            }
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class MessageViewHolder extends RecyclerView.ViewHolder {
        TextView messageTextView;
        LinearLayout aiLayout;

        MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageTextView = itemView.findViewById(R.id.message_text_view);
            aiLayout = itemView.findViewById(R.id.aiLayout);
            if (messageTextView == null) {
                Log.e(TAG, "ViewHolder: messageTextView is null. Check layout for R.id.message_text_view.");
            }
            if (aiLayout == null) {
                Log.w(TAG, "ViewHolder: aiLayout is null. This is expected if the current item type doesn't have it (e.g., user layout without it).");
            }
        }

        void bind(ChatMessage message) {
            if (messageTextView != null && message != null && message.getMessage() != null) {
                messageTextView.setText(message.getMessage());
            } else {
                Log.e(TAG, "bind: Cannot set text. messageTextView or message/message.getMessage() is null.");
                if (messageTextView != null) {
                    messageTextView.setText("");
                }
            }
        }
    }

    public void addMessage(ChatMessage message) {
        messages.add(message);
        notifyItemInserted(messages.size() - 1);
    }

    public void addMessages(List<ChatMessage> newMessages) {
        int startPosition = messages.size();
        messages.addAll(newMessages);
        notifyItemRangeInserted(startPosition, newMessages.size());
    }

    public void clearMessages() {
        int size = messages.size();
        messages.clear();
        notifyItemRangeRemoved(0, size);
    }
}
