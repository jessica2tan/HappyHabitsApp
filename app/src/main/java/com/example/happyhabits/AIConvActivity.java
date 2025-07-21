package com.example.happyhabits;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.happyhabits.adapters.ChatAdapter;
import com.example.happyhabits.model.ChatMessage;
import com.example.happyhabits.ai.HabitConversationAgent;
import com.example.happyhabits.ai.ConversationMessage;
import com.example.happyhabits.ai.ConversationResult;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class AIConvActivity extends AppCompatActivity {

    private static final String TAG = "AIConvActivity";
    private static final String THINKING_MESSAGE = "Thinking... 🤔";
    private static final int MAX_HISTORY_MESSAGES = 10;

    // Toolbar, Drawer, and Navigation
    private Toolbar toolbar;
    private DrawerLayout drawerLayoutAiConv;
    private NavigationView navigationViewAiConv;
    private ActionBarDrawerToggle drawerToggle;

    // Bottom Navigation
    private BottomNavigationView bottomNavigationView;

    // Chat UI Elements
    private RecyclerView conversationRecyclerView;
    private EditText userInputEditText;
    private ImageButton sendButton;
    private ImageView haloImageView;

    private ChatAdapter chatAdapter;
    private List<ChatMessage> chatMessages;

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

        drawerLayoutAiConv = findViewById(R.id.drawer_aiconv);
        navigationViewAiConv = findViewById(R.id.nav_view_aiconv);

        drawerToggle = new ActionBarDrawerToggle(
                this,
                drawerLayoutAiConv,
                toolbar,
                R.string.nav_open,
                R.string.nav_close
        );
        drawerToggle.getDrawerArrowDrawable().setColor(ContextCompat.getColor(this, android.R.color.white));
        drawerLayoutAiConv.addDrawerListener(drawerToggle);
        drawerToggle.syncState();

        setupDrawerContent(navigationViewAiConv);

        bottomNavigationView = findViewById(R.id.bottom_navigation_aiconv);
        setupBottomNavigationBar();

        conversationRecyclerView = findViewById(R.id.recyclerViewConversation);
        userInputEditText = findViewById(R.id.user_input_edittext);
        sendButton = findViewById(R.id.send_button);
        haloImageView = findViewById(R.id.halo_image);

        chatMessages = new ArrayList<>();
        chatAdapter = new ChatAdapter(chatMessages); // Ensure your ChatAdapter constructor is public
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        conversationRecyclerView.setLayoutManager(layoutManager);
        conversationRecyclerView.setAdapter(chatAdapter);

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
            // Initial greeting message, should not animate
            addAIMessage("Hello! I'm your Habit Insights AI. How can I help you today? 😊", false);
        }
    }

    private void setupDrawerContent(NavigationView navigationView) {
        navigationView.setNavigationItemSelectedListener(
                menuItem -> {
                    selectDrawerItem(menuItem);
                    return true;
                });
    }

    public void selectDrawerItem(MenuItem menuItem) {
        Intent intent = null;
        int itemId = menuItem.getItemId();

        if (itemId == R.id.nav_home) {
            intent = new Intent(this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        } else if (itemId == R.id.nav_tutorial) {
            intent = new Intent(this, TrainingActivity1.class);
        } else if (itemId == R.id.nav_halo_chat) {
            Log.d(TAG, "Drawer: Halo Chat selected (already here).");
        } else if (itemId == R.id.nav_add_score) {
            intent = new Intent(this, AddDataActivity.class);
        } else if (itemId == R.id.nav_add_habit) {
            intent = new Intent(this, AddHabitActivity.class);
        } else if (itemId == R.id.nav_reminders_pi) {
            intent = new Intent(this, RemindandPIActivity.class);
        } else if (itemId == R.id.nav_edit_data) {
            intent = new Intent(this, EditDataActivity.class);
        }
        // Add other cases for your drawer items here

        if (intent != null) {
            try {
                startActivity(intent);
                if (itemId == R.id.nav_home) {
                    finish();
                }
            } catch (Exception e) {
                Log.e(TAG, "Failed to start activity from drawer: " + menuItem.getTitle(), e);
                Toast.makeText(this, "Error opening " + menuItem.getTitle(), Toast.LENGTH_SHORT).show();
            }
        }
        menuItem.setChecked(true);
        drawerLayoutAiConv.closeDrawers();
    }

    private void setupBottomNavigationBar() {
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_home) {
                startActivityWithFlags(HomeActivity.class, true);
                return true;
            } else if (itemId == R.id.navigation_record_data) {
                startActivityWithFlags(AddDataActivity.class, true);
                return true;
            } else if (itemId == R.id.navigation_add_habit) {
                startActivityWithFlags(AddHabitActivity.class, true);
                return true;
            }
            return false;
        });
    }

    private void startActivityWithFlags(Class<?> activityClass, boolean finishCurrent) {
        Intent intent = new Intent(AIConvActivity.this, activityClass);
        if (activityClass.equals(HomeActivity.class)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        }
        startActivity(intent);
        if (finishCurrent) {
            finish();
        }
    }

    private void addUserMessage(String message) {
        // User messages generally don't animate, so use the constructor that defaults isAnimating to false
        ChatMessage chatMessage = new ChatMessage(message, ChatMessage.Sender.USER);
        chatMessages.add(chatMessage);
        chatAdapter.notifyItemInserted(chatMessages.size() - 1);
        // Or if you added addMessage to your adapter:
        // chatAdapter.addMessage(chatMessage);
        scrollToBottom();
        updateHaloVisibility();
    }

    /**
     * Adds a message from the AI to the chat.
     * @param messageString The text of the message.
     * @param shouldAnimate True if the message should have a typewriter animation, false otherwise.
     */
    private void addAIMessage(String messageString, boolean shouldAnimate) {
        ChatMessage chatMessage = new ChatMessage(messageString, ChatMessage.Sender.AI, shouldAnimate);
        chatMessages.add(chatMessage);
        chatAdapter.notifyItemInserted(chatMessages.size() - 1);
        // Or if you added addMessage to your adapter:
        // chatAdapter.addMessage(chatMessage);
        scrollToBottom();
        updateHaloVisibility();
    }

    private void fetchAIResponse(String userQuery) {
        Log.d(TAG, "fetchAIResponse called with query: " + userQuery);
        // "Thinking..." message should not animate
        addAIMessage(THINKING_MESSAGE, false);

        List<ConversationMessage> agentHistory = chatMessages.stream()
                .filter(cm -> !cm.getMessage().equals(THINKING_MESSAGE)) // Exclude "Thinking..." from history
                .map(cm -> {
                    String role = (cm.getSender() == ChatMessage.Sender.USER) ? "user" : "model";
                    return new ConversationMessage(role, cm.getMessage());
                })
                .collect(Collectors.toList());

        List<ConversationMessage> effectiveHistory = takeLastNMessages(agentHistory, MAX_HISTORY_MESSAGES -1); // -1 because current query is not yet part of history for the AI call

        executorService.execute(() -> {
            ConversationResult result = habitConvAgent.getConversationalResponseBlocking(userQuery, effectiveHistory);
            mainThreadHandler.post(() -> {
                removeThinkingMessage();
                if (result.getSuccess() && result.getResponse() != null) {
                    // Actual AI response, should animate
                    addAIMessage(result.getResponse(), true);
                } else {
                    String errorMsg = "Sorry, I had trouble understanding that.";
                    if (result.getError() != null && !result.getError().isEmpty()) {
                        errorMsg += " (" + result.getError() + ")";
                        Log.e(TAG, "AI Error: " + result.getError());
                    } else {
                        Log.e(TAG, "AI Error: Unknown error or no response text.");
                    }
                    // AI error messages, can also animate (optional, but good for consistency)
                    addAIMessage(errorMsg, true);
                    Toast.makeText(AIConvActivity.this, "Error: " + (result.getError() != null ? result.getError() : "AI communication failed"), Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private void removeThinkingMessage() {
        if (!chatMessages.isEmpty()) {
            int lastIndex = chatMessages.size() - 1;
            ChatMessage lastMessage = chatMessages.get(lastIndex);
            if (lastMessage.getMessage().equals(THINKING_MESSAGE) &&
                    lastMessage.getSender() == ChatMessage.Sender.AI) {
                chatMessages.remove(lastIndex);
                chatAdapter.notifyItemRemoved(lastIndex);
                // If you removed a message, the previous message is now the last one.
                // You might need to adjust scroll or visibility if it affects UI significantly.
            }
        }
    }

    private List<ConversationMessage> takeLastNMessages(List<ConversationMessage> history, int n) {
        if (n < 0) return new ArrayList<>(); // Ensure n is not negative
        if (history.size() <= n) {
            return new ArrayList<>(history); // Return a copy
        }
        return new ArrayList<>(history.subList(history.size() - n, history.size()));
    }

    private void updateHaloVisibility() {
        if (haloImageView != null) {
            boolean showHalo = chatMessages.isEmpty() ||
                    (chatMessages.size() == 1 &&
                            chatMessages.get(0).getSender() == ChatMessage.Sender.AI &&
                            !chatMessages.get(0).getMessage().equals(THINKING_MESSAGE) // Don't show for "Thinking"
                    );
            haloImageView.setVisibility(showHalo ? View.VISIBLE : View.GONE);
        }
    }

    private void scrollToBottom() {
        if (chatAdapter != null && chatAdapter.getItemCount() > 0) {
            conversationRecyclerView.smoothScrollToPosition(chatAdapter.getItemCount() - 1);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        if (drawerLayoutAiConv.isDrawerOpen(GravityCompat.START)) {
            drawerLayoutAiConv.closeDrawer(GravityCompat.START);
            return true;
        }
        return super.onSupportNavigateUp();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayoutAiConv.isDrawerOpen(GravityCompat.START)) {
            drawerLayoutAiConv.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}
