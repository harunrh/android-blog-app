package com.example.myfirstapp;

import android.os.AsyncTask;
import android.util.Log;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class BloggerUploader {

    //My webhook.site URL
    private static final String UPLOAD_URL = "https://webhook.site/64c38263-1abc-4de4-8f4a-c32577e3f00a;

    public interface UploadCallback {
        void onSuccess(String postUrl);
        void onError(String error);
    }

    public static void uploadPost(String title, String content, UploadCallback callback) {
        new UploadTask(title, content, callback).execute();
    }

    private static class UploadTask extends AsyncTask<Void, Void, String> {
        private String title;
        private String content;
        private UploadCallback callback;
        private String error;

        public UploadTask(String title, String content, UploadCallback callback) {
            this.title = title;
            this.content = content;
            this.callback = callback;
        }

        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL(UPLOAD_URL);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setDoOutput(true);
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");

                // Create JSON post data
                JSONObject postData = new JSONObject();
                postData.put("title", title);
                postData.put("content", content);
                postData.put("timestamp", System.currentTimeMillis());
                postData.put("app", "MyBlogApp");

                // Send request
                OutputStream os = connection.getOutputStream();
                os.write(postData.toString().getBytes("UTF-8"));
                os.flush();
                os.close();

                // Read response
                int responseCode = connection.getResponseCode();
                Log.d("BloggerUploader", "Response Code: " + responseCode);

                if (responseCode == 200) {
                    return UPLOAD_URL; // Return the webhook URL as confirmation
                } else {
                    error = "Upload failed with code: " + responseCode;
                    return null;
                }

            } catch (Exception e) {
                error = "Upload error: " + e.getMessage();
                Log.e("BloggerUploader", "Error uploading post", e);
                return null;
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result != null && callback != null) {
                callback.onSuccess(result);
            } else if (callback != null) {
                callback.onError(error != null ? error : "Unknown error");
            }
        }
    }
}