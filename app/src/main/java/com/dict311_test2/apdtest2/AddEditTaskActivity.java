package com.dict311_test2.apdtest2;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddEditTaskActivity extends AppCompatActivity {

    // Variables for the views
    private EditText editTitle, editDescription;
    private Button btnSave, btnCancel;

    // Database helper
    private DatabaseHelper dbHelper;

    // To check if we are editing or adding a new task
    private Task taskToEdit;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        // Connect variables to views
        editTitle = findViewById(R.id.editTitle);
        editDescription = findViewById(R.id.editDescription);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        // Set up the database
        dbHelper = new DatabaseHelper(this);

        // Check if we received a task to edit
        if (getIntent().hasExtra("task")) {
            taskToEdit = (Task) getIntent().getSerializableExtra("task");
            isEditMode = true;

            // Fill in the existing task details
            editTitle.setText(taskToEdit.getTitle());
            editDescription.setText(taskToEdit.getDescription());

            // Change action bar title
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Edit Task");
            }
            btnSave.setText("Update");
        } else {
            // Add new task mode
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Add New Task");
            }
        }

        // Save button click
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTask();
            }
        });

        // Cancel button click
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    // Method to validate inputs and save the task
    private void saveTask() {
        // Get the values from the input fields
        String title = editTitle.getText().toString().trim();
        String description = editDescription.getText().toString().trim();

        // Validation 1: Title cannot be empty
        if (TextUtils.isEmpty(title)) {
            editTitle.setError("Title cannot be empty");
            editTitle.requestFocus();
            return;
        }

        // Validation 2: Description must be at least 10 characters
        if (TextUtils.isEmpty(description)) {
            editDescription.setError("Description cannot be empty");
            editDescription.requestFocus();
            return;
        }

        if (description.length() < 10) {
            editDescription.setError("Description must be at least 10 characters");
            editDescription.requestFocus();
            return;
        }

        // If validation passes, save the task
        if (isEditMode) {
            // Update existing task
            taskToEdit.setTitle(title);
            taskToEdit.setDescription(description);

            int result = dbHelper.updateTask(taskToEdit);
            if (result > 0) {
                Toast.makeText(this, "Task updated successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update task", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Add a new task
            Task newTask = new Task(title, description);
            long result = dbHelper.addTask(newTask);

            if (result > 0) {
                Toast.makeText(this, "Task added successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to add task", Toast.LENGTH_SHORT).show();
            }
        }
    }
}