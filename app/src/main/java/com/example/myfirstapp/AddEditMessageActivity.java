package com.example.myfirstapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * AddEditMessageActivity - Create new or edit existing messages
 * Handles text input and image attachment
 */
public class AddEditMessageActivity extends AppCompatActivity {

    private static final int REQUEST_CAMERA = 100;
    private static final int REQUEST_GALLERY = 101;
    private static final int PERMISSION_CAMERA = 200;
    private static final int PERMISSION_STORAGE = 201;

    private TextInputEditText editTitle, editContent;
    private ImageView imagePreview;
    private Button btnCamera, btnGallery, btnRemoveImage, btnSave;
    private DatabaseHelper databaseHelper;

    private String currentImagePath = null;
    private Uri photoUri;
    private Message existingMessage = null; // For editing existing messages

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        // Initialize views
        editTitle = findViewById(R.id.editTitle);
        editContent = findViewById(R.id.editContent);
        imagePreview = findViewById(R.id.imagePreview);
        btnCamera = findViewById(R.id.btnCamera);
        btnGallery = findViewById(R.id.btnGallery);
        btnRemoveImage = findViewById(R.id.btnRemoveImage);
        btnSave = findViewById(R.id.btnSave);

        databaseHelper = new DatabaseHelper(this);

        // Check if editing existing message
        Intent intent = getIntent();
        if (intent.hasExtra("message")) {
            existingMessage = (Message) intent.getSerializableExtra("message");
            loadMessageData();
        }

        // Button click listeners
        btnCamera.setOnClickListener(v -> checkCameraPermission());
        btnGallery.setOnClickListener(v -> checkStoragePermission());
        btnRemoveImage.setOnClickListener(v -> removeImage());
        btnSave.setOnClickListener(v -> saveMessage());
    }

    /**
     * Load existing message data for editing
     */
    private void loadMessageData() {
        if (existingMessage != null) {
            setTitle("Edit Message");
            editTitle.setText(existingMessage.getTitle());
            editContent.setText(existingMessage.getContent());

            if (existingMessage.getImagePath() != null && !existingMessage.getImagePath().isEmpty()) {
                currentImagePath = existingMessage.getImagePath();
                displayImage(currentImagePath);
            }
        }
    }

    /**
     * Check camera permission before opening camera
     */
    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, PERMISSION_CAMERA);
        } else {
            openCamera();
        }
    }

    /**
     * Check storage permission before opening gallery
     */
    private void checkStoragePermission() {
        // For Android 13+ (API 33+), we don't need READ_EXTERNAL_STORAGE for gallery
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            openGallery();
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, PERMISSION_STORAGE);
            } else {
                openGallery();
            }
        }
    }

    /**
     * Open camera to take photo
     */
    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (cameraIntent.resolveActivity(getPackageManager()) != null) {
            // Create file to save image
            File photoFile = createImageFile();
            if (photoFile != null) {
                photoUri = FileProvider.getUriForFile(this,
                        "com.example.myfirstapp.fileprovider", photoFile);
                cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
                startActivityForResult(cameraIntent, REQUEST_CAMERA);
            }
        }
    }

    /**
     * Open gallery to select image
     */
    private void openGallery() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(galleryIntent, REQUEST_GALLERY);
    }

    /**
     * Create a file to store the image
     */
    private File createImageFile() {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = null;
        try {
            image = File.createTempFile(imageFileName, ".jpg", storageDir);
            currentImagePath = image.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return image;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == REQUEST_CAMERA) {
                // Image captured from camera
                displayImage(currentImagePath);
            } else if (requestCode == REQUEST_GALLERY && data != null) {
                // Image selected from gallery
                Uri selectedImageUri = data.getData();
                currentImagePath = saveImageFromUri(selectedImageUri);
                displayImage(currentImagePath);
            }
        }
    }

    /**
     * Save image from URI to app storage
     */
    private String saveImageFromUri(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

            File photoFile = createImageFile();
            if (photoFile != null) {
                FileOutputStream outputStream = new FileOutputStream(photoFile);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream);
                outputStream.close();
                return photoFile.getAbsolutePath();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Display image in preview
     */
    private void displayImage(String imagePath) {
        if (imagePath != null && !imagePath.isEmpty()) {
            Bitmap bitmap = BitmapFactory.decodeFile(imagePath);
            imagePreview.setImageBitmap(bitmap);
            imagePreview.setVisibility(View.VISIBLE);
            btnRemoveImage.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Remove attached image
     */
    private void removeImage() {
        currentImagePath = null;
        imagePreview.setImageBitmap(null);
        imagePreview.setVisibility(View.GONE);
        btnRemoveImage.setVisibility(View.GONE);
    }

    /**
     * Save message to database
     */
    private void saveMessage() {
        String title = editTitle.getText().toString().trim();
        String content = editContent.getText().toString().trim();

        // Validation
        if (title.isEmpty()) {
            editTitle.setError("Title is required");
            editTitle.requestFocus();
            return;
        }

        if (content.isEmpty()) {
            editContent.setError("Content is required");
            editContent.requestFocus();
            return;
        }

        // Create or update message
        if (existingMessage == null) {
            // Create new message
            Message message = new Message(title, content, currentImagePath, System.currentTimeMillis());
            long id = databaseHelper.addMessage(message);

            if (id > 0) {
                Toast.makeText(this, "Message saved!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error saving message", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Update existing message
            existingMessage.setTitle(title);
            existingMessage.setContent(content);
            existingMessage.setImagePath(currentImagePath);
            existingMessage.setTimestamp(System.currentTimeMillis());

            int rowsAffected = databaseHelper.updateMessage(existingMessage);

            if (rowsAffected > 0) {
                Toast.makeText(this, "Message updated!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error updating message", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_CAMERA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == PERMISSION_STORAGE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                Toast.makeText(this, "Storage permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}