package com.chr.a202318120224.bananatodo.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.chr.a202318120224.bananatodo.model.TodoItem

class TodoDbHelper(context: Context) : SQLiteOpenHelper(context, "BananaTodo.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = "CREATE TABLE todos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "content TEXT," +
                "date TEXT," +
                "is_completed INTEGER," +
                "remind_time INTEGER)"
        db.execSQL(createTable)

        // 插入初始化测试数据 (生活相关)
        insertInitialData(db)
    }

    private fun insertInitialData(db: SQLiteDatabase) {
        // 使用 SQL 插入更直接
        db.execSQL("INSERT INTO todos (content, date, is_completed, remind_time) VALUES ('去水果店买新鲜香蕉', datetime('now', 'localtime'), 0, 0)")
        db.execSQL("INSERT INTO todos (content, date, is_completed, remind_time) VALUES ('复习Android期末考试知识点', datetime('now', '+1 day', 'localtime'), 0, 0)")
        db.execSQL("INSERT INTO todos (content, date, is_completed, remind_time) VALUES ('给陈浩然的校园卡充值', '2023-10-01', 1, 0)") // 历史记录
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS todos")
        onCreate(db)
    }

    // 简单的 CRUD 方法
    fun insertTodo(todo: TodoItem): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("content", todo.content)
            put("date", todo.date)
            put("is_completed", todo.isCompleted)
            put("remind_time", todo.remindTime)
        }
        return db.insert("todos", null, values)
    }

    fun getAllTodos(onlyActive: Boolean = true): MutableList<TodoItem> {
        val list = mutableListOf<TodoItem>()
        val db = this.readableDatabase
        val selection = if (onlyActive) "is_completed = 0" else null
        val cursor = db.query("todos", null, selection, null, null, null, "date ASC")

        if (cursor.moveToFirst()) {
            do {
                val item = TodoItem(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                    content = cursor.getString(cursor.getColumnIndexOrThrow("content")),
                    date = cursor.getString(cursor.getColumnIndexOrThrow("date")),
                    isCompleted = cursor.getInt(cursor.getColumnIndexOrThrow("is_completed")),
                    remindTime = cursor.getLong(cursor.getColumnIndexOrThrow("remind_time"))
                )
                list.add(item)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun searchTodos(keyword: String): MutableList<TodoItem> {
        val list = mutableListOf<TodoItem>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM todos WHERE content LIKE ?", arrayOf("%$keyword%"))
        if (cursor.moveToFirst()) {
            do {
                list.add(TodoItem(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                    content = cursor.getString(cursor.getColumnIndexOrThrow("content")),
                    date = cursor.getString(cursor.getColumnIndexOrThrow("date")),
                    isCompleted = cursor.getInt(cursor.getColumnIndexOrThrow("is_completed")),
                    remindTime = cursor.getLong(cursor.getColumnIndexOrThrow("remind_time"))
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun markAsCompleted(id: Long) {
        val db = this.writableDatabase
        val values = ContentValues().apply { put("is_completed", 1) }
        db.update("todos", values, "id = ?", arrayOf(id.toString()))
    }

    fun deleteTodo(id: Long) {
        val db = this.writableDatabase
        db.delete("todos", "id = ?", arrayOf(id.toString()))
    }
}