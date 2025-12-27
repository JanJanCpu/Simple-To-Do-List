//Created by Jan Aldridge S. Pesa

import javafx.application.Application
import javafx.collections.FXCollections
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Scene
import javafx.scene.control.*
import javafx.scene.input.TransferMode
import javafx.scene.layout.HBox
import javafx.scene.layout.VBox
import javafx.stage.Stage
import java.io.File
import java.time.LocalDate



enum class Priority { HIGH, MEDIUM, LOW }

data class Task(
    var title: String,
    var done: Boolean = false,
    var priority: Priority = Priority.MEDIUM,
    var deadline: LocalDate? = null,
    var category: String = "General",
    val createdAt: Long = System.currentTimeMillis()
)

class ToDoApp : Application() {

    private val file = File("tasks.txt")
    private val todoList: MutableList<Task> = if (file.exists()) {
        file.readLines().map {
            val parts = it.split("|", limit = 6)
            val done = parts[0].toBoolean()
            val title = parts[1]
            val priority = Priority.valueOf(parts[2])
            val deadline = parts[3].takeIf { it.isNotEmpty() }?.let { LocalDate.parse(it) }
            val category = parts[4]
            val createdAt = parts.getOrNull(5)?.toLongOrNull() ?: System.currentTimeMillis()
            Task(title, done, priority, deadline, category, createdAt)
        }.toMutableList()
    } else mutableListOf()

    private val ongoingListView = ListView<Task>()
    private val completedListView = ListView<Task>()

    private var dateAscending = true
    private var alphaAscending = true
    private var priorityAscending = true

    override fun start(stage: Stage) {
        // Labels and inputs
        val taskLabel = Label("Task:")
        val taskField = TextField().apply { promptText = "Enter task"; prefWidth = 150.0 }

        val categoryLabel = Label("Category:")
        val categoryField = TextField().apply { promptText = "Optional"; text = "General"; prefWidth = 100.0 }

        val priorityLabel = Label("Priority:")
        val priorityComboBox = ComboBox<Priority>().apply {
            items = FXCollections.observableArrayList(Priority.entries)
            value = Priority.MEDIUM
            prefWidth = 100.0
        }

        val deadlineLabel = Label("Deadline:")
        val deadlinePicker = DatePicker().apply { promptText = "Optional"; prefWidth = 120.0 }

        val inputRow = HBox(10.0, taskLabel, taskField, categoryLabel, categoryField, priorityLabel, priorityComboBox, deadlineLabel, deadlinePicker)
        inputRow.alignment = Pos.CENTER_LEFT

        // Buttons
        val addButton = Button("➕ Add").apply { prefWidth = 90.0 }
        val removeButton = Button("❌ Remove").apply { prefWidth = 90.0 }
        val toggleDoneButton = Button("✅ Done").apply { prefWidth = 90.0 }
        val editButton = Button("✏️ Edit").apply { prefWidth = 90.0 }

        val actionButtons = HBox(10.0, addButton, removeButton, toggleDoneButton, editButton)
        actionButtons.alignment = Pos.CENTER_LEFT

        // Sorting drawer
        val sortCategoryButton = Button("Sort by Category")
        val sortDateButton = Button("Sort by Date")
        val sortNameButton = Button("Sort Alphabetically")
        val sortPriorityButton = Button("Sort by Priority")
        val sortingBox = VBox(10.0, sortCategoryButton, sortDateButton, sortNameButton, sortPriorityButton)
        val sortingDrawer = TitledPane("Sorting Options", sortingBox).apply { isExpanded = false }

        // Layout
        val layout = VBox(15.0, inputRow, actionButtons, sortingDrawer,
            Label("Ongoing Tasks:"), ongoingListView,
            Label("Completed Tasks:"), completedListView)
        layout.padding = Insets(15.0)

        val scene = Scene(layout, 800.0, 600.0)
        stage.scene = scene
        stage.title = "Enhanced To-Do List with Drag & Drop"
        stage.show()

        // Add Task
        addButton.setOnAction {
            val text = taskField.text
            if (!text.isNullOrBlank()) {
                val task = Task(
                    title = text,
                    priority = priorityComboBox.value,
                    deadline = deadlinePicker.value,
                    category = categoryField.text.ifBlank { "General" }
                )
                todoList.add(task)
                updateListViews()
                saveTasks()
                taskField.clear()
                categoryField.text = "General"
                priorityComboBox.value = Priority.MEDIUM
                deadlinePicker.value = null
            }
        }

        // Remove Task
        removeButton.setOnAction {
            val selected = ongoingListView.selectionModel.selectedItem
                ?: completedListView.selectionModel.selectedItem
            selected?.let {
                todoList.remove(it)
                updateListViews()
                saveTasks()
            }
        }

        // Toggle Done
        toggleDoneButton.setOnAction {
            val selected = ongoingListView.selectionModel.selectedItem
                ?: completedListView.selectionModel.selectedItem
            selected?.let {
                it.done = !it.done
                updateListViews()
                saveTasks()
            }
        }

        // Edit Task
        editButton.setOnAction {
            val selected = ongoingListView.selectionModel.selectedItem
                ?: completedListView.selectionModel.selectedItem
            selected?.let {
                TextInputDialog(it.title).apply {
                    title = "Edit Task"
                    headerText = "Update task title"
                    showAndWait().ifPresent { newTitle -> it.title = newTitle }
                }

                TextInputDialog(it.category).apply {
                    title = "Edit Category"
                    headerText = "Update task category"
                    showAndWait().ifPresent { newCat -> it.category = newCat.ifBlank { "General" } }
                }

                if (it.deadline != null) {
                    val datePicker = DatePicker(it.deadline)
                    val dialog = Dialog<LocalDate>()
                    dialog.title = "Edit Deadline"
                    dialog.dialogPane.content = datePicker
                    dialog.dialogPane.buttonTypes.addAll(ButtonType.OK, ButtonType.CANCEL)
                    dialog.showAndWait().ifPresent { newDate -> it.deadline = newDate }
                }

                updateListViews()
                saveTasks()
            }
        }

        // Sorting buttons
        sortCategoryButton.setOnAction { todoList.sortWith(compareBy<Task> { it.category.lowercase() }.thenBy { it.done }); updateListViews() }
        sortDateButton.setOnAction { if (dateAscending) todoList.sortBy { it.createdAt } else todoList.sortByDescending { it.createdAt }; dateAscending = !dateAscending; updateListViews() }
        sortNameButton.setOnAction { if (alphaAscending) todoList.sortBy { it.title.lowercase() } else todoList.sortByDescending { it.title.lowercase() }; alphaAscending = !alphaAscending; updateListViews() }
        sortPriorityButton.setOnAction { if (priorityAscending) todoList.sortBy { it.priority } else todoList.sortByDescending { it.priority }; priorityAscending = !priorityAscending; updateListViews() }

        // Double-click toggles done
        ongoingListView.setOnMouseClicked { e -> if (e.clickCount == 2) { ongoingListView.selectionModel.selectedItem?.let { it.done = true; updateListViews(); saveTasks() } } }
        completedListView.setOnMouseClicked { e -> if (e.clickCount == 2) { completedListView.selectionModel.selectedItem?.let { it.done = false; updateListViews(); saveTasks() } } }

        // Drag-and-drop setup
        setupDragAndDrop(ongoingListView, completedListView)
        setupDragAndDrop(completedListView, ongoingListView)

        updateListViews()
    }

    private fun setupDragAndDrop(source: ListView<Task>, target: ListView<Task>) {
        source.setOnDragDetected { event ->
            source.selectionModel.selectedItem?.let { task ->
                val db = source.startDragAndDrop(TransferMode.MOVE)
                val content = javafx.scene.input.ClipboardContent()
                content.putString(task.title)
                db.setContent(content)
            }
            event.consume()
        }

        target.setOnDragOver { event ->
            if (event.gestureSource != target && event.dragboard.hasString()) {
                event.acceptTransferModes(TransferMode.MOVE)
            }
            event.consume()
        }

        target.setOnDragDropped { event ->
            val selectedTask = source.selectionModel.selectedItem
            if (selectedTask != null) {
                selectedTask.done = target == completedListView
                updateListViews()
                saveTasks()
                event.isDropCompleted = true
            }
            event.consume()
        }

        target.setOnDragEntered { event ->
            if (event.gestureSource != target) target.style = "-fx-border-color: blue;"
        }

        target.setOnDragExited { event ->
            target.style = ""
        }

    }

    private fun updateListViews() {
        val ongoing = todoList.filter { !it.done }
        val completed = todoList.filter { it.done }

        ongoingListView.items = FXCollections.observableArrayList(ongoing)
        completedListView.items = FXCollections.observableArrayList(completed)

        val cellFactory: (ListView<Task>) -> Unit = { lv ->
            lv.setCellFactory {
                object : ListCell<Task>() {
                    override fun updateItem(task: Task?, empty: Boolean) {
                        super.updateItem(task, empty)
                        if (empty || task == null) {
                            text = null
                            graphic = null
                        } else {
                            text = buildString {
                                append(task.title)
                                append(" [${task.category}]")
                                task.deadline?.let { append(" (Due: $it)") }
                                append(" - Added: ${java.time.Instant.ofEpochMilli(task.createdAt).toString().substring(0,10)}")
                            }
                            style = when {
                                task.done -> "-fx-text-fill: gray; -fx-strikethrough: true;"
                                task.priority == Priority.HIGH -> "-fx-text-fill: red;"
                                task.priority == Priority.MEDIUM -> "-fx-text-fill: orange;"
                                task.priority == Priority.LOW -> "-fx-text-fill: green;"
                                else -> "-fx-text-fill: black;"
                            }
                        }
                    }
                }
            }
        }

        cellFactory(ongoingListView)
        cellFactory(completedListView)
    }

    private fun saveTasks() {
        try {
            file.writeText(todoList.joinToString("\n") {
                "${it.done}|${it.title}|${it.priority}|${it.deadline ?: ""}|${it.category}|${it.createdAt}"
            })
        } catch (e: Exception) {
            println("Failed to save tasks: ${e.message}")
        }
    }
}

fun main() {
    Application.launch(ToDoApp::class.java)
}
