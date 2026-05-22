package com.grouptalk.rooms;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.lifecycle.Observer;

import com.grouptalk.R;
import com.grouptalk.databinding.DialogCreateRoomBinding;

public class CreateRoomDialog extends Dialog {

    private DialogCreateRoomBinding binding;
    private final RoomViewModel viewModel;
    
    // Define the observer as a field so we can remove it later
    private final Observer<RoomViewModel.RoomStatus> statusObserver = status -> {
        if (status == RoomViewModel.RoomStatus.CREATED) {
            clearInputs();
            dismiss();
        } else if (status == RoomViewModel.RoomStatus.LOADING) {
            binding.btnCreateRoom.setEnabled(false);
            binding.btnCreateRoom.setText("Creating...");
        } else {
            binding.btnCreateRoom.setEnabled(true);
            binding.btnCreateRoom.setText("Create Room");
        }
    };

    public CreateRoomDialog(@NonNull Context context, RoomViewModel viewModel) {
        super(context);
        this.viewModel = viewModel;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DialogCreateRoomBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Make dialog full width
        if (getWindow() != null) {
            getWindow().setLayout(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        // Start observing immediately using observeForever for reliability in a Dialog
        viewModel.getStatus().observeForever(statusObserver);

        binding.btnClose.setOnClickListener(v -> dismiss());

        binding.btnCreateRoom.setOnClickListener(v -> {
            String name = binding.etRoomName.getText().toString().trim();
            String subject = binding.etSubject.getText().toString().trim();
            String description = binding.etDescription.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(getContext(), "Room name is required", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean isPublic = binding.rgPrivacy.getCheckedRadioButtonId() == R.id.rb_public;
            viewModel.createRoom(name, subject, description, isPublic);
        });
    }

    @Override
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        // Remove observer when dialog is gone to prevent memory leaks
        viewModel.getStatus().removeObserver(statusObserver);
    }

    private void clearInputs() {
        if (binding != null) {
            binding.etRoomName.setText("");
            binding.etSubject.setText("");
            binding.etDescription.setText("");
            binding.rgPrivacy.check(R.id.rb_public);
        }
    }
}
