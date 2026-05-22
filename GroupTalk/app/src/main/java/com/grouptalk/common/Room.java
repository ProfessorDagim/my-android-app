package com.grouptalk.common;

public class Room {
    private String id;
    private String name;
    private String description;
    private String ownerId;
    private boolean isPublic;
    private String subject;

    public Room() {}

    public Room(String id, String name, String description, String ownerId, boolean isPublic, String subject) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.ownerId = ownerId;
        this.isPublic = isPublic;
        this.subject = subject;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getOwnerId() { return ownerId; }
    public boolean isPublic() { return isPublic; }
    public String getSubject() { return subject; }
}
