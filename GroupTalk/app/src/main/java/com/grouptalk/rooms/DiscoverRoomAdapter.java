package com.grouptalk.rooms;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.grouptalk.R;
import com.grouptalk.common.Room;

import java.util.ArrayList;
import java.util.List;

public class DiscoverRoomAdapter extends RecyclerView.Adapter<DiscoverRoomAdapter.ViewHolder> {

    public interface OnJoinClickListener {
        void onJoinClick(Room room);
    }

    private List<Room> rooms = new ArrayList<>();
    private final OnJoinClickListener listener;

    public DiscoverRoomAdapter(OnJoinClickListener listener) {
        this.listener = listener;
    }

    public void setRooms(List<Room> rooms) {
        this.rooms = rooms;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_discover_room, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(rooms.get(position));
    }

    @Override
    public int getItemCount() { return rooms.size(); }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDescription, tvSubject;
        Button btnJoin;

        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_room_name);
            tvDescription = itemView.findViewById(R.id.tv_room_description);
            tvSubject = itemView.findViewById(R.id.tv_room_subject);
            btnJoin = itemView.findViewById(R.id.btn_join);
        }

        void bind(Room room) {
            tvName.setText(room.getName());
            tvDescription.setText(room.getDescription());
            tvSubject.setText(room.getSubject());
            btnJoin.setOnClickListener(v -> listener.onJoinClick(room));
        }
    }
}
