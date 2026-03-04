package com.example.myfirstapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.FileProvider;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * ViewMessageActivity - Display full message content
 * Allows editing, deleting, and sharing messages
 */
public class ViewMessageActivity extends AppCompatActivity {

    private TextView textTitle, textContent, textTimestamp;
    private ImageView imageView;
    private DatabaseHelper databaseHelper;
    private Message message;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view);

        // Initialize toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Enable back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Initialize views
        textTitle = findViewById(R.id.textTitle);
        textContent = findViewById(R.id.textContent);
        textTimestamp = findViewById(R.id.textTimestamp);
        imageView = findViewById(R.id.imageView);

        databaseHelper = new DatabaseHelper(this);

        // Get message from intent
        Intent intent = getIntent();
        if (intent.hasExtra("message")) {
            message = (Message) intent.getSerializableExtra("message");
            displayMessage();
        }

        // Share on Facebook button
        Button btnShareFacebook = findViewById(R.id.btnShareFacebook);
        btnShareFacebook.setOnClickListener(v -> shareOnFacebook());

        // Upload to Cloud button
        Button btnUploadBlogger = findViewById(R.id.btnUploadBlogger);
        btnUploadBlogger.setOnClickListener(v -> uploadToBlogger());
    }

    /**
     * Display message content
     */
    private void displayMessage() {
        if (message != null) {
            textTitle.setText(message.getTitle());
            textContent.setText(message.getContent());

            // Format timestamp
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault());
            String formattedDate = sdf.format(new Date(message.getTimestamp()));
            textTimestamp.setText(formattedDate);

            // Display image if available
            if (message.getImagePath() != null && !message.getImagePath().isEmpty()) {
                File imgFile = new File(message.getImagePath());
                if (imgFile.exists()) {
                    Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                    imageView.setImageBitmap(bitmap);
                    imageView.setVisibility(View.VISIBLE);
                }
            } else {
                imageView.setVisibility(View.GONE);
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.view_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_edit) {
            editMessage();
            return true;
        } else if (id == R.id.action_delete) {
            deleteMessage();
            return true;
        } else if (id == R.id.action_share) {
            shareMessage();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    /**
     * Open edit activity for this message
     */
    private void editMessage() {
        Intent intent = new Intent(this, AddEditMessageActivity.class);
        intent.putExtra("message", message);
        startActivity(intent);
        finish(); // Close this activity so we return to main list after editing
    }

    /**
     * Delete this message with confirmation
     */
    private void deleteMessage() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Message")
                .setMessage("Are you sure you want to delete this message?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    databaseHelper.deleteMessage(message.getId());
                    Toast.makeText(this, "Message deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Share message using Android Share Intent
     * This is requirement 5 of the assessment
     */
    private void shareMessage() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);

        // Build share text
        String shareText = message.getTitle() + "\n\n" + message.getContent();

        if (message.getImagePath() != null && !message.getImagePath().isEmpty()) {
            // Share with image
            File imageFile = new File(message.getImagePath());
            if (imageFile.exists()) {
                Uri imageUri = FileProvider.getUriForFile(this,
                        "com.example.myfirstapp.fileprovider", imageFile);

                shareIntent.setType("image/*");
                shareIntent.putExtra(Intent.EXTRA_STREAM, imageUri);
                shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            }
        } else {
            // Share text only
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        }

        shareIntent.putExtra(Intent.EXTRA_SUBJECT, message.getTitle());

        // Show share chooser
        startActivity(Intent.createChooser(shareIntent, "Share via"));
    }

    /**
     * Share message on Facebook
     */
    private void shareOnFacebook() {
        // Build share text
        String shareText = message.getTitle() + "\n\n" + message.getContent();

        // Create intent to share
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);

        // List of Facebook package names to try
        String[] facebookPackages = {
                "com.facebook.katana",      // Facebook
                "com.facebook.lite",        // Facebook Lite
                "com.facebook.orca"         // Facebook Messenger (backup)
        };

        boolean facebookFound = false;

        // Try each Facebook package
        for (String packageName : facebookPackages) {
            shareIntent.setPackage(packageName);
            try {
                startActivity(shareIntent);
                facebookFound = true;
                break; // Successfully opened, exit loop
            } catch (Exception e) {
                // This package not found, try next one
                continue;
            }
        }

        // If no Facebook app found, show share dialog
        if (!facebookFound) {
            shareIntent.setPackage(null);
            try {
                startActivity(Intent.createChooser(shareIntent, "Share via"));
            } catch (Exception e) {
                Toast.makeText(this,
                        "Unable to share. Please install Facebook app.",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    /**
     * Upload message to Cloud
     */
    private void uploadToBlogger() {
        Toast.makeText(this, "Uploading to Cloud...", Toast.LENGTH_SHORT).show();

        // Format content with HTML if there's an image
        String content = message.getContent();
        if (message.getImagePath() != null && !message.getImagePath().isEmpty()) {
            content += "<br><br><i>(This post included an image attachment)</i>";
        }

        BloggerUploader.uploadPost(
                message.getTitle(),
                content,
                new BloggerUploader.UploadCallback() {
                    @Override
                    public void onSuccess(String postUrl) {
                        runOnUiThread(() -> {
                            new AlertDialog.Builder(ViewMessageActivity.this)
                                    .setTitle("Upload Successful!")
                                    .setMessage("Message uploaded to cloud!\n\nURL: " + postUrl)
                                    .setPositiveButton("OK", null)
                                    .show();
                        });
                    }

                    @Override
                    public void onError(String error) {
                        runOnUiThread(() -> {
                            Toast.makeText(ViewMessageActivity.this,
                                    "Upload failed: " + error, Toast.LENGTH_LONG).show();
                        });
                    }
                }
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload message in case it was edited
        Message updatedMessage = databaseHelper.getMessage(message.getId());
        if (updatedMessage != null) {
            message = updatedMessage;
            displayMessage();
        } else {
            // Message was deleted
            finish();
        }
    }
}