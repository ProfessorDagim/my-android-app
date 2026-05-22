package com.grouptalk.common;

import java.util.Date;

public class Message {
    private String id;
    private String roomId;
    private String senderId;
    private String senderName;
    private String content;
    private boolean isAI;
    private Date createdAt;

    public Message() {}

    public Message(String id, String roomId, String senderId, String senderName,
                   String content, boolean isAI, Date createdAt) {
        this.id = id;
        this.roomId = roomId;
        this.senderId = senderId;
        this.senderName = senderName;
        this.content = content;
        this.isAI = isAI;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public String getRoomId() { return roomId; }
    public String getSenderId() { return senderId; }
    public String getSenderName() { return senderName; }
    public String getContent() { return content; }
    public boolean isAI() { return isAI; }
    public Date getCreatedAt() { return createdAt; }
}
