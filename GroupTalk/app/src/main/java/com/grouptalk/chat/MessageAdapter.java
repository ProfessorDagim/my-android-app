package com.grouptalk.chat;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.grouptalk.R;
import com.grouptalk.common.Message;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    private static final int VIEW_TYPE_USER = 0;
    private static final int VIEW_TYPE_OTHER = 1;
    private static final int VIEW_TYPE_AI = 2;

    private List<Message> messages = new ArrayList<>();
    private final String currentUserId;
    private final SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());

    public MessageAdapter(String currentUserId) {
        this.currentUserId = currentUserId;
    }

    public void setMessages(List<Message> messages) {
        this.messages = messages;
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        Message msg = messages.get(position);
        if (msg.isAI()) return VIEW_TYPE_AI;
        if (msg.getSenderId().equals(currentUserId)) return VIEW_TYPE_USER;
        return VIEW_TYPE_OTHER;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout;
        if (viewType == VIEW_TYPE_USER) layout = R.layout.item_message_user;
        else if (viewType == VIEW_TYPE_AI) layout = R.layout.item_message_ai;
        else layout = R.layout.item_message_other;

        View view = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        holder.bind(messages.get(position));
    }

    @Override
    public int getItemCount() { return messages.size(); }

    class MessageViewHolder extends RecyclerView.ViewHolder {
        TextView tvSenderName, tvContent, tvTime;

        MessageViewHolder(View itemView) {
            super(itemView);
            tvSenderName = itemView.findViewById(R.id.tv_sender_name);
            tvContent = itemView.findViewById(R.id.tv_content);
            tvTime = itemView.findViewById(R.id.tv_time);
        }

        void bind(Message message) {
            if (tvSenderName != null) tvSenderName.setText(message.getSenderName());
            tvContent.setText(message.getContent());
            tvTime.setText(message.getCreatedAt() != null ? sdf.format(message.getCreatedAt()) : "");
        }
    }
}
