package com.grouptalk.rooms;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.grouptalk.R;
import com.grouptalk.common.FirebaseManager;
import com.grouptalk.databinding.ActivityDiscoverRoomsBinding;

public class DiscoverRoomsActivity extends AppCompatActivity {

    private ActivityDiscoverRoomsBinding binding;
    private RoomViewModel roomViewModel;
    private DiscoverRoomAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDiscoverRoomsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        roomViewModel = new ViewModelProvider(this).get(RoomViewModel.class);

        setupHeader();
        setupRecyclerView();
        setupBottomNav();
        observeViewModel();

        roomViewModel.loadPublicRooms();
    }

    private void setupHeader() {
        String name = FirebaseManager.getInstance().getCurrentUserName();
        binding.tvWelcome.setText("Join Public Study Rooms");
        binding.tvTitle.setText("Discover Rooms");
    }

    private void setupRecyclerView() {
        adapter = new DiscoverRoomAdapter(room -> {
            roomViewModel.joinRoom(room.getId());
        });
        binding.recyclerRooms.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerRooms.setAdapter(adapter);
    }

    private void observeViewModel() {
        roomViewModel.getStatus().observe(this, status -> {
            binding.progressBar.setVisibility(status == RoomViewModel.RoomStatus.LOADING ? View.VISIBLE : View.GONE);
            if (status == RoomViewModel.RoomStatus.JOINED) {
                Toast.makeText(this, "Room joined!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, MyRoomsActivity.class));
                finish();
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
        binding.bottomNav.setSelectedItemId(R.id.nav_discover);
        binding.bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_home) {
                finish();
                return true;
            }
            return item.getItemId() == R.id.nav_discover;
        });
    }
}
