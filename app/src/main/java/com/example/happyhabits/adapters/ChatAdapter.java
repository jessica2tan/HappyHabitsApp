package com.example.happyhabits.adapters; // Or your preferred package for adapters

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

        if (message.getSender() == ChatMessage.Sender.AI) {
            holder.aiLayout.setVisibility(View.VISIBLE);

            TypeWriterView aiTextView = (TypeWriterView) holder.messageTextView;

            if (position == messages.size() - 1) {
                aiTextView.setCharacterDelay(30); // adjust speed as needed
                aiTextView.animateText(message.getMessage());
            } else {
                aiTextView.setText(message.getMessage()); // don’t animate reused messages
            }

        } else {
            holder.aiLayout.setVisibility(View.GONE);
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
        }

        void bind(ChatMessage message) {
            messageTextView.setText(message.getMessage());
        }
    }
}
