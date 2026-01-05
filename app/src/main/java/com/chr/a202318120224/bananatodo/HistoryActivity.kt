package com.chr.a202318120224.bananatodo

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.chr.a202318120224.bananatodo.databinding.ActivityHistoryBinding
import com.chr.a202318120224.bananatodo.db.TodoDbHelper
import com.chr.a202318120224.bananatodo.model.TodoItem // 👈 这里加上了！

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private lateinit var dbHelper: TodoDbHelper
    private lateinit var adapter: TodoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = TodoDbHelper(this)

        setupRecyclerView()

        binding.btnSearch.setOnClickListener {
            val keyword = binding.etSearch.text.toString()
            if (keyword.isNotEmpty()) {
                val searchResults = dbHelper.searchTodos(keyword)
                adapter.updateData(searchResults)
            } else {
                refreshHistoryList()
            }
        }
    }

    private fun setupRecyclerView() {
        binding.rvHistory.layoutManager = LinearLayoutManager(this)

        adapter = TodoAdapter(
            todoList = mutableListOf(),
            onChecked = { item ->
                Toast.makeText(this, "该任务已归档", Toast.LENGTH_SHORT).show()
            },
            onLongClick = { item ->
                showDeleteDialog(item)
            }
        )
        binding.rvHistory.adapter = adapter
        refreshHistoryList()
    }

    private fun refreshHistoryList() {
        // 显示已完成的任务
        val all = dbHelper.getAllTodos(onlyActive = false)
        val history = all.filter { it.isCompleted == 1 }
        adapter.updateData(history)
    }

    private fun showDeleteDialog(item: TodoItem) {
        AlertDialog.Builder(this)
            .setTitle("删除提示")
            .setMessage("确定要彻底删除这条历史记录吗？")
            .setPositiveButton("删除") { _, _ ->
                dbHelper.deleteTodo(item.id)
                refreshHistoryList()
                Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("取消", null)
            .show()
    }
}
