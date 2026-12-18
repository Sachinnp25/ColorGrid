package com.Sachin.colorgrid;

public class Message {

    String messageId;

    String senderId;

    String message;

    String imageUrl;

    String audioUrl;

    boolean seen;

    boolean edited;
    String replyMessage;

    String replySender;

    long timestamp;

    // EMPTY
    public Message() {
    }

    // FULL CONSTRUCTOR
    public Message(
            String messageId,
            String senderId,
            String message,
            String imageUrl,
            String audioUrl,
            boolean seen,
            boolean edited,
            long timestamp) {

        this.messageId = messageId;

        this.senderId = senderId;

        this.message = message;

        this.imageUrl = imageUrl;

        this.audioUrl = audioUrl;

        this.seen = seen;

        this.edited = edited;

        this.timestamp = timestamp;
    }

    // GETTERS

    public String getMessageId() {
        return messageId;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getMessage() {
        return message;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getAudioUrl() {
        return audioUrl;
    }

    public boolean isSeen() {
        return seen;
    }

    public boolean isEdited() {
        return edited;
    }

    public long getTimestamp() {
        return timestamp;
    }
    public String getReplyMessage() {
        return replyMessage;
    }

    public String getReplySender() {
        return replySender;
    }

    // SETTERS

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setAudioUrl(String audioUrl) {
        this.audioUrl = audioUrl;
    }

    public void setSeen(boolean seen) {
        this.seen = seen;
    }

    public void setEdited(boolean edited) {
        this.edited = edited;
    }
    public void setReplyMessage(String replyMessage) {
        this.replyMessage = replyMessage;
    }

    public void setReplySender(String replySender) {
        this.replySender = replySender;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}