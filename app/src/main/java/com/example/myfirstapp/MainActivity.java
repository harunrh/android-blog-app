package com.example.myfirstapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/**
 * MainActivity - Displays list of all messages
 * Handles viewing, searching, and deleting messages
 */
public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MessageAdapter messageAdapter;
    private DatabaseHelper databaseHelper;
    private List<Message> messageList;
    private TextView emptyView;
    private FloatingActionButton fabAdd;
    private LinearLayout bottomBar;
    private Button btnDeleteSelected, btnCancel;

    private boolean isMultiSelectMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Initialize views
        recyclerView = findViewById(R.id.recyclerView);
        emptyView = findViewById(R.id.emptyView);
        fabAdd = findViewById(R.id.fabAdd);
        bottomBar = findViewById(R.id.bottomBar);
        btnDeleteSelected = findViewById(R.id.btnDeleteSelected);
        btnCancel = findViewById(R.id.btnCancel);

        // Initialize database
        databaseHelper = new DatabaseHelper(this);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        messageList = new ArrayList<>();
        messageAdapter = new MessageAdapter(this, messageList);
        recyclerView.setAdapter(messageAdapter);

        // Load messages from database
        loadMessages();

        // Setup FAB click listener
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditMessageActivity.class);
            startActivity(intent);
        });

        // Setup item click listeners in adapter
        messageAdapter.setOnItemClickListener(new MessageAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Message message) {
                if (!isMultiSelectMode) {
                    // Open message detail view
                    Intent intent = new Intent(MainActivity.this, ViewMessageActivity.class);
                    intent.putExtra("message", message);
                    startActivity(intent);
                }
            }

            @Override
            public void onItemLongClick(Message message) {
                // Enable multi-select mode
                if (!isMultiSelectMode) {
                    enableMultiSelectMode();
                    // Automatically select the long-pressed item
                    message.setSelected(true);
                    messageAdapter.notifyDataSetChanged();
                }
            }
        });

        // Delete selected button
        btnDeleteSelected.setOnClickListener(v -> deleteSelectedMessages());

        // Cancel button
        btnCancel.setOnClickListener(v -> disableMultiSelectMode());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload messages when returning to this activity
        loadMessages();
    }

    /**
     * Load all messages from database and display
     */
    private void loadMessages() {
        messageList.clear();
        messageList.addAll(databaseHelper.getAllMessages());
        messageAdapter.notifyDataSetChanged();

        // Show empty view if no messages
        if (messageList.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Search messages by query
     */
    private void searchMessages(String query) {
        messageList.clear();
        if (query.isEmpty()) {
            messageList.addAll(databaseHelper.getAllMessages());
        } else {
            messageList.addAll(databaseHelper.searchMessages(query));
        }
        messageAdapter.notifyDataSetChanged();

        if (messageList.isEmpty()) {
            Toast.makeText(this, "No messages found", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Enable multi-select mode for deleting multiple messages
     */
    private void enableMultiSelectMode() {
        isMultiSelectMode = true;
        messageAdapter.setMultiSelectMode(true);
        bottomBar.setVisibility(View.VISIBLE);
        fabAdd.hide();
    }

    /**
     * Disable multi-select mode
     */
    private void disableMultiSelectMode() {
        isMultiSelectMode = false;
        messageAdapter.setMultiSelectMode(false);
        messageAdapter.clearSelections();
        bottomBar.setVisibility(View.GONE);
        fabAdd.show();
    }

    /**
     * Delete all selected messages
     */
    private void deleteSelectedMessages() {
        List<Integer> selectedIds = new ArrayList<>();
        for (Message message : messageList) {
            if (message.isSelected()) {
                selectedIds.add(message.getId());
            }
        }

        if (selectedIds.isEmpty()) {
            Toast.makeText(this, "No messages selected", Toast.LENGTH_SHORT).show();
            return;
        }

        // Confirm deletion
        new AlertDialog.Builder(this)
                .setTitle("Delete Messages")
                .setMessage("Delete " + selectedIds.size() + " message(s)?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    databaseHelper.deleteMessages(selectedIds);
                    Toast.makeText(MainActivity.this,
                            selectedIds.size() + " message(s) deleted", Toast.LENGTH_SHORT).show();
                    disableMultiSelectMode();
                    loadMessages();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);

        // Setup search view
        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        searchView.setQueryHint("Search messages...");

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchMessages(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                searchMessages(newText);
                return true;
            }
        });

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_search) {
            return true;
        } else if (id == R.id.action_select_all) {
            if (!isMultiSelectMode) {
                enableMultiSelectMode();
            }
            messageAdapter.selectAll();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        if (isMultiSelectMode) {
            disableMultiSelectMode();
        } else {
            super.onBackPressed();
        }
    }
}