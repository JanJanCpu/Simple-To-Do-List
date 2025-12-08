# 📝 Enhanced To-Do List App

A **desktop To-Do List application** built with Kotlin & JavaFX. Manage tasks efficiently with drag-and-drop, sorting, and persistent storage.  

---

## Features

- ✅ Add, Edit, Remove tasks
- 🗂 Organize tasks by **Category**, **Priority**, **Deadline**
- 🔁 Toggle tasks **Done/Undone**
- 🎨 Color-coded priority levels
- 📅 Sort tasks by date, name, priority, or category
- 🖱 Drag & drop between **Ongoing** and **Completed** lists
- 💾 Persistent storage in `tasks.txt`

---

## Demo

![Recording 2025-12-07 002705](https://github.com/user-attachments/assets/37c214cc-9398-4ef5-abb3-fb68152c2015)

---

## Requirements

- Java JDK 23+
- Kotlin 2.2.10
- JavaFX 25
- Gradle 8+
- IntelliJ IDEA (Community or Ultimate)

---
### Run the EXE file with Java version 23 installed. Since this is a student-developed application, the executable is not digitally signed. Windows may display a SmartScreen warning for unknown apps. This is expected behavior for unsigned educational software. A windows defender may appear but click on more info and run anyway. The app then should open.

## Setup & Run

### 1. Download & Set Up JavaFX 25

1. Download **JavaFX SDK 25** from [OpenJFX](https://openjfx.io/) and extract it (e.g., `C:\openjfx-25.0.1`).
2. Open your project in **IntelliJ**.
3. Go to **File → Project Structure → Libraries → + → Java**.
4. Select the `lib` folder inside your JavaFX SDK folder (e.g., `C:\openjfx-25.0.1\lib`) and click **Apply**.

### 2. Configure Run/Debug in IntelliJ

1. Go to **Run → Edit Configurations → + → Application**.
2. Set **Main class** to `MainKt` (or your main class).
3. In **VM options**, add: --module-path "C:\path\to\javafx-sdk-25.0.1\lib" --add-modules javafx.controls,javafx.fxml
> Replace the path with where you extracted the JavaFX SDK. This ensures the JavaFX imports work when running the app.

### 3. Run the Application

- Click **Run** in IntelliJ. The app should launch with all JavaFX functionality.

---

### Optional: Quick Start Using Gradle

If you prefer Gradle to manage dependencies:

```bash
./gradlew run

./gradlew clean jar
java -jar build/libs/<project-name>-1.0-SNAPSHOT.jar



