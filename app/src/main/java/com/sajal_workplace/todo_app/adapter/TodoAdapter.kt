package com.sajal_workplace.todo_app.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.sajal_workplace.todo_app.R
import com.sajal_workplace.todo_app.model.Todo

class TodoAdapter(
    private var todos: List<Todo>,
    private val onTodoChecked: (Todo, Boolean) -> Unit,
    private val onTodoDelete: (Todo) -> Unit
) : RecyclerView.Adapter<TodoAdapter.TodoViewHolder>() {

    inner class TodoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        private val tvDueDate: TextView = itemView.findViewById(R.id.tvDueDate)
        private val cbCompleted: CheckBox = itemView.findViewById(R.id.cbCompleted)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)

        fun bind(todo: Todo) {
            tvTitle.text = todo.title
            tvDescription.text = todo.description ?: ""
            tvDueDate.text = todo.getFormattedDate()
            cbCompleted.isChecked = todo.isCompleted

            cbCompleted.setOnCheckedChangeListener { _, isChecked ->
                onTodoChecked(todo, isChecked)
            }

            btnDelete.setOnClickListener {
                onTodoDelete(todo)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TodoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_todo, parent, false)
        return TodoViewHolder(view)
    }

    override fun onBindViewHolder(holder: TodoViewHolder, position: Int) {
        holder.bind(todos[position])
    }

    override fun getItemCount(): Int = todos.size

    fun updateTodos(newTodos: List<Todo>) {
        todos = newTodos
        notifyDataSetChanged()
    }
}