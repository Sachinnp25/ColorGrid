package com.Sachin.colorgrid;

public class RecentChat {

    private String uid;

    private String name;

    private String lastMessage;

    private long timestamp;

    private int unreadCount;

    private boolean seen;

    public RecentChat() {
    }

    public RecentChat(
            String uid,
            String name,
            String lastMessage,
            long timestamp,
            int unreadCount,
            boolean seen) {

        this.uid = uid;

        this.name = name;

        this.lastMessage = lastMessage;

        this.timestamp = timestamp;

        this.unreadCount = unreadCount;

        this.seen = seen;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLastMessage() {
        return lastMessage;
    }
    public int getUnreadCount() {
        return unreadCount;
    }

    public boolean isSeen() {
        return seen;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public void setUnreadCount(int unreadCount) {
        this.unreadCount = unreadCount;
    }

    public void setSeen(boolean seen) {
        this.seen = seen;
    }
}