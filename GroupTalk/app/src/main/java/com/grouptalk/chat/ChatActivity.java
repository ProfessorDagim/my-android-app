package com.grouptalk.chat;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.grouptalk.R;
import com.grouptalk.databinding.ActivityChatBinding;

public class ChatActivity extends AppCompatActivity {

    private ActivityChatBinding binding;
    private ChatViewModel viewModel;
    private MessageAdapter adapter;

    private String roomId, roomName, userId, userName;
    private boolean aiAssistantActive = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        roomId = getIntent().getStringExtra("roomId");
        roomName = getIntent().getStringExtra("roomName");
        userId = getIntent().getStringExtra("userId");
        userName = getIntent().getStringExtra("userName");

        viewModel = new ViewModelProvider(this).get(ChatViewModel.class);

        setupToolbar();
        setupRecyclerView();
        setupAiToggle();
        setupSendButton();
        observeViewModel();

        viewModel.loadMessages(roomId);
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(roomName);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        adapter = new MessageAdapter(userId);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        binding.recyclerMessages.setLayoutManager(layoutManager);
        binding.recyclerMessages.setAdapter(adapter);
    }

    private void setupAiToggle() {
        updateAiToggleUI();
        binding.btnAiToggle.setOnClickListener(v -> {
            aiAssistantActive = !aiAssistantActive;
            updateAiToggleUI();
        });
    }

    private void updateAiToggleUI() {
        if (aiAssistantActive) {
            binding.btnAiToggle.setText("AI Assistant Active");
            binding.btnAiToggle.setBackgroundColor(getResources().getColor(R.color.ai_active, null));
        } else {
            binding.btnAiToggle.setText("Ask AI Assistant");
            binding.btnAiToggle.setBackgroundColor(getResources().getColor(R.color.primary_dark, null));
        }
    }

    private void setupSendButton() {
        binding.btnSend.setOnClickListener(v -> {
            String text = binding.etMessage.getText().toString().trim();
            if (text.isEmpty()) return;

            // Always send the human message
            viewModel.sendMessage(roomId, userId, userName, text);

            // If AI mode is active, also send to AI
            if (aiAssistantActive) {
                viewModel.sendAiMessage(roomId, text);
            }

            binding.etMessage.setText("");
        });
    }

    private void observeViewModel() {
        viewModel.getStatus().observe(this, status -> {
            boolean isLoading = status == ChatViewModel.ChatStatus.LOADING;
            boolean isAiThinking = status == ChatViewModel.ChatStatus.AI_THINKING;

            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.aiAnalyzingBar.setVisibility(isAiThinking ? View.VISIBLE : View.GONE);
        });

        viewModel.getMessages().observe(this, messages -> {
            adapter.setMessages(messages);
            if (!messages.isEmpty()) {
                binding.recyclerMessages.scrollToPosition(messages.size() - 1);
            }
        });

        viewModel.getErrorMessage().observe(this, msg -> {
            if (msg != null) Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        });
    }
}
