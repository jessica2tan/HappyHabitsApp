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

import androidx.activity.OnBackPressedCallback;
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

import com.google.android.material.bottomappbar.BottomAppBar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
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

    private Toolbar toolbar;
    private DrawerLayout drawerLayoutAiConv;
    private NavigationView navigationViewAiConv;
    private ActionBarDrawerToggle drawerToggle;

    private BottomAppBar bottomAppBarAiConv;
    private BottomNavigationView bottomNavViewInBarAiConv;
    private FloatingActionButton fabAiConvPage;
    private FloatingActionButton haloFabAiConv;


    private RecyclerView conversationRecyclerView;
    private EditText userInputEditText;
    private ImageButton sendButton;
    private ImageView haloImageView;

    private ChatAdapter chatAdapter;
    private List<ChatMessage> chatMessages;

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
            getSupportActionBar().setTitle("Talk to Halo");
        }

        drawerLayoutAiConv = findViewById(R.id.drawer_layout_aiconv);
        navigationViewAiConv = findViewById(R.id.nav_view_aiconv);

        if (toolbar != null && drawerLayoutAiConv != null) {
            drawerToggle = new ActionBarDrawerToggle(
                    this,
                    drawerLayoutAiConv,
                    toolbar,
                    R.string.nav_open,
                    R.string.nav_close
            );
            drawerToggle.getDrawerArrowDrawable().setColor(ContextCompat.getColor(this, R.color.theme_gold));
            drawerLayoutAiConv.addDrawerListener(drawerToggle);
            drawerToggle.syncState();
        }

        if (navigationViewAiConv != null) {
            setupDrawerContent(navigationViewAiConv);
        }

        bottomAppBarAiConv = findViewById(R.id.bottom_app_bar_aiconv);
        bottomNavViewInBarAiConv = findViewById(R.id.bottom_navigation_view_in_bar_aiconv);
        fabAiConvPage = findViewById(R.id.fab_aiconv_page);

        setupBottomNavigationAndFab();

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

        if (sendButton != null) {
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
        }

        if (chatMessages.isEmpty()) {
            addAIMessage("Hello! I'm your Habit Insights AI. How can I help you today? 😊", false);
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayoutAiConv != null && drawerLayoutAiConv.isDrawerOpen(GravityCompat.START)) {
                    drawerLayoutAiConv.closeDrawer(GravityCompat.START);
                } else {
                    AIConvActivity.super.onBackPressed();
                }
            }
        });

        if (haloFabAiConv != null) {
            haloFabAiConv.setOnClickListener(v -> {
                Log.d(TAG, "Halo FAB in AIConvActivity clicked - no specific action defined yet.");
                Toast.makeText(AIConvActivity.this, "AI Assistant Active", Toast.LENGTH_SHORT).show();
            });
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
        boolean finishCurrent = false;

        if (itemId == R.id.nav_home) {
            intent = new Intent(this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            finishCurrent = true;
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

        if (intent != null) {
            try {
                startActivity(intent);
                if (finishCurrent) {
                    finish();
                }
            } catch (Exception e) {
                Log.e(TAG, "Failed to start activity from drawer: " + menuItem.getTitle(), e);
                Toast.makeText(this, "Error opening " + menuItem.getTitle(), Toast.LENGTH_SHORT).show();
            }
        }
        menuItem.setChecked(true);
        if (drawerLayoutAiConv != null) {
            drawerLayoutAiConv.closeDrawers();
        }
    }

    private void setupBottomNavigationAndFab() {
        if (fabAiConvPage != null) {
            fabAiConvPage.setOnClickListener(v -> {
                Intent intent = new Intent(AIConvActivity.this, HomeActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }

        if (bottomNavViewInBarAiConv != null) {
            bottomNavViewInBarAiConv.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.navigation_record_data) {
                    startActivityWithFlags(AddDataActivity.class, false);
                    return true;
                } else if (itemId == R.id.navigation_add_habit) {
                    startActivityWithFlags(AddHabitActivity.class, false);
                    return true;
                } else if (itemId == R.id.navigation_home) {
                    startActivityWithFlags(HomeActivity.class, true);
                    return true;
                }
                return false;
            });
            if (bottomNavViewInBarAiConv.getMenu().findItem(R.id.navigation_home) != null) {
                bottomNavViewInBarAiConv.getMenu().findItem(R.id.navigation_home).setChecked(false);
            }
        }
    }


    private void startActivityWithFlags(Class<?> activityClass, boolean finishCurrentAndClearTop) {
        Intent intent = new Intent(AIConvActivity.this, activityClass);
        if (finishCurrentAndClearTop) {
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        }
        startActivity(intent);
        if (finishCurrentAndClearTop) {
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

    private void addAIMessage(String messageString, boolean shouldAnimate) {
        ChatMessage chatMessage = new ChatMessage(messageString, ChatMessage.Sender.AI, shouldAnimate);
        chatMessages.add(chatMessage);
        chatAdapter.notifyItemInserted(chatMessages.size() - 1);
        scrollToBottom();
        updateHaloVisibility();
    }

    private void fetchAIResponse(String userQuery) {
        addAIMessage(THINKING_MESSAGE, false);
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
                    addAIMessage(result.getResponse(), true);
                } else {
                    String errorMsg = "Sorry, I had trouble understanding that.";
                    if (result.getError() != null && !result.getError().isEmpty()) {
                        errorMsg += " (" + result.getError() + ")";
                    }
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
            }
        }
    }

    private List<ConversationMessage> takeLastNMessages(List<ConversationMessage> history, int n) {
        if (n < 0) return new ArrayList<>();
        if (history.size() <= n) {
            return new ArrayList<>(history);
        }
        return new ArrayList<>(history.subList(history.size() - n, history.size()));
    }

    private void updateHaloVisibility() {
        if (haloImageView != null) {
            boolean showHalo = chatMessages.isEmpty() ||
                    (chatMessages.size() == 1 &&
                            chatMessages.get(0).getSender() == ChatMessage.Sender.AI &&
                            !chatMessages.get(0).getMessage().equals(THINKING_MESSAGE)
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
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (drawerToggle != null && drawerToggle.onOptionsItemSelected(item)) {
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
