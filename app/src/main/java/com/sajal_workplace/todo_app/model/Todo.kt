package com.sajal_workplace.todo_app.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "todos")
data class Todo(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String? = null,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val dueDate: Long? = null
) {
    fun getFormattedDate(): String {
        return if (dueDate != null) {
            android.text.format.DateFormat.format("dd/MM/yyyy", Date(dueDate)).toString()
        } else {
            "No due date"
        }
    }
}