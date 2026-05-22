package com.grouptalk.rooms;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.grouptalk.common.FirebaseManager;
import com.grouptalk.common.Room;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RoomViewModel extends ViewModel {

    public enum RoomStatus { IDLE, LOADING, LOADED, CREATED, JOINED, ERROR }

    private final MutableLiveData<RoomStatus> status = new MutableLiveData<>(RoomStatus.IDLE);
    private final MutableLiveData<List<Room>> rooms = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    private final DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference();
    private final String currentUid = FirebaseManager.getInstance().getCurrentUserId();

    public LiveData<RoomStatus> getStatus() { return status; }
    public LiveData<List<Room>> getRooms() { return rooms; }
    public LiveData<String> getErrorMessage() { return errorMessage; }

    public void loadJoinedRooms() {
        if (currentUid == null) return;
        status.setValue(RoomStatus.LOADING);
        
        dbRef.child("users").child(currentUid).child("joinedRooms")
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    List<String> roomIds = new ArrayList<>();
                    for (DataSnapshot doc : snapshot.getChildren()) roomIds.add(doc.getKey());
                    if (roomIds.isEmpty()) {
                        rooms.setValue(new ArrayList<>());
                        status.setValue(RoomStatus.LOADED);
                        return;
                    }
                    fetchRoomsByIds(roomIds);
                }

                @Override
                public void onCancelled(DatabaseError error) {
                    errorMessage.setValue(error.getMessage());
                    status.setValue(RoomStatus.ERROR);
                }
            });
    }

    private void fetchRoomsByIds(List<String> ids) {
        List<Room> result = new ArrayList<>();
        final int[] remaining = {ids.size()};
        for (String id : ids) {
            dbRef.child("rooms").child(id).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        result.add(snapshotToRoom(snapshot));
                    }
                    remaining[0]--;
                    if (remaining[0] == 0) {
                        rooms.setValue(result);
                        status.setValue(RoomStatus.LOADED);
                    }
                }

                @Override
                public void onCancelled(DatabaseError error) {}
            });
        }
    }

    public void loadPublicRooms() {
        status.setValue(RoomStatus.LOADING);
        dbRef.child("rooms").orderByChild("isPublic").equalTo(true)
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    List<Room> result = new ArrayList<>();
                    for (DataSnapshot doc : snapshot.getChildren()) result.add(snapshotToRoom(doc));
                    rooms.setValue(result);
                    status.setValue(RoomStatus.LOADED);
                }

                @Override
                public void onCancelled(DatabaseError error) {
                    errorMessage.setValue(error.getMessage());
                    status.setValue(RoomStatus.ERROR);
                }
            });
    }

    public void createRoom(String name, String subject, String description, boolean isPublic) {
        if (currentUid == null) return;
        status.setValue(RoomStatus.LOADING);

        String roomId = dbRef.child("rooms").push().getKey();
        if (roomId == null) return;

        Map<String, Object> roomData = new HashMap<>();
        roomData.put("id", roomId);
        roomData.put("name", name);
        roomData.put("description", description);
        roomData.put("ownerId", currentUid);
        roomData.put("isPublic", isPublic);
        roomData.put("subject", subject);
        roomData.put("createdAt", System.currentTimeMillis());

        dbRef.child("rooms").child(roomId).setValue(roomData)
            .addOnSuccessListener(v -> {
                Map<String, Object> joined = new HashMap<>();
                joined.put("joinedAt", System.currentTimeMillis());
                dbRef.child("rooms").child(roomId).child("members").child(currentUid).setValue(joined);
                dbRef.child("users").child(currentUid).child("joinedRooms").child(roomId).setValue(joined)
                    .addOnSuccessListener(v2 -> status.setValue(RoomStatus.CREATED));
            })
            .addOnFailureListener(e -> {
                errorMessage.setValue(e.getMessage());
                status.setValue(RoomStatus.ERROR);
            });
    }

    public void joinRoom(String roomId) {
        if (currentUid == null) return;
        status.setValue(RoomStatus.LOADING);
        Map<String, Object> data = new HashMap<>();
        data.put("joinedAt", System.currentTimeMillis());

        dbRef.child("rooms").child(roomId).child("members").child(currentUid).setValue(data)
            .addOnSuccessListener(v ->
                dbRef.child("users").child(currentUid).child("joinedRooms").child(roomId).setValue(data)
                    .addOnSuccessListener(v2 -> status.setValue(RoomStatus.JOINED))
                    .addOnFailureListener(e -> {
                        errorMessage.setValue(e.getMessage());
                        status.setValue(RoomStatus.ERROR);
                    }))
            .addOnFailureListener(e -> {
                errorMessage.setValue(e.getMessage());
                status.setValue(RoomStatus.ERROR);
            });
    }

    public void deleteRoom(String roomId) {
        if (currentUid == null) return;
        status.setValue(RoomStatus.LOADING);
        
        // Remove from rooms list
        dbRef.child("rooms").child(roomId).removeValue()
            .addOnSuccessListener(v -> {
                // Also remove from user's joined rooms
                dbRef.child("users").child(currentUid).child("joinedRooms").child(roomId).removeValue()
                    .addOnSuccessListener(v2 -> {
                        status.setValue(RoomStatus.LOADED);
                        loadJoinedRooms(); // Refresh the list
                    });
            })
            .addOnFailureListener(e -> {
                errorMessage.setValue(e.getMessage());
                status.setValue(RoomStatus.ERROR);
            });
    }

    private Room snapshotToRoom(DataSnapshot snapshot) {
        return new Room(
            snapshot.getKey(),
            snapshot.child("name").getValue(String.class),
            snapshot.child("description").getValue(String.class),
            snapshot.child("ownerId").getValue(String.class),
            Boolean.TRUE.equals(snapshot.child("isPublic").getValue(Boolean.class)),
            snapshot.child("subject").getValue(String.class)
        );
    }
}
