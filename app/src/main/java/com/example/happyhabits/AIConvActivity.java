package com.example.happyhabits;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.happyhabits.adapters.ChatAdapter;
import com.example.happyhabits.model.ChatMessage;

import com.example.happyhabits.ai.HabitConversationAgent;
import com.example.happyhabits.ai.ConversationMessage;
import com.example.happyhabits.ai.ConversationResult;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class AIConvActivity extends AppCompatActivity {

    private static final String TAG = "AIConvActivity";
    private static final String THINKING_MESSAGE = "Thinking... 🤔"; // Constant for thinking message
    private static final int MAX_HISTORY_MESSAGES = 10; // Max messages to keep in history for AI

    private Toolbar toolbar;
    private BottomNavigationView bottomNavigationView;
    private RecyclerView conversationRecyclerView;
    private EditText userInputEditText;
    private ImageButton sendButton;
    private ImageView haloImageView;

    private ChatAdapter chatAdapter;
    private List<ChatMessage> chatMessages; // For UI display

    // AI Agent and threading
    private HabitConversationAgent habitConvAgent;
    private ExecutorService executorService;
    private Handler mainThreadHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_aiconv);

        toolbar = findViewById(R.id.toolbar_aiconv);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Habit Insights AI");
        }

        bottomNavigationView = findViewById(R.id.bottom_navigation_aiconv);
        setupBottomNavigationBar();

        // Initialize UI Elements for Chat
        conversationRecyclerView = findViewById(R.id.recyclerViewConversation);
        userInputEditText = findViewById(R.id.user_input_edittext);
        sendButton = findViewById(R.id.send_button);
        haloImageView = findViewById(R.id.halo_image);

        // Initialize Chat
        chatMessages = new ArrayList<>();
        chatAdapter = new ChatAdapter(chatMessages);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true); // So new messages are at the bottom and visible
        conversationRecyclerView.setLayoutManager(layoutManager);
        conversationRecyclerView.setAdapter(chatAdapter);

        // Initialize AI Agent and threading
        habitConvAgent = new HabitConversationAgent(this);
        executorService = Executors.newSingleThreadExecutor();
        mainThreadHandler = new Handler(Looper.getMainLooper());

        updateHaloVisibility();

        sendButton.setOnClickListener(view -> {
            String userQuery = userInputEditText.getText().toString().trim();
            if (!userQuery.isEmpty()) {
                addUserMessage(userQuery);
                userInputEditText.setText("");
                fetchAIResponse(userQuery);
            } else {
                Toast.makeText(this, "Please enter a question.", Toast.LENGTH_SHORT).show();
            }
        });

        if (chatMessages.isEmpty()) {
            addAIMessage("Hello! I'm your Habit Insights AI. How can I help you today? 😊");
        }
    }

    private void setupBottomNavigationBar() {
        // Set the AI Conversation item as selected if this activity is active
        // This assumes you have an ID like 'navigation_ai_conversation' in your menu
        // If not, this line might cause an error or do nothing.
        // For now, let's keep it simple as the other activities set their own selected item.
        // bottomNavigationView.setSelectedItemId(R.id.navigation_ai_conversation); // Example

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_home) {
                startActivityWithFlags(HomeActivity.class);
                return true;
            } else if (itemId == R.id.navigation_record_data) {
                startActivityWithFlags(AddDataActivity.class);
                return true;
            } else if (itemId == R.id.navigation_add_habit) {
                startActivityWithFlags(AddHabitActivity.class);
                return true;
            }
            // Add case for AI Conversation if it's in the bottom nav and you want to "refresh" it
            // else if (itemId == R.id.navigation_ai_conversation) {
            //     return true; // Already here
            // }
            return false;
        });
    }

    private void startActivityWithFlags(Class<?> activityClass) {
        Intent intent = new Intent(AIConvActivity.this, activityClass);
        if (activityClass.equals(HomeActivity.class)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        }
        startActivity(intent);
        if (activityClass.equals(HomeActivity.class) || activityClass.equals(AddDataActivity.class) || activityClass.equals(AddHabitActivity.class)) {
            finish();
        }
    }

    private void addUserMessage(String message) {
        ChatMessage chatMessage = new ChatMessage(message, ChatMessage.Sender.USER);
        chatMessages.add(chatMessage);
        chatAdapter.notifyItemInserted(chatMessages.size() - 1);
        scrollToBottom();
        updateHaloVisibility();
    }

    private void addAIMessage(String message) {
        ChatMessage chatMessage = new ChatMessage(message, ChatMessage.Sender.AI);
        chatMessages.add(chatMessage);
        chatAdapter.notifyItemInserted(chatMessages.size() - 1);
        scrollToBottom();
        updateHaloVisibility();
    }

    private void fetchAIResponse(String userQuery) {
        Log.d(TAG, "fetchAIResponse called with query: " + userQuery);
        addAIMessage(THINKING_MESSAGE);
        List<ConversationMessage> agentHistory = chatMessages.stream()
                .filter(cm -> !cm.getMessage().equals(THINKING_MESSAGE))
                .map(cm -> {
                    String role = (cm.getSender() == ChatMessage.Sender.USER) ? "user" : "model";
                    return new ConversationMessage(role, cm.getMessage());
                })
                .collect(Collectors.toList());

        // Limit the history to avoid overly long prompts
        List<ConversationMessage> effectiveHistory = takeLastNMessages(agentHistory, MAX_HISTORY_MESSAGES -1); // -1 because the current query is not yet in chatMessages list for role mapping

        executorService.execute(() -> {
            // This runs on a background thread
            // The last userQuery is passed separately and agent will add it with "user" role
            ConversationResult result = habitConvAgent.getConversationalResponseBlocking(userQuery, effectiveHistory);

            mainThreadHandler.post(() -> {
                // This runs back on the main UI thread
                removeThinkingMessage();

                if (result.getSuccess() && result.getResponse() != null) {
                    addAIMessage(result.getResponse());
                } else {
                    String errorMsg = "Sorry, I had trouble understanding that.";
                    if (result.getError() != null && !result.getError().isEmpty()) {
                        errorMsg += " (" + result.getError() + ")";
                        Log.e(TAG, "AI Error: " + result.getError());
                    } else {
                        Log.e(TAG, "AI Error: Unknown error or no response text.");
                    }
                    addAIMessage(errorMsg);
                    Toast.makeText(AIConvActivity.this, "Error: " + (result.getError() != null ? result.getError() : "AI communication failed"), Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private void removeThinkingMessage() {
        if (!chatMessages.isEmpty()) {
            int lastIndex = chatMessages.size() - 1;
            if (chatMessages.get(lastIndex).getMessage().equals(THINKING_MESSAGE) &&
                    chatMessages.get(lastIndex).getSender() == ChatMessage.Sender.AI) {
                chatMessages.remove(lastIndex);
                chatAdapter.notifyItemRemoved(lastIndex);
            }
        }
    }


    private List<ConversationMessage> takeLastNMessages(List<ConversationMessage> history, int n) {
        if (history.size() <= n) {
            return history;
        }
        return new ArrayList<>(history.subList(history.size() - n, history.size()));
    }


    private void updateHaloVisibility() {
        if (haloImageView != null) {
            // Show halo only if there's exactly one message and it's the initial AI greeting.
            // Or if chatMessages is completely empty
            boolean showHalo = chatMessages.isEmpty() ||
                    (chatMessages.size() == 1 && chatMessages.get(0).getSender() == ChatMessage.Sender.AI);
            haloImageView.setVisibility(showHalo ? View.VISIBLE : View.GONE);
        }
    }

    private void scrollToBottom() {
        if (chatAdapter.getItemCount() > 0) {
            conversationRecyclerView.smoothScrollToPosition(chatAdapter.getItemCount() - 1);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        // If you've enabled the back button in the toolbar, this handles its action.
        // Example: navigate back to HomeActivity or simply finish this activity.
        // Intent intent = new Intent(this, HomeActivity.class);
        // intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        // startActivity(intent);
        finish(); // Finishes current activity and goes to the previous one in the stack
        return true;
        // return super.onSupportNavigateUp(); // Default behavior
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}
