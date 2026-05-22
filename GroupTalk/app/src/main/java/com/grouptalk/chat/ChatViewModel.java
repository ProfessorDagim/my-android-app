package com.grouptalk.chat;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.grouptalk.common.FirebaseManager;
import com.grouptalk.common.Message;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatViewModel extends ViewModel {

    public enum ChatStatus { IDLE, LOADING, LOADED, SENDING, AI_THINKING, ERROR }

    private final MutableLiveData<ChatStatus> status = new MutableLiveData<>(ChatStatus.IDLE);
    private final MutableLiveData<List<Message>> messages = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    private final DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference();
    private final GeminiService geminiService = new GeminiService();
    private ChildEventListener chatListener;

    public LiveData<ChatStatus> getStatus() { return status; }
    public LiveData<List<Message>> getMessages() { return messages; }
    public LiveData<String> getErrorMessage() { return errorMessage; }

    public void loadMessages(String roomId) {
        if (chatListener != null) return; // Already listening

        status.setValue(ChatStatus.LOADING);
        chatListener = new ChildEventListener() {
            @Override
            public void onChildAdded(DataSnapshot snapshot, String previousChildName) {
                List<Message> currentMessages = new ArrayList<>(messages.getValue());
                currentMessages.add(snapshotToMessage(snapshot));
                messages.setValue(currentMessages);
                status.setValue(ChatStatus.LOADED);
            }

            @Override
            public void onChildChanged(DataSnapshot snapshot, String previousChildName) {}
            @Override
            public void onChildRemoved(DataSnapshot snapshot) {}
            @Override
            public void onChildMoved(DataSnapshot snapshot, String previousChildName) {}
            @Override
            public void onCancelled(DatabaseError error) {
                errorMessage.setValue(error.getMessage());
                status.setValue(ChatStatus.ERROR);
            }
        };

        dbRef.child("rooms").child(roomId).child("messages").addChildEventListener(chatListener);
    }

    public void sendMessage(String roomId, String senderId, String senderName, String content) {
        status.setValue(ChatStatus.SENDING);
        String messageId = dbRef.child("rooms").child(roomId).child("messages").push().getKey();
        if (messageId == null) return;

        Map<String, Object> data = new HashMap<>();
        data.put("id", messageId);
        data.put("roomId", roomId);
        data.put("senderId", senderId);
        data.put("senderName", senderName);
        data.put("content", content);
        data.put("isAI", false);
        data.put("createdAt", System.currentTimeMillis());

        dbRef.child("rooms").child(roomId).child("messages").child(messageId).setValue(data)
            .addOnFailureListener(e -> {
                errorMessage.setValue(e.getMessage());
                status.setValue(ChatStatus.ERROR);
            });
    }

    public void sendAiMessage(String roomId, String prompt) {
        status.setValue(ChatStatus.AI_THINKING);
        geminiService.generateResponse(prompt, new GeminiService.AiCallback() {
            @Override
            public void onSuccess(String result) {
                String messageId = dbRef.child("rooms").child(roomId).child("messages").push().getKey();
                if (messageId == null) return;

                Map<String, Object> data = new HashMap<>();
                data.put("id", messageId);
                data.put("roomId", roomId);
                data.put("senderId", "AI");
                data.put("senderName", "AI Assistant");
                data.put("content", result);
                data.put("isAI", true);
                data.put("createdAt", System.currentTimeMillis());

                dbRef.child("rooms").child(roomId).child("messages").child(messageId).setValue(data)
                    .addOnFailureListener(e -> {
                        errorMessage.setValue(e.getMessage());
                        status.setValue(ChatStatus.ERROR);
                    });
            }

            @Override
            public void onError(String error) {
                errorMessage.setValue(error);
                status.setValue(ChatStatus.ERROR);
            }
        });
    }

    private Message snapshotToMessage(DataSnapshot snapshot) {
        return new Message(
            snapshot.getKey(),
            snapshot.child("roomId").getValue(String.class),
            snapshot.child("senderId").getValue(String.class),
            snapshot.child("senderName").getValue(String.class),
            snapshot.child("content").getValue(String.class),
            Boolean.TRUE.equals(snapshot.child("isAI").getValue(Boolean.class)),
            new Date(snapshot.child("createdAt").getValue(Long.class) != null ? snapshot.child("createdAt").getValue(Long.class) : System.currentTimeMillis())
        );
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        // Ideally we'd need roomId here to remove the listener, 
        // but for simplicity we'll let it be for now or handle it in Activity
    }
}
