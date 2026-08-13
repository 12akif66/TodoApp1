package com.example.todoapp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.TodoDatabase
import com.example.todoapp.data.TodoItem
import com.example.todoapp.data.TodoRepository
import com.example.todoapp.notifications.AlarmScheduler // Eklendi
import com.example.todoapp.utils.DateUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TodoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TodoRepository
    val todoList: StateFlow<List<TodoItem>>

    // Alarm sistemimizi başlattık
    private val alarmScheduler = AlarmScheduler(application)

    init {
        val dao = TodoDatabase.getDatabase(application).todoDao()
        repository = TodoRepository(dao)

        todoList = repository.allTodos.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    val todayTotalTasks = todoList.map { list ->
        list.filter { DateUtils.isToday(it.dueDateMillis) }.size
    }

    val todayCompletedTasks = todoList.map { list ->
        list.count { DateUtils.isToday(it.dueDateMillis) && it.isCompleted }
    }

    fun addTask(item: TodoItem) {
        viewModelScope.launch {
            repository.insert(item)

            // Eğer görev tamamlanmamışsa alarm kur, tamamlanmışsa alarmı iptal et
            if (!item.isCompleted && item.dueDateMillis != null) {
                alarmScheduler.scheduleTaskAlarm(item)
            } else {
                alarmScheduler.cancelTaskAlarm(item)
            }
        }
    }

    fun deleteTask(item: TodoItem) {
        viewModelScope.launch {
            repository.delete(item)

            // Görev silindiğinde alarmı da sistemden temizle
            alarmScheduler.cancelTaskAlarm(item)
        }
    }
}