package com.sajal_workplace.todo_app

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.sajal_workplace.todo_app.adapter.TodoAdapter
import com.sajal_workplace.todo_app.database.AppDatabase
import com.sajal_workplace.todo_app.model.Todo
import com.sajal_workplace.todo_app.repository.TodoRepository
import com.sajal_workplace.todo_app.viewmodel.TodoViewModel
import com.sajal_workplace.todo_app.viewmodel.TodoViewModelFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: TodoViewModel by viewModels {
        val database = AppDatabase.getDatabase(this)
        val repository = TodoRepository(database.todoDao())
        TodoViewModelFactory(repository)
    }

    private lateinit var adapter: TodoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupRecyclerView()
        setupObservers()
        setupClickListeners()
    }

    private fun setupRecyclerView() {
        adapter = TodoAdapter(
            emptyList(),
            onTodoChecked = { todo, isChecked ->
                lifecycleScope.launch(Dispatchers.IO) {
                    viewModel.updateCompletedStatus(todo.id, isChecked)
                }
            },
            onTodoDelete = { todo ->
                showDeleteConfirmationDialog(todo)
            }
        )

        findViewById<RecyclerView>(R.id.todoRecyclerView).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            viewModel.allTodos.collect { todos ->
                adapter.updateTodos(todos)
            }
        }
    }

    private fun setupClickListeners() {
        findViewById<FloatingActionButton>(R.id.fabAddTodo).setOnClickListener {
            showAddTodoDialog()
        }
    }

    private fun showAddTodoDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_todo, null)
        val etTitle = dialogView.findViewById<TextInputEditText>(R.id.etTitle)
        val etDescription = dialogView.findViewById<TextInputEditText>(R.id.etDescription)

        MaterialAlertDialogBuilder(this)
            .setTitle("Add New Todo")
            .setView(dialogView)
            .setPositiveButton("Add") { dialog, _ ->
                val title = etTitle.text.toString().trim()
                if (title.isNotEmpty()) {
                    val todo = Todo(
                        title = title,
                        description = etDescription.text.toString().trim()
                    )
                    lifecycleScope.launch(Dispatchers.IO) {
                        viewModel.insert(todo)
                    }
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun showDeleteConfirmationDialog(todo: Todo) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Delete Todo")
            .setMessage("Are you sure you want to delete this todo?")
            .setPositiveButton("Delete") { dialog, _ ->
                lifecycleScope.launch(Dispatchers.IO) {
                    viewModel.delete(todo)
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}