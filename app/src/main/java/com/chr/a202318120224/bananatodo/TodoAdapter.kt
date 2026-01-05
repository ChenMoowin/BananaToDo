package com.chr.a202318120224.bananatodo

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.chr.a202318120224.bananatodo.databinding.ItemTodoBinding
import com.chr.a202318120224.bananatodo.model.TodoItem

class TodoAdapter(
    private var todoList: MutableList<TodoItem>,
    private val onChecked: (TodoItem) -> Unit,      // 点击复选框
    private val onLongClick: (TodoItem) -> Unit = {} // 长按 (默认空实现，防止主页报错)
) : RecyclerView.Adapter<TodoAdapter.TodoViewHolder>() {

    inner class TodoViewHolder(val binding: ItemTodoBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TodoViewHolder {
        val binding = ItemTodoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TodoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TodoViewHolder, position: Int) {
        val item = todoList[position]

        holder.binding.apply {
            tvContent.text = item.content
            tvDate.text = item.date

            cbComplete.setOnCheckedChangeListener(null)
            cbComplete.isChecked = item.isCompleted == 1

            if (item.isCompleted == 1) {
                tvContent.paintFlags = tvContent.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                tvContent.paintFlags = tvContent.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }

            cbComplete.setOnCheckedChangeListener { _, isChecked ->
                // 在历史页面，取消勾选可能意味着“恢复为未完成”，这里简单处理为点击即回调
                onChecked(item)
            }

            // 🌟 核心：长按删除
            root.setOnLongClickListener {
                onLongClick(item)
                true
            }
        }
    }

    override fun getItemCount() = todoList.size

    fun updateData(newList: List<TodoItem>) {
        todoList.clear()
        todoList.addAll(newList)
        notifyDataSetChanged()
    }
}
