package com.dict311_test2.apdtest2;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskClickListener {

    // Variables for the views
    private RecyclerView recyclerViewTasks;
    private TextView textEmpty;
    private FloatingActionButton fabAddTask;

    // Database helper and adapter
    private DatabaseHelper dbHelper;
    private TaskAdapter taskAdapter;
    private List<Task> taskList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Set the title of the action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Group Name: BudgetBuddy Group Test2");
        }

        // Connect variables to views in the layout
        recyclerViewTasks = findViewById(R.id.recyclerViewTasks);
        textEmpty = findViewById(R.id.textEmpty);
        fabAddTask = findViewById(R.id.fabAddTask);

        // Set up the database
        dbHelper = new DatabaseHelper(this);

        // Set up the RecyclerView
        recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));
        taskList = dbHelper.getAllTasks();
        taskAdapter = new TaskAdapter(this, taskList, this);
        recyclerViewTasks.setAdapter(taskAdapter);

        // Show or hide the empty message
        checkIfEmpty();

        // Set up the FAB (Floating Action Button) to add a new task
        fabAddTask.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Open the AddEditTaskActivity to add a new task
                Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
                startActivity(intent);
            }
        });
    }

    // This runs every time we come back to this activity (eg. after adding a task)
    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    // Reload tasks from the database and refresh the list
    private void loadTasks() {
        taskList = dbHelper.getAllTasks();
        taskAdapter.updateList(taskList);
        checkIfEmpty();
    }

    // Show "no tasks" message if list is empty
    private void checkIfEmpty() {
        if (taskList.isEmpty()) {
            textEmpty.setVisibility(View.VISIBLE);
            recyclerViewTasks.setVisibility(View.GONE);
        } else {
            textEmpty.setVisibility(View.GONE);
            recyclerViewTasks.setVisibility(View.VISIBLE);
        }
    }

    // Called when user taps the edit button on a task
    @Override
    public void onEditClick(Task task) {
        // Only allow editing if task is Pending
        if (!task.isEditable()) {
            Toast.makeText(this, "Completed tasks cannot be edited", Toast.LENGTH_SHORT).show();
            return;
        }

        // Open the AddEditTaskActivity in edit mode
        Intent intent = new Intent(MainActivity.this, AddEditTaskActivity.class);
        intent.putExtra("task", task);
        startActivity(intent);
    }

    // Called when user taps the delete button on a task
    @Override
    public void onDeleteClick(final Task task) {
        // Show a confirmation dialog before deleting
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Task");
        builder.setMessage("Are you sure you want to delete \"" + task.getTitle() + "\"?");

        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dbHelper.deleteTask(task.getTaskID());
                Toast.makeText(MainActivity.this, "Task deleted", Toast.LENGTH_SHORT).show();
                loadTasks();
            }
        });

        builder.setNegativeButton("No", null);
        builder.show();
    }

    // Called when user taps the toggle button to change status
    @Override
    public void onStatusToggle(Task task) {
        // Toggle between Pending and Completed
        String newStatus;
        if (task.getStatus().equals(Task.STATUS_PENDING)) {
            newStatus = Task.STATUS_COMPLETED;
            Toast.makeText(this, "Task marked as completed", Toast.LENGTH_SHORT).show();
        } else {
            newStatus = Task.STATUS_PENDING;
            Toast.makeText(this, "Task marked as pending", Toast.LENGTH_SHORT).show();
        }

        dbHelper.updateTaskStatus(task.getTaskID(), newStatus);
        loadTasks();
    }
}