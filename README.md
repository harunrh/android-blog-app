# 📝 Android Blog App

An offline-first Android blogging application built with Java as part of the **Secure Mobile Application Development** University module. The app allows users to create, manage, and share blog posts — with or without an internet connection.

---

## 📱 Features

- **Offline-First** — All posts are stored locally using SQLite, fully functional in Airplane Mode
- **Full CRUD** — Create, read, update, and delete blog posts
- **Search** — Search through post titles and content using SQL keyword queries
- **Multi-Select Delete** — Select and delete multiple posts simultaneously
- **Media Attachment** — Attach images by capturing with the camera or selecting from the gallery
- **Share via Intents** — Share posts (text + image) through Gmail or other installed apps
- **Cloud Upload** — Simulated cloud sync by posting message data as JSON via HTTP POST using `AsyncTask`

---

## 🏗️ Architecture

The project follows the **MVC (Model-View-Controller)** design pattern:

| Layer | Component | Responsibility |
|-------|-----------|----------------|
| Model | `Message.java` | Represents a blog post (id, title, content, image path, timestamp) |
| View | XML Layouts | RecyclerView list, Toolbar, FloatingActionButton |
| Controller | `MainActivity`, `AddEditMessageActivity`, `ViewMessageActivity` | Handles user interactions and data flow |

---

## 🔐 Security Highlights

- **Runtime Permissions** — Camera and storage permissions requested only when needed
- **SQL Parameterization** — Uses `ContentValues` to prevent SQL injection
- **FileProvider** — Generates secure `content://` URIs for image sharing, avoiding `FileUriExposedException`
- **Private Storage** — Images stored in the app's private directory; only file paths saved in the database (no BLOBs)
- **Encapsulation** — All database logic isolated in the `DatabaseHelper` class

---

## 🛠️ Tech Stack

| Technology | Usage |
|------------|-------|
| Java | Primary programming language |
| Android SDK | Mobile framework |
| SQLite + SQLiteOpenHelper | Local offline data persistence |
| FileProvider | Secure media URI handling |
| AsyncTask | Background cloud upload |
| RecyclerView | Efficient list rendering |
| Android Intents | Sharing and camera integration |

---

## 🗃️ Database Schema

**Table: `messages`**

| Column | Type | Description |
|--------|------|-------------|
| `id` | INTEGER PRIMARY KEY AUTOINCREMENT | Unique post ID |
| `title` | TEXT | Post title |
| `content` | TEXT | Post body |
| `image_path` | TEXT | Path to attached image |
| `timestamp` | INTEGER | Creation time (Unix timestamp) |

---

## ✅ Testing

All features were manually tested on a **Pixel 5 emulator**:

| Feature | Test | Result |
|---------|------|--------|
| Offline CRUD | Created, viewed, and edited posts in Airplane Mode | ✅ Pass |
| Search | Searched keywords in titles and content | ✅ Pass |
| Multi Delete | Selected and deleted multiple posts | ✅ Pass |
| Media | Captured via camera and selected from gallery | ✅ Pass |
| Share Intent | Shared a post with image via Gmail | ✅ Pass |
| Cloud Upload | Posted message JSON to a webhook endpoint | ✅ Pass |

---

## 🚀 Getting Started

### Prerequisites
- Android Studio (Hedgehog or later recommended)
- Android SDK 21+
- Java 8+

### Run Locally

1. Clone the repository:
   ```bash
   git clone https://github.com/YOUR-USERNAME/android-blog-app.git
   ```
2. Open the project in **Android Studio**
3. Let Gradle sync and resolve dependencies
4. Run on an emulator or physical device (API 21+)

---

## 📂 Project Structure

```
app/
├── java/
│   └── com.example.blogapp/
│       ├── MainActivity.java
│       ├── AddEditMessageActivity.java
│       ├── ViewMessageActivity.java
│       ├── Message.java
│       ├── DatabaseHelper.java
│       └── MessageAdapter.java
└── res/
    ├── layout/
    │   ├── activity_main.xml
    │   ├── activity_add_edit.xml
    │   └── item_message.xml
    └── xml/
        └── file_paths.xml
```

---

## 📚 Module Context

This project was developed for a final year university module **Secure Mobile Application Development** and covers:
- Offline data persistence
- Media integration
- Android Intent system
- Basic cloud integration
- Security best practices in mobile development

---

## 👤 Author

**Harun Rahahla**  
📧 [ximharun@gmail.com] | 🔗 [linkedin.com/in/harun-rahahla-575b212b3] | 💻 [github.com/harunrh]
