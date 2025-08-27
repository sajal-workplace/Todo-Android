package com.sajal_workplace.todo_app.repository

import com.sajal_workplace.todo_app.dao.TodoDao
import com.sajal_workplace.todo_app.model.Todo
import kotlinx.coroutines.flow.Flow

class TodoRepository(private val todoDao: TodoDao) {
    val allTodos: Flow<List<Todo>> = todoDao.getAllTodos()

    suspend fun insert(todo: Todo) {
        todoDao.insert(todo)
    }

    suspend fun update(todo: Todo) {
        todoDao.update(todo)
    }

    suspend fun delete(todo: Todo) {
        todoDao.delete(todo)
    }

    suspend fun getTodoById(id: Int): Todo? {
        return todoDao.getTodoById(id)
    }

    suspend fun updateCompletedStatus(id: Int, isCompleted: Boolean) {
        todoDao.updateCompletedStatus(id, isCompleted)
    }
}