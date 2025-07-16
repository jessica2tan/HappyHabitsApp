package com.example.happyhabits;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MenuItem; // Added
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull; // Added
import androidx.appcompat.app.ActionBarDrawerToggle; // Added
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat; // Added
import androidx.core.view.GravityCompat; // Added
import androidx.drawerlayout.widget.DrawerLayout; // Added
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.happyhabits.adapters.ChatAdapter;
import com.example.happyhabits.model.ChatMessage;

import com.example.happyhabits.ai.HabitConversationAgent;
import com.example.happyhabits.ai.ConversationMessage;
import com.example.happyhabits.ai.ConversationResult;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView; // Added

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
    private Toolbar toolbar; // This is toolbar_aiconv from your XML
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
        setContentView(R.layout.activity_aiconv); // This XML has the DrawerLayout

        // --- Initialize Toolbar and Drawer ---
        toolbar = findViewById(R.id.toolbar_aiconv); // ID from your XML
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Habit Insights AI");
        }

        drawerLayoutAiConv = findViewById(R.id.drawer_aiconv); // ID from your XML
        navigationViewAiConv = findViewById(R.id.nav_view_aiconv); // ID from your XML

        drawerToggle = new ActionBarDrawerToggle(
                this,
                drawerLayoutAiConv,
                toolbar, // The toolbar you've set up
                R.string.nav_open,
                R.string.nav_close
        );
        // Make the Hamburger icon white
        drawerToggle.getDrawerArrowDrawable().setColor(ContextCompat.getColor(this, android.R.color.white));

        drawerLayoutAiConv.addDrawerListener(drawerToggle);
        drawerToggle.syncState(); // IMPORTANT: This displays the hamburger icon

        setupDrawerContent(navigationViewAiConv);
        // --- End of Toolbar and Drawer Initialization ---

        bottomNavigationView = findViewById(R.id.bottom_navigation_aiconv);
        setupBottomNavigationBar();

        conversationRecyclerView = findViewById(R.id.recyclerViewConversation);
        userInputEditText = findViewById(R.id.user_input_edittext);
        sendButton = findViewById(R.id.send_button);
        haloImageView = findViewById(R.id.halo_image);

        chatMessages = new ArrayList<>();
        chatAdapter = new ChatAdapter(chatMessages);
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
            addAIMessage("Hello! I'm your Habit Insights AI. How can I help you today? 😊");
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
            // Already in AI Chat, just close drawer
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
                // Finish AIConvActivity if navigating to Home to prevent deep back stack
                if (itemId == R.id.nav_home) {
                    finish();
                }
            } catch (Exception e) {
                Log.e(TAG, "Failed to start activity from drawer: " + menuItem.getTitle(), e);
                Toast.makeText(this, "Error opening " + menuItem.getTitle(), Toast.LENGTH_SHORT).show();
            }
        }
        menuItem.setChecked(true); // Highlight the selected item in the drawer
        drawerLayoutAiConv.closeDrawers(); // Close the drawer
    }

    private void setupBottomNavigationBar() {
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_home) {
                startActivityWithFlags(HomeActivity.class, true); // Pass true to finish current
                return true;
            } else if (itemId == R.id.navigation_record_data) {
                startActivityWithFlags(AddDataActivity.class, true); // Pass true to finish current
                return true;
            } else if (itemId == R.id.navigation_add_habit) {
                startActivityWithFlags(AddHabitActivity.class, true); // Pass true to finish current
                return true;
            }
            // No 'else if' for R.id.navigation_ai_conversation here if it's not in the bottom menu
            return false;
        });
    }

    // Updated to accept a boolean to finish current activity
    private void startActivityWithFlags(Class<?> activityClass, boolean finishCurrent) {
        Intent intent = new Intent(AIConvActivity.this, activityClass);
        if (activityClass.equals(HomeActivity.class)) {
            // Clears task and brings Home to top, or starts new if not present
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        }
        startActivity(intent);
        if (finishCurrent) {
            finish(); // Finish current activity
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

        List<ConversationMessage> effectiveHistory = takeLastNMessages(agentHistory, MAX_HISTORY_MESSAGES - 1);

        executorService.execute(() -> {
            ConversationResult result = habitConvAgent.getConversationalResponseBlocking(userQuery, effectiveHistory);
            mainThreadHandler.post(() -> {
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

    // This method is primarily for when you enable a home/up button on the toolbar
    // that is *not* the drawer toggle (e.g., setDisplayHomeAsUpEnabled(true)).
    // For the drawer, onOptionsItemSelected and onBackPressed are more relevant.
    @Override
    public boolean onSupportNavigateUp() {
        // If drawer is open, and user clicks the (now) back arrow, close drawer
        if (drawerLayoutAiConv.isDrawerOpen(GravityCompat.START)) {
            drawerLayoutAiConv.closeDrawer(GravityCompat.START);
            return true;
        }
        // If you had an explicit back arrow (not the hamburger) and want it to finish:
        // finish();
        // return true;
        return super.onSupportNavigateUp(); // Default behavior
    }

    // Handles the hardware back button press
    @Override
    public void onBackPressed() {
        if (drawerLayoutAiConv.isDrawerOpen(GravityCompat.START)) {
            drawerLayoutAiConv.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    // This is crucial for the ActionBarDrawerToggle to handle menu item clicks,
    // especially the hamburger icon to open/close the drawer.
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        // Pass the event to ActionBarDrawerToggle.
        // If it returns true, then it has handled the app icon touch event.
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
