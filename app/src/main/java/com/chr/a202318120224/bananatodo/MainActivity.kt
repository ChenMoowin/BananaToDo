package com.chr.a202318120224.bananatodo

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.chr.a202318120224.bananatodo.databinding.ActivityMainBinding // 👈 修正了这里的包名
import com.chr.a202318120224.bananatodo.db.TodoDbHelper // 👈 修正了数据库的包名

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var dbHelper: TodoDbHelper

    // 👇 这两个方法负责显示右上角的菜单
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_history) {
            // 点击放大镜，跳转到历史页面
            startActivity(Intent(this, HistoryActivity::class.java))
            return true
        }
        return super.onOptionsItemSelected(item)
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 初始化 ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 设置 Toolbar
        setSupportActionBar(binding.toolbar)

        dbHelper = TodoDbHelper(this)

        // 点击 + 号跳转到添加页面
        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, AddTodoActivity::class.java))
        }

        setupRecyclerView()
    }

    private fun setupRecyclerView() {
        val list = dbHelper.getAllTodos(onlyActive = true)
        binding.recyclerView.layoutManager = LinearLayoutManager(this)

        // 👇 修正了这里的调用方式
        val adapter = TodoAdapter(
            todoList = list,
            onChecked = { item ->
                // 点击复选框：标记完成并刷新
                dbHelper.markAsCompleted(item.id)
                setupRecyclerView()
            }
            // onLongClick 我们在 Adapter 里给了默认值 {}，所以主页不需要传，也不会报错
        )

        binding.recyclerView.adapter = adapter
    }


    // ⬇️ 这个方法会在你每次回到主页时自动调用
    override fun onResume() {
        super.onResume()
        // 重新从数据库读取数据并刷新列表
        setupRecyclerView()
    }

}
