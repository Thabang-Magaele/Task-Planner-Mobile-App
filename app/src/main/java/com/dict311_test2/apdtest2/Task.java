package com.dict311_test2.apdtest2;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// This is the Task class - it holds all the info about one task
public class Task implements Serializable {

    // Status options for the task
    public static final String STATUS_PENDING = "Pending";
    public static final String STATUS_COMPLETED = "Completed";

    private int taskID;
    private String title;
    private String description;
    private String status;
    private String dateCreated;

    // Empty constructor
    public Task() {
    }

    // Constructor with all fields (used when reading from database)
    public Task(int taskID, String title, String description, String status, String dateCreated) {
        this.taskID = taskID;
        this.title = title;
        this.description = description;
        this.status = status;
        this.dateCreated = dateCreated;
    }

    // Constructor for new tasks (no ID yet, status is pending, date is now)
    public Task(String title, String description) {
        this.title = title;
        this.description = description;
        this.status = STATUS_PENDING;

        // Get today's date and format it nicely
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault());
        this.dateCreated = sdf.format(new Date());
    }

    // Getters and Setters

    public int getTaskID() {
        return taskID;
    }

    public void setTaskID(int taskID) {
        this.taskID = taskID;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }

    // Helper method to check if task can be edited
    public boolean isEditable() {
        return status.equals(STATUS_PENDING);
    }
}