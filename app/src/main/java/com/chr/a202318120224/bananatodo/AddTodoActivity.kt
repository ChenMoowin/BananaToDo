package com.chr.a202318120224.bananatodo

import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.chr.a202318120224.bananatodo.databinding.ActivityAddTodoBinding
import com.chr.a202318120224.bananatodo.db.TodoDbHelper
import com.chr.a202318120224.bananatodo.model.TodoItem
import com.chr.a202318120224.bananatodo.utils.AlarmReceiver
import java.text.SimpleDateFormat
import java.util.*

class AddTodoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddTodoBinding
    private lateinit var dbHelper: TodoDbHelper
    private var remindTimestamp: Long = 0 // 存储提醒时间戳

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTodoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = TodoDbHelper(this)

        // 按钮：设置提醒时间
        binding.btnSetTime.setOnClickListener {
            pickDateTime()
        }

        binding.btnSave.setOnClickListener {
            saveTodo()
        }
    }

    private fun pickDateTime() {
        val calendar = Calendar.getInstance()
        // 1. 选日期
        DatePickerDialog(this, { _, year, month, day ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, day)

            // 2. 选时间
            TimePickerDialog(this, { _, hour, minute ->
                calendar.set(Calendar.HOUR_OF_DAY, hour)
                calendar.set(Calendar.MINUTE, minute)
                calendar.set(Calendar.SECOND, 0)

                remindTimestamp = calendar.timeInMillis
                binding.tvTimeResult.text = "提醒时间: ${SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(calendar.time)}"
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()

        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun saveTodo() {
        val content = binding.etContent.text.toString()
        if (content.isBlank()) {
            Toast.makeText(this, "内容不能为空", Toast.LENGTH_SHORT).show()
            return
        }

        val dateString = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val newItem = TodoItem(content = content, date = dateString, remindTime = remindTimestamp)

        dbHelper.insertTodo(newItem)

        // 设置系统闹钟
        if (remindTimestamp > System.currentTimeMillis()) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(this, AlarmReceiver::class.java).apply {
                putExtra("content", content)
            }
            val pendingIntent = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
            // 使用 setExact 保证准时
            try {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, remindTimestamp, pendingIntent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        finish()
    }
}
