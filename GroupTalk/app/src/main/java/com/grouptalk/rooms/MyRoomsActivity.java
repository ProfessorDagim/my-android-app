package com.grouptalk.rooms;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.grouptalk.R;
import com.grouptalk.auth.AuthViewModel;
import com.grouptalk.auth.LoginActivity;
import com.grouptalk.common.FirebaseManager;
import com.grouptalk.common.Room;
import com.grouptalk.databinding.ActivityMyRoomsBinding;

public class MyRoomsActivity extends AppCompatActivity {

    private ActivityMyRoomsBinding binding;
    private RoomViewModel roomViewModel;
    private AuthViewModel authViewModel;
    private RoomAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMyRoomsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        roomViewModel = new ViewModelProvider(this).get(RoomViewModel.class);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        setupRecyclerView();
        setupHeader();
        setupBottomNav();
        observeViewModel();

        roomViewModel.loadJoinedRooms();
    }

    private void setupHeader() {
        String name = FirebaseManager.getInstance().getCurrentUserName();
        binding.tvWelcome.setText("Welcome back, " + (name != null ? name : "Guest") + "!");
        binding.tvTitle.setText("My Study Rooms");
        binding.btnLogout.setOnClickListener(v -> authViewModel.logout());

        authViewModel.getStatus().observe(this, status -> {
            if (status == AuthViewModel.AuthStatus.UNAUTHENTICATED) {
                startActivity(new Intent(this, LoginActivity.class));
                finishAffinity();
            }
        });
    }

    private void setupRecyclerView() {
        adapter = new RoomAdapter(new RoomAdapter.OnRoomClickListener() {
            @Override
            public void onRoomClick(Room room) {
                Intent intent = new Intent(MyRoomsActivity.this, com.grouptalk.chat.ChatActivity.class);
                intent.putExtra("roomId", room.getId());
                intent.putExtra("roomName", room.getName());
                intent.putExtra("userId", FirebaseManager.getInstance().getCurrentUserId());
                intent.putExtra("userName", FirebaseManager.getInstance().getCurrentUserName());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Room room) {
                new androidx.appcompat.app.AlertDialog.Builder(MyRoomsActivity.this)
                    .setTitle("Delete Room")
                    .setMessage("Are you sure you want to delete this room? This cannot be undone.")
                    .setPositiveButton("Delete", (dialog, which) -> roomViewModel.deleteRoom(room.getId()))
                    .setNegativeButton("Cancel", null)
                    .show();
            }
        });
        binding.recyclerRooms.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerRooms.setAdapter(adapter);
    }

    private void observeViewModel() {
        roomViewModel.getStatus().observe(this, status -> {
            binding.progressBar.setVisibility(status == RoomViewModel.RoomStatus.LOADING ? View.VISIBLE : View.GONE);
            if (status == RoomViewModel.RoomStatus.CREATED) {
                Toast.makeText(this, "Room created successfully!", Toast.LENGTH_SHORT).show();
                roomViewModel.loadJoinedRooms(); // Refresh the list
            }
        });

        roomViewModel.getRooms().observe(this, rooms -> {
            adapter.setRooms(rooms);
            binding.tvEmpty.setVisibility(rooms.isEmpty() ? View.VISIBLE : View.GONE);
        });

        roomViewModel.getErrorMessage().observe(this, msg -> {
            if (msg != null) Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        });
    }

    private void setupBottomNav() {
        binding.bottomNav.setSelectedItemId(R.id.nav_home);
        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_discover) {
                startActivity(new Intent(this, DiscoverRoomsActivity.class));
                return true;
            }
            return id == R.id.nav_home;
        });

        binding.fabCreateRoom.setOnClickListener(v -> {
            CreateRoomDialog dialog = new CreateRoomDialog(this, roomViewModel);
            dialog.setOwnerActivity(this); // Explicitly set the owner activity
            dialog.show();
        });
    }
}
