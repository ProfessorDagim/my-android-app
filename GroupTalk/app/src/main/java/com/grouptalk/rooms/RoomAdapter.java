package com.grouptalk.rooms;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.grouptalk.R;
import com.grouptalk.common.FirebaseManager;
import com.grouptalk.common.Room;

import java.util.ArrayList;
import java.util.List;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    public interface OnRoomClickListener {
        void onRoomClick(Room room);
        void onDeleteClick(Room room);
    }

    private List<Room> rooms = new ArrayList<>();
    private final OnRoomClickListener listener;

    public RoomAdapter(OnRoomClickListener listener) {
        this.listener = listener;
    }

    public void setRooms(List<Room> rooms) {
        this.rooms = rooms;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_room, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        holder.bind(rooms.get(position));
    }

    @Override
    public int getItemCount() { return rooms.size(); }

    class RoomViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDescription, tvSubject, tvPrivacy;
        ImageButton btnDelete;

        RoomViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_room_name);
            tvDescription = itemView.findViewById(R.id.tv_room_description);
            tvSubject = itemView.findViewById(R.id.tv_room_subject);
            tvPrivacy = itemView.findViewById(R.id.tv_room_privacy);
            btnDelete = itemView.findViewById(R.id.btn_delete_room);
        }

        void bind(Room room) {
            tvName.setText(room.getName());
            tvDescription.setText(room.getDescription());
            tvSubject.setText(room.getSubject());
            tvPrivacy.setText(room.isPublic() ? "Public" : "Private");

            // Show delete button only if current user is the owner
            String currentUid = FirebaseManager.getInstance().getCurrentUserId();
            if (currentUid != null && currentUid.equals(room.getOwnerId())) {
                btnDelete.setVisibility(View.VISIBLE);
                btnDelete.setOnClickListener(v -> listener.onDeleteClick(room));
            } else {
                btnDelete.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> listener.onRoomClick(room));
        }
    }
}
