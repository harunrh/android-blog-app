package com.example.myfirstapp;

import java.io.Serializable;

/**
 * Message model class - represents a single blog/message entry
 * Serializable allows us to pass this object between Activities
 */
public class Message implements Serializable {
    private int id;
    private String title;
    private String content;
    private String imagePath;
    private long timestamp;
    private boolean isSelected; // For multi-select delete

    // Constructor for creating new messages
    public Message(String title, String content, String imagePath, long timestamp) {
        this.title = title;
        this.content = content;
        this.imagePath = imagePath;
        this.timestamp = timestamp;
        this.isSelected = false;
    }

    // Constructor including ID (for existing messages from database)
    public Message(int id, String title, String content, String imagePath, long timestamp) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.imagePath = imagePath;
        this.timestamp = timestamp;
        this.isSelected = false;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }
}