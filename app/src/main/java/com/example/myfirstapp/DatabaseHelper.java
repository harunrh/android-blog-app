package com.example.myfirstapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseHelper manages SQLite database operations
 * Handles all CRUD operations for messages
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Info
    private static final String DATABASE_NAME = "BlogApp.db";
    private static final int DATABASE_VERSION = 1;

    // Table Name
    private static final String TABLE_MESSAGES = "messages";

    // Column Names
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_CONTENT = "content";
    private static final String COLUMN_IMAGE_PATH = "image_path";
    private static final String COLUMN_TIMESTAMP = "timestamp";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create messages table
        String CREATE_MESSAGES_TABLE = "CREATE TABLE " + TABLE_MESSAGES + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_TITLE + " TEXT,"
                + COLUMN_CONTENT + " TEXT,"
                + COLUMN_IMAGE_PATH + " TEXT,"
                + COLUMN_TIMESTAMP + " INTEGER"
                + ")";
        db.execSQL(CREATE_MESSAGES_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older table if exists and recreate
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MESSAGES);
        onCreate(db);
    }

    /**
     * Add a new message to database
     */
    public long addMessage(Message message) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, message.getTitle());
        values.put(COLUMN_CONTENT, message.getContent());
        values.put(COLUMN_IMAGE_PATH, message.getImagePath());
        values.put(COLUMN_TIMESTAMP, message.getTimestamp());

        long id = db.insert(TABLE_MESSAGES, null, values);
        db.close();
        return id;
    }

    /**
     * Get a single message by ID
     */
    public Message getMessage(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MESSAGES,
                new String[]{COLUMN_ID, COLUMN_TITLE, COLUMN_CONTENT, COLUMN_IMAGE_PATH, COLUMN_TIMESTAMP},
                COLUMN_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null);

        Message message = null;
        if (cursor != null && cursor.moveToFirst()) {
            message = new Message(
                    cursor.getInt(0),    // id
                    cursor.getString(1), // title
                    cursor.getString(2), // content
                    cursor.getString(3), // imagePath
                    cursor.getLong(4)    // timestamp
            );
            cursor.close();
        }
        db.close();
        return message;
    }

    /**
     * Get all messages from database
     */
    public List<Message> getAllMessages() {
        List<Message> messageList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_MESSAGES + " ORDER BY " + COLUMN_TIMESTAMP + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Message message = new Message(
                        cursor.getInt(0),    // id
                        cursor.getString(1), // title
                        cursor.getString(2), // content
                        cursor.getString(3), // imagePath
                        cursor.getLong(4)    // timestamp
                );
                messageList.add(message);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return messageList;
    }

    /**
     * Update an existing message
     */
    public int updateMessage(Message message) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, message.getTitle());
        values.put(COLUMN_CONTENT, message.getContent());
        values.put(COLUMN_IMAGE_PATH, message.getImagePath());
        values.put(COLUMN_TIMESTAMP, message.getTimestamp());

        int rowsAffected = db.update(TABLE_MESSAGES, values,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(message.getId())});
        db.close();
        return rowsAffected;
    }

    /**
     * Delete a single message
     */
    public void deleteMessage(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_MESSAGES, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
    }

    /**
     * Delete multiple messages
     */
    public void deleteMessages(List<Integer> ids) {
        SQLiteDatabase db = this.getWritableDatabase();
        for (int id : ids) {
            db.delete(TABLE_MESSAGES, COLUMN_ID + " = ?",
                    new String[]{String.valueOf(id)});
        }
        db.close();
    }

    /**
     * Search messages by text (searches in title and content)
     */
    public List<Message> searchMessages(String query) {
        List<Message> messageList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String selectQuery = "SELECT * FROM " + TABLE_MESSAGES +
                " WHERE " + COLUMN_TITLE + " LIKE ? OR " + COLUMN_CONTENT + " LIKE ?" +
                " ORDER BY " + COLUMN_TIMESTAMP + " DESC";

        String searchPattern = "%" + query + "%";
        Cursor cursor = db.rawQuery(selectQuery, new String[]{searchPattern, searchPattern});

        if (cursor.moveToFirst()) {
            do {
                Message message = new Message(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getLong(4)
                );
                messageList.add(message);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return messageList;
    }

    /**
     * Get total message count
     */
    public int getMessageCount() {
        String countQuery = "SELECT * FROM " + TABLE_MESSAGES;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count;
    }
}