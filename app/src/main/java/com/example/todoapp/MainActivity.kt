package com.example.todoapp

import android.app.TimePickerDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todoapp.data.TodoItem
import com.example.todoapp.utils.DateUtils.isOverdue
import com.example.todoapp.utils.DateUtils.isSameDay
import com.example.todoapp.utils.DateUtils.isToday
import com.example.todoapp.utils.DateUtils.isUpcoming
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect

class MainActivity : ComponentActivity() {
    private val viewModel by this.viewModels<TodoViewModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var isDarkMode by remember { mutableStateOf(false) }

            MaterialTheme {
                TodoAnaEkrani(viewModel = viewModel, isDarkMode = isDarkMode, onThemeToggle = { isDarkMode = it })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoAnaEkrani(viewModel: TodoViewModel, isDarkMode: Boolean, onThemeToggle: (Boolean) -> Unit) {

    // --- YENİ EKLENEN İZİN İSTEME KODU (Android 13 ve üzeri için) ---
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val permissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            // Kullanıcı izin verdi veya reddetti. (Buraya log atılabilir)
        }

        LaunchedEffect(Unit) {
            // Uygulama açılır açılmaz izni sor
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    // ----------------------------------------------------------------

    val todoList by viewModel.todoList.collectAsState()

    val bgColor = if (isDarkMode) Color(0xFF0F111A) else Color(0xFFFCF8FB)
    val cardBgColor = if (isDarkMode) Color(0xFF1A1C29) else Color.White
    val textColor = if (isDarkMode) Color.White else Color(0xFF1B1B1D)
    val subTextColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF717786)
    val borderColor = if (isDarkMode) Color(0xFF242936) else Color(0xFFE4E2E4)
    val navBarColor = if (isDarkMode) Color(0xFF111420) else Color.White

    TodoAnaEkraniContent(
        todoList = todoList,
        viewModel = viewModel,
        isDarkMode = isDarkMode,
        bgColor = bgColor,
        cardBgColor = cardBgColor,
        textColor = textColor,
        subTextColor = subTextColor,
        borderColor = borderColor,
        navBarColor = navBarColor,
        onThemeToggle = onThemeToggle,
        onAddTask = { newTask -> viewModel.addTask(newTask) },
        onToggleTask = { taskToUpdate -> viewModel.addTask(taskToUpdate.copy(isCompleted = !taskToUpdate.isCompleted)) },
        onDeleteTask = { taskToDelete -> viewModel.deleteTask(taskToDelete) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoAnaEkraniContent(
    todoList: List<TodoItem>,
    viewModel: TodoViewModel,
    isDarkMode: Boolean,
    bgColor: Color,
    cardBgColor: Color,
    textColor: Color,
    subTextColor: Color,
    borderColor: Color,
    navBarColor: Color,
    onThemeToggle: (Boolean) -> Unit,
    onAddTask: (TodoItem) -> Unit,
    onToggleTask: (TodoItem) -> Unit,
    onDeleteTask: (TodoItem) -> Unit
) {
    var showAddBottomSheet by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TodoItem?>(null) }
    var showAnalyticsBottomSheet by remember { mutableStateOf(false) }

    val addSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val editSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val analyticsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedFilter by remember { mutableStateOf("Today") }
    var currentTab by remember { mutableStateOf("Tasks") }
    var calendarViewMode by remember { mutableStateOf("Month") }

    var monthOffset by remember { mutableIntStateOf(0) }
    var selectedDateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val filteredList = todoList.filter { todo ->
        when (selectedFilter) {
            "Completed" -> todo.isCompleted
            "Upcoming" -> !todo.isCompleted && isUpcoming(todo.dueDateMillis)
            "Overdue" -> !todo.isCompleted && isOverdue(todo.dueDateMillis)
            "Today" -> !todo.isCompleted && isToday(todo.dueDateMillis)
            else -> true
        }
    }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AccountCircle, contentDescription = "Profil", modifier = Modifier.size(40.dp), tint = subTextColor)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("SecondBrain", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textColor)
                }
                if (currentTab == "Calendar") {
                    TextButton(onClick = { calendarViewMode = if (calendarViewMode == "Month") "Timeline" else "Month" }) {
                        Text(if (calendarViewMode == "Month") "Timeline" else "Month", color = Color(0xFF0058BC), fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = navBarColor, tonalElevation = 8.dp) {
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.CheckCircle, contentDescription = "Tasks") },
                    label = { Text("Tasks") },
                    selected = currentTab == "Tasks",
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFF0058BC), selectedTextColor = Color(0xFF0058BC), indicatorColor = Color.Transparent, unselectedIconColor = subTextColor, unselectedTextColor = subTextColor),
                    onClick = { currentTab = "Tasks" }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.DateRange, contentDescription = "Calendar") },
                    label = { Text("Calendar") },
                    selected = currentTab == "Calendar",
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFF0058BC), selectedTextColor = Color(0xFF0058BC), indicatorColor = Color.Transparent, unselectedIconColor = subTextColor, unselectedTextColor = subTextColor),
                    onClick = { currentTab = "Calendar" }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    selected = currentTab == "Settings",
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFF0058BC), selectedTextColor = Color(0xFF0058BC), indicatorColor = Color.Transparent, unselectedIconColor = subTextColor, unselectedTextColor = subTextColor),
                    onClick = { currentTab = "Settings" }
                )
            }
        },
        floatingActionButton = {
            if (currentTab != "Settings") {
                FloatingActionButton(
                    onClick = { showAddBottomSheet = true },
                    containerColor = Color(0xFF0058BC), contentColor = Color.White, shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Ekle")
                }
            }
        }
    ) { paddingValues ->
        when (currentTab) {
            "Tasks" -> {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        Text("My Tasks", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = textColor)
                        Text("Stay focused, stay productive.", color = subTextColor)
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ChipItem("Today", selectedFilter == "Today", isDarkMode) { selectedFilter = "Today" }
                            ChipItem("Upcoming", selectedFilter == "Upcoming", isDarkMode) { selectedFilter = "Upcoming" }
                            ChipItem("Overdue", selectedFilter == "Overdue", isDarkMode) { selectedFilter = "Overdue" }
                            ChipItem("Completed", selectedFilter == "Completed", isDarkMode) { selectedFilter = "Completed" }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    items(filteredList) { gorev ->
                        TaskCard(gorev, cardBgColor, textColor, subTextColor, borderColor, { onToggleTask(gorev) }, { editingTask = gorev })
                    }
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        TodaysFocusCard(cardBgColor, textColor, borderColor, viewModel)
                        Spacer(modifier = Modifier.height(12.dp))
                        StaySharpCard(cardBgColor, textColor, borderColor, subTextColor) {
                            showAnalyticsBottomSheet = true
                        }
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
            "Calendar" -> {
                val cal = Calendar.getInstance()
                cal.add(Calendar.MONTH, monthOffset)
                val currentMonthName = SimpleDateFormat("MMMM", Locale.getDefault()).format(cal.time)
                val currentYearName = SimpleDateFormat("yyyy", Locale.getDefault()).format(cal.time)

                val selectedDayTasks = todoList.filter { it.dueDateMillis != null && isSameDay(it.dueDateMillis, selectedDateMillis) }

                if (calendarViewMode == "Month") {
                    LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text(currentMonthName, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = textColor)
                                    Text(currentYearName, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = subTextColor)
                                }
                                Row {
                                    IconButton(onClick = { monthOffset -= 1 }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = textColor) }
                                    IconButton(onClick = { monthOffset += 1 }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = textColor) }
                                }
                            }
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = cardBgColor), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, borderColor)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT").forEach {
                                            Text(it, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = subTextColor, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))

                                    val daysGrid = generateCalendarGrid(monthOffset)
                                    daysGrid.chunked(7).forEach { week ->
                                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                            week.forEach { dayMillis ->
                                                if (dayMillis == 0L) {
                                                    Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                                } else {
                                                    val isSelectedDay = isSameDay(dayMillis, selectedDateMillis)
                                                    val hasTask = todoList.any { it.dueDateMillis != null && !it.isCompleted && isSameDay(it.dueDateMillis, dayMillis) }
                                                    val dayNum = Calendar.getInstance().apply { timeInMillis = dayMillis }.get(Calendar.DAY_OF_MONTH).toString()

                                                    Box(
                                                        modifier = Modifier.weight(1f).aspectRatio(1f)
                                                            .background(if (isSelectedDay) Color(0xFF0058BC) else Color.Transparent, CircleShape)
                                                            .pointerInput(dayMillis) {
                                                                detectTapGestures(
                                                                    onTap = { selectedDateMillis = dayMillis },
                                                                    onDoubleTap = {
                                                                        selectedDateMillis = dayMillis
                                                                        calendarViewMode = "Timeline"
                                                                    }
                                                                )
                                                            },
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                            Text(dayNum, fontSize = 14.sp, fontWeight = if (isSelectedDay) FontWeight.Bold else FontWeight.Normal, color = if (isSelectedDay) Color.White else textColor)
                                                            if (hasTask && !isSelectedDay) {
                                                                Box(modifier = Modifier.size(4.dp).background(Color(0xFF0058BC), CircleShape))
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item { Text("Schedule for Selected Day", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textColor) }

                        if (selectedDayTasks.isEmpty()) {
                            item { Text("No tasks scheduled.", color = subTextColor, modifier = Modifier.padding(top = 16.dp)) }
                        } else {
                            items(selectedDayTasks) { gorev ->
                                TaskCard(gorev, cardBgColor, textColor, subTextColor, borderColor, { onToggleTask(gorev) }, { editingTask = gorev })
                            }
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 20.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            val daysStrip = generateFiveDayStrip(selectedDateMillis)
                            daysStrip.forEach { dayMillis ->
                                val c = Calendar.getInstance().apply { timeInMillis = dayMillis }
                                val dayOfWeek = SimpleDateFormat("EEE", Locale.getDefault()).format(c.time).uppercase()
                                val dayOfMonth = c.get(Calendar.DAY_OF_MONTH).toString()
                                val selected = isSameDay(dayMillis, selectedDateMillis)

                                Column(
                                    modifier = Modifier
                                        .background(if (selected) Color(0xFF0058BC) else Color.Transparent, RoundedCornerShape(12.dp))
                                        .border(1.dp, if (selected) Color.Transparent else borderColor, RoundedCornerShape(12.dp))
                                        .clickable { selectedDateMillis = dayMillis }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(dayOfWeek, fontSize = 10.sp, color = if (selected) Color.White else subTextColor, fontWeight = FontWeight.Bold)
                                    Text(dayOfMonth, fontSize = 18.sp, color = if (selected) Color.White else textColor, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))

                        LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            val hours = (8..20).toList()
                            items(hours) { hour24 ->
                                val amPm = if (hour24 < 12) "AM" else "PM"
                                val displayHour = if (hour24 % 12 == 0) 12 else hour24 % 12
                                val hourText = "$displayHour $amPm"

                                val tasksForThisHour = selectedDayTasks.filter { task ->
                                    val taskHour = Calendar.getInstance().apply { timeInMillis = task.dueDateMillis!! }.get(Calendar.HOUR_OF_DAY)
                                    taskHour == hour24
                                }

                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                                    Text(hourText, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = subTextColor, modifier = Modifier.width(45.dp).padding(top = 14.dp))

                                    if (tasksForThisHour.isEmpty()) {
                                        Spacer(modifier = Modifier.height(1.dp).weight(1f).padding(top = 22.dp).background(borderColor.copy(alpha = 0.3f)))
                                    } else {
                                        Column(modifier = Modifier.weight(1f)) {
                                            tasksForThisHour.forEach { task ->
                                                val exactTimeText = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(task.dueDateMillis!!))
                                                TimelineCard(
                                                    title = task.title,
                                                    time = exactTimeText,
                                                    containerColor = cardBgColor,
                                                    textColor = textColor,
                                                    borderColor = borderColor,
                                                    tag = task.tag,
                                                    onClick = { editingTask = task }
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                            }
                                        }
                                    }
                                }
                            }
                            item { Spacer(modifier = Modifier.height(32.dp)) }
                        }
                    }
                }
            }
            "Settings" -> {
                var settingsScreenState by remember { mutableStateOf("Main") }
                var showLogoutConfirm by remember { mutableStateOf(false) }

                when (settingsScreenState) {
                    "Main" -> {
                        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 20.dp)) {
                            Text("Settings", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = textColor)
                            Text("Manage your account preferences and app configuration.", color = subTextColor)
                            Spacer(modifier = Modifier.height(24.dp))

                            Card(
                                modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = cardBgColor), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, borderColor)
                            ) {
                                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.AccountCircle, contentDescription = null, modifier = Modifier.size(50.dp), tint = subTextColor)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text("Alex Mercer", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textColor)
                                            Text("alex.mercer@example.com", fontSize = 13.sp, color = subTextColor)
                                        }
                                    }
                                    Box(modifier = Modifier.border(1.dp, borderColor, RoundedCornerShape(8.dp)).clickable { settingsScreenState = "EditProfile" }.padding(horizontal = 12.dp, vertical = 6.dp)) {
                                        Text("Edit Profile", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(24.dp))

                            Card(
                                modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = cardBgColor), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, borderColor)
                            ) {
                                Column {
                                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.Settings, contentDescription = null, tint = Color(0xFF0058BC))
                                            Spacer(modifier = Modifier.width(16.dp))
                                            Column {
                                                Text("Appearance", fontWeight = FontWeight.Bold, color = textColor)
                                                Text(if (isDarkMode) "Dark Mode" else "Light Mode", fontSize = 12.sp, color = subTextColor)
                                            }
                                        }
                                        Switch(checked = isDarkMode, onCheckedChange = onThemeToggle, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF0058BC)))
                                    }

                                    SettingsActionRow("Notifications", "Manage alerts and reminders", Icons.Filled.Notifications, textColor, subTextColor) { settingsScreenState = "Notifications" }
                                    SettingsActionRow("Privacy & Security", "Passwords and data management", Icons.Filled.Lock, textColor, subTextColor) { settingsScreenState = "Privacy" }
                                    SettingsActionRow("About", "Version 2.4.1", Icons.Filled.Info, textColor, subTextColor, false) {}
                                }
                            }
                            Spacer(modifier = Modifier.weight(1f))

                            Button(
                                onClick = { showLogoutConfirm = true }, modifier = Modifier.fillMaxWidth().height(50.dp).padding(bottom = 8.dp),
                                shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = if (isDarkMode) Color(0xFF241616) else Color(0xFFFCE8E6)),
                                border = BorderStroke(1.dp, Color(0xFFBA1A1A).copy(alpha = 0.3f))
                            ) {
                                Text("Log Out", color = Color(0xFFBA1A1A), fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    "EditProfile" -> {
                        EditProfileScreenView(textColor = textColor, subTextColor = subTextColor, cardBgColor = cardBgColor, paddingValues = paddingValues, onBackClick = { settingsScreenState = "Main" })
                    }

                    "Notifications" -> {
                        NotificationSettingsScreenView(textColor = textColor, subTextColor = subTextColor, cardBgColor = cardBgColor, paddingValues = paddingValues, onBackClick = { settingsScreenState = "Main" })
                    }

                    "Privacy" -> {
                        PrivacySecurityScreenView(textColor = textColor, subTextColor = subTextColor, cardBgColor = cardBgColor, paddingValues = paddingValues, onBackClick = { settingsScreenState = "Main" })
                    }
                }

                if (showLogoutConfirm) {
                    AlertDialog(
                        onDismissRequest = { showLogoutConfirm = false }, title = { Text("Log Out", fontWeight = FontWeight.Bold, color = Color(0xFFBA1A1A)) }, text = { Text("Are you sure you want to log out of SecondBrain?") },
                        confirmButton = {
                            TextButton(onClick = {
                                showLogoutConfirm = false
                                currentTab = "Tasks"
                            }) {
                                Text("Log Out", color = Color(0xFFBA1A1A), fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = { TextButton(onClick = { showLogoutConfirm = false }) { Text("Cancel") } }
                    )
                }
            }
        }
    }

    if (showAddBottomSheet) {
        ModalBottomSheet(onDismissRequest = { showAddBottomSheet = false }, sheetState = addSheetState, containerColor = cardBgColor, dragHandle = null) {
            AddTaskBottomSheetUI(onClose = { showAddBottomSheet = false }, onCreateTask = { newTask -> onAddTask(newTask); showAddBottomSheet = false })
        }
    }

    if (editingTask != null) {
        ModalBottomSheet(onDismissRequest = { editingTask = null }, sheetState = editSheetState, containerColor = cardBgColor, dragHandle = null) {
            EditTaskBottomSheetUI(todo = editingTask!!, onClose = { editingTask = null }, onUpdateTask = { updatedTask -> onAddTask(updatedTask); editingTask = null }, onDeleteTask = { taskToDelete -> onDeleteTask(taskToDelete); editingTask = null })
        }
    }

    if (showAnalyticsBottomSheet) {
        ModalBottomSheet(onDismissRequest = { showAnalyticsBottomSheet = false }, sheetState = analyticsSheetState, containerColor = cardBgColor, dragHandle = null) {
            AnalyticsBottomSheetUI(todoList = todoList, onClose = { showAnalyticsBottomSheet = false }, textColor = textColor, subTextColor = subTextColor)
        }
    }
}

@Composable
fun EditProfileScreenView(textColor: Color, subTextColor: Color, cardBgColor: Color, paddingValues: androidx.compose.foundation.layout.PaddingValues, onBackClick: () -> Unit) {
    var name by remember { mutableStateOf("Alex Mercer") }
    var email by remember { mutableStateOf("alex.mercer@example.com") }

    Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = textColor)
            }
            Text("Edit Profile", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = textColor)
        }

        OutlinedTextField(
            value = name, onValueChange = { name = it },
            label = { Text("Full Name", color = subTextColor) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = textColor, unfocusedTextColor = textColor,
                focusedBorderColor = Color(0xFF0058BC), unfocusedBorderColor = subTextColor
            )
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = email, onValueChange = { email = it },
            label = { Text("Email Address", color = subTextColor) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = textColor, unfocusedTextColor = textColor,
                focusedBorderColor = Color(0xFF0058BC), unfocusedBorderColor = subTextColor
            )
        )
        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onBackClick, modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0058BC))
        ) {
            Text("Save Changes", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun NotificationSettingsScreenView(textColor: Color, subTextColor: Color, cardBgColor: Color, paddingValues: androidx.compose.foundation.layout.PaddingValues, onBackClick: () -> Unit) {
    var pushEnabled by remember { mutableStateOf(true) }
    var dailySummary by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = textColor)
            }
            Text("Notifications", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = textColor)
        }

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = cardBgColor), shape = RoundedCornerShape(16.dp)) {
            Column {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Task Reminders", fontWeight = FontWeight.Bold, color = textColor)
                        Text("Alerts for upcoming deadlines", fontSize = 12.sp, color = subTextColor)
                    }
                    Switch(checked = pushEnabled, onCheckedChange = { pushEnabled = it }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF0058BC)))
                }
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Daily Summary", fontWeight = FontWeight.Bold, color = textColor)
                        Text("Morning overview of today's tasks", fontSize = 12.sp, color = subTextColor)
                    }
                    Switch(checked = dailySummary, onCheckedChange = { dailySummary = it }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF0058BC)))
                }
            }
        }
    }
}

@Composable
fun PrivacySecurityScreenView(textColor: Color, subTextColor: Color, cardBgColor: Color, paddingValues: androidx.compose.foundation.layout.PaddingValues, onBackClick: () -> Unit) {
    var biometricEnabled by remember { mutableStateOf(false) }
    var cloudSyncEnabled by remember { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = textColor)
            }
            Text("Privacy & Security", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = textColor)
        }

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = cardBgColor), shape = RoundedCornerShape(16.dp)) {
            Column {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Biometric Login", fontWeight = FontWeight.Bold, color = textColor)
                        Text("Require fingerprint/face to open app", fontSize = 12.sp, color = subTextColor)
                    }
                    Switch(checked = biometricEnabled, onCheckedChange = { biometricEnabled = it }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF0058BC)))
                }
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Cloud Sync", fontWeight = FontWeight.Bold, color = textColor)
                        Text("Backup tasks securely to the cloud", fontSize = 12.sp, color = subTextColor)
                    }
                    Switch(checked = cloudSyncEnabled, onCheckedChange = { cloudSyncEnabled = it }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF0058BC)))
                }
            }
        }
    }
}

@Composable
fun AnalyticsBottomSheetUI(todoList: List<TodoItem>, onClose: () -> Unit, textColor: Color, subTextColor: Color) {
    val total = todoList.size
    val completed = todoList.count { it.isCompleted }
    val overdue = todoList.count { !it.isCompleted && isOverdue(it.dueDateMillis) }

    val workCount = todoList.count { it.tag == "Work" }
    val homeCount = todoList.count { it.tag == "Home" }
    val healthCount = todoList.count { it.tag == "Health" }

    val progress = if (total > 0) completed.toFloat() / total.toFloat() else 0f
    val percentage = (progress * 100).toInt()

    Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Productivity Analytics", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = textColor)
            IconButton(onClick = onClose) { Icon(Icons.Filled.Close, contentDescription = "Kapat", tint = textColor) }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$total", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = textColor)
                Text("Total Tasks", fontSize = 12.sp, color = subTextColor)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$percentage%", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0058BC))
                Text("Completion Rate", fontSize = 12.sp, color = subTextColor)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$overdue", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color(0xFFBA1A1A))
                Text("Overdue", fontSize = 12.sp, color = subTextColor)
            }
        }
        Spacer(modifier = Modifier.height(32.dp))

        Text("Tag Breakdown", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Work: $workCount", color = textColor, modifier = Modifier.background(Color(0xFFD8E2FF), RoundedCornerShape(8.dp)).padding(8.dp))
            Text("Home: $homeCount", color = textColor, modifier = Modifier.background(Color(0xFFD8E2FF), RoundedCornerShape(8.dp)).padding(8.dp))
            Text("Health: $healthCount", color = textColor, modifier = Modifier.background(Color(0xFFD8E2FF), RoundedCornerShape(8.dp)).padding(8.dp))
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

fun generateCalendarGrid(monthOffset: Int): List<Long> {
    val cal = Calendar.getInstance()
    cal.add(Calendar.MONTH, monthOffset)
    cal.set(Calendar.DAY_OF_MONTH, 1)
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1
    val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

    val days = mutableListOf<Long>()
    for (i in 0 until firstDayOfWeek) days.add(0L)

    for (i in 1..maxDays) {
        days.add(cal.timeInMillis)
        cal.add(Calendar.DAY_OF_MONTH, 1)
    }
    while (days.size % 7 != 0) days.add(0L)
    return days
}

fun generateFiveDayStrip(centerDateMillis: Long): List<Long> {
    val days = mutableListOf<Long>()
    val cal = Calendar.getInstance().apply { timeInMillis = centerDateMillis }
    cal.add(Calendar.DAY_OF_MONTH, -2)
    for (i in 0..4) {
        days.add(cal.timeInMillis)
        cal.add(Calendar.DAY_OF_MONTH, 1)
    }
    return days
}

@Composable
fun TimelineCard(title: String, time: String, containerColor: Color, textColor: Color, borderColor: Color, tag: String? = null, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(start = 12.dp).clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, fontWeight = FontWeight.Bold, color = textColor, fontSize = 15.sp)
                Icon(Icons.Filled.MoreVert, contentDescription = null, tint = textColor.copy(alpha = 0.6f))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(time, fontSize = 12.sp, color = textColor.copy(alpha = 0.7f))
                if (tag != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(tag, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0058BC), modifier = Modifier.background(Color(0xFFD8E2FF), RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp))
                }
            }
        }
    }
}

@Composable
fun SettingsActionRow(title: String, subtitle: String, icon: ImageVector, textColor: Color, subTextColor: Color, hasChevron: Boolean = true, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = subTextColor)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, color = textColor)
                Text(subtitle, fontSize = 12.sp, color = subTextColor)
            }
        }
        if (hasChevron) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = subTextColor)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskBottomSheetUI(onClose: () -> Unit, onCreateTask: (TodoItem) -> Unit) {
    val context = LocalContext.current
    var taskTitle by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("High") }
    var selectedTag by remember { mutableStateOf("Work") }

    var showDatePicker by remember { mutableStateOf(false) }
    var dueDateMillis by remember { mutableStateOf<Long?>(System.currentTimeMillis()) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())

    val formattedDate = dueDateMillis?.let { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(it)) } ?: "No date"
    val formattedTime = dueDateMillis?.let { SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(it)) } ?: "12:00 AM"

    val timePickerDialog = TimePickerDialog(
        context,
        { _, hourOfDay, minute ->
            val cal = Calendar.getInstance()
            dueDateMillis?.let { cal.timeInMillis = it }
            cal.set(Calendar.HOUR_OF_DAY, hourOfDay)
            cal.set(Calendar.MINUTE, minute)
            cal.set(Calendar.SECOND, 0)
            dueDateMillis = cal.timeInMillis
        },
        Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
        Calendar.getInstance().get(Calendar.MINUTE),
        false
    )

    Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("New Task", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onClose) { Icon(Icons.Filled.Close, contentDescription = "Kapat") }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text("Task name", fontSize = 12.sp, fontWeight = FontWeight.Medium)
        BasicTextField(
            value = taskTitle, onValueChange = { taskTitle = it }, textStyle = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B1B1D)),
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 16.dp),
            decorationBox = { innerTextField -> if (taskTitle.isEmpty()) Text("What needs to be done?", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC1C6D7)); innerTextField() }
        )

        BasicTextField(
            value = notes, onValueChange = { notes = it }, textStyle = TextStyle(fontSize = 14.sp, color = Color(0xFF1B1B1D)),
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFF0EDEF), RoundedCornerShape(12.dp)).background(Color(0xFFFCF8FB), RoundedCornerShape(12.dp)).padding(16.dp).height(80.dp),
            decorationBox = { innerTextField ->
                Column {
                    Text("NOTES", fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Box { if (notes.isEmpty()) Text("Add more details...", color = Color(0xFF717786), fontSize = 14.sp); innerTextField() }
                }
            }
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.weight(1f).border(1.dp, Color(0xFFF0EDEF), RoundedCornerShape(12.dp)).clickable { showDatePicker = true }.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.DateRange, contentDescription = "Tarih", tint = Color(0xFF0058BC), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Date", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(formattedDate, fontSize = 13.sp)
                }
            }
            Row(
                modifier = Modifier.weight(1f).border(1.dp, Color(0xFFF0EDEF), RoundedCornerShape(12.dp)).clickable { timePickerDialog.show() }.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Notifications, contentDescription = "Saat", tint = Color(0xFF0058BC), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Time", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(formattedTime, fontSize = 13.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text("Priority", fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFF0EDEF), RoundedCornerShape(12.dp)).padding(4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("Low", "Medium", "High").forEach { level ->
                val isSelected = priority == level
                Box(modifier = Modifier.weight(1f).background(if (isSelected) Color(0xFF0058BC) else Color.Transparent, RoundedCornerShape(8.dp)).clickable { priority = level }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Text(text = level, color = if (isSelected) Color.White else Color(0xFF414755), fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text("Tags", fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CustomTagChip("Work", Icons.Filled.Settings, selectedTag == "Work") { selectedTag = "Work" }
            CustomTagChip("Home", Icons.Filled.Home, selectedTag == "Home") { selectedTag = "Home" }
            CustomTagChip("Health", Icons.Filled.Favorite, selectedTag == "Health") { selectedTag = "Health" }
        }
        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                if (taskTitle.isNotBlank()) onCreateTask(
                    TodoItem(
                        title = taskTitle,
                        isCompleted = false,
                        notes = notes,
                        priority = priority,
                        tag = selectedTag,
                        dueDateMillis = dueDateMillis
                    )
                )
            },
            modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0058BC))
        ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Create Task", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) { Text("Cancel", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = { TextButton(onClick = { dueDateMillis = datePickerState.selectedDateMillis; showDatePicker = false }) { Text("OK", color = Color(0xFF0058BC)) } },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = datePickerState) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTaskBottomSheetUI(todo: TodoItem, onClose: () -> Unit, onUpdateTask: (TodoItem) -> Unit, onDeleteTask: (TodoItem) -> Unit) {
    val context = LocalContext.current
    var taskTitle by remember { mutableStateOf(todo.title) }
    var notes by remember { mutableStateOf(todo.notes) }
    var priority by remember { mutableStateOf(todo.priority) }
    var selectedTag by remember { mutableStateOf(todo.tag) }

    var showDatePicker by remember { mutableStateOf(false) }
    var dueDateMillis by remember { mutableStateOf(todo.dueDateMillis) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = todo.dueDateMillis)

    val formattedDate = dueDateMillis?.let { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(it)) } ?: "No date"
    val formattedTime = dueDateMillis?.let { SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(it)) } ?: "12:00 AM"

    val timePickerDialog = TimePickerDialog(
        context,
        { _, hourOfDay, minute ->
            val cal = Calendar.getInstance()
            dueDateMillis?.let { cal.timeInMillis = it }
            cal.set(Calendar.HOUR_OF_DAY, hourOfDay)
            cal.set(Calendar.MINUTE, minute)
            cal.set(Calendar.SECOND, 0)
            dueDateMillis = cal.timeInMillis
        },
        dueDateMillis?.let { Calendar.getInstance().apply { timeInMillis = it }.get(Calendar.HOUR_OF_DAY) } ?: 12,
        dueDateMillis?.let { Calendar.getInstance().apply { timeInMillis = it }.get(Calendar.MINUTE) } ?: 0,
        false
    )

    Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Edit Task", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onClose) { Icon(Icons.Filled.Close, contentDescription = "Kapat") }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text("Task name", fontSize = 12.sp, fontWeight = FontWeight.Medium)
        BasicTextField(
            value = taskTitle, onValueChange = { taskTitle = it }, textStyle = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B1B1D)),
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 16.dp)
        )

        BasicTextField(
            value = notes, onValueChange = { notes = it }, textStyle = TextStyle(fontSize = 14.sp, color = Color(0xFF1B1B1D)),
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFF0EDEF), RoundedCornerShape(12.dp)).background(Color(0xFFFCF8FB), RoundedCornerShape(12.dp)).padding(16.dp).height(80.dp),
            decorationBox = { innerTextField ->
                Column {
                    Text("NOTES", fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Box { if (notes.isEmpty()) Text("Add details...", color = Color(0xFF717786), fontSize = 14.sp); innerTextField() }
                }
            }
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.weight(1f).border(1.dp, Color(0xFFF0EDEF), RoundedCornerShape(12.dp)).clickable { showDatePicker = true }.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.DateRange, contentDescription = "Tarih", tint = Color(0xFF0058BC), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Date", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(formattedDate, fontSize = 13.sp)
                }
            }
            Row(
                modifier = Modifier.weight(1f).border(1.dp, Color(0xFFF0EDEF), RoundedCornerShape(12.dp)).clickable { timePickerDialog.show() }.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Notifications, contentDescription = "Saat", tint = Color(0xFF0058BC), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Time", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(formattedTime, fontSize = 13.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text("Priority", fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFF0EDEF), RoundedCornerShape(12.dp)).padding(4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("Low", "Medium", "High").forEach { level ->
                val isSelected = priority == level
                Box(modifier = Modifier.weight(1f).background(if (isSelected) Color(0xFF0058BC) else Color.Transparent, RoundedCornerShape(8.dp)).clickable { priority = level }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Text(text = level, color = if (isSelected) Color.White else Color(0xFF414755), fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { if (taskTitle.isNotBlank()) onUpdateTask(todo.copy(title = taskTitle, notes = notes, priority = priority, tag = selectedTag, dueDateMillis = dueDateMillis)) },
            modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0058BC))
        ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Save Changes", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = { onDeleteTask(todo) }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBA1A1A))
        ) {
            Icon(Icons.Filled.Delete, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Delete Task", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = { TextButton(onClick = { dueDateMillis = datePickerState.selectedDateMillis; showDatePicker = false }) { Text("OK", color = Color(0xFF0058BC)) } },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = datePickerState) }
    }
}

@Composable
fun CustomTagChip(text: String, icon: ImageVector, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.background(if (isSelected) Color(0xFFD8E2FF) else Color(0xFFF0EDEF), RoundedCornerShape(16.dp)).border(if (isSelected) 1.dp else 0.dp, if (isSelected) Color(0xFF0058BC) else Color.Transparent, RoundedCornerShape(16.dp)).clickable { onClick() }.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = if (isSelected) Color(0xFF0058BC) else Color(0xFF414755))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text, color = if (isSelected) Color(0xFF0058BC) else Color(0xFF414755), style = MaterialTheme.typography.labelMedium, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
fun TaskCard(todo: TodoItem, cardBgColor: Color, textColor: Color, subTextColor: Color, borderColor: Color, onToggle: () -> Unit, onClick: () -> Unit) {
    val displayDate = todo.dueDateMillis?.let { SimpleDateFormat("MMM dd, h:mm a", Locale.getDefault()).format(Date(it)) } ?: "No date & time"
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() }, colors = CardDefaults.cardColors(containerColor = cardBgColor), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, borderColor)) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = if (todo.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.Circle, contentDescription = "Durum", tint = if (todo.isCompleted) Color(0xFF0058BC) else Color(0xFFC1C6D7), modifier = Modifier.size(28.dp).clickable { onToggle() })
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = todo.title, style = MaterialTheme.typography.bodyLarge, color = if (todo.isCompleted) subTextColor else textColor, fontWeight = FontWeight.Medium, textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else TextDecoration.None)
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = todo.tag.uppercase(Locale.getDefault()), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF0058BC), modifier = Modifier.background(Color(0xFFD8E2FF), RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Filled.DateRange, contentDescription = "Saat", modifier = Modifier.size(14.dp), tint = subTextColor)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(displayDate, style = MaterialTheme.typography.labelSmall, color = subTextColor)
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Detay", tint = subTextColor)
        }
    }
}

@Composable
fun ChipItem(text: String, isSelected: Boolean, isDarkMode: Boolean, onClick: () -> Unit) {
    Box(modifier = Modifier.background(if (isSelected) Color(0xFF0058BC) else if (isDarkMode) Color(0xFF242936) else Color(0xFFF0EDEF), RoundedCornerShape(16.dp)).clickable { onClick() }.padding(horizontal = 16.dp, vertical = 6.dp)) {
        Text(text, color = if (isSelected) Color.White else if (isDarkMode) Color.White else Color(0xFF414755), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun TodaysFocusCard(cardBgColor: Color, textColor: Color, borderColor: Color, viewModel: TodoViewModel) {
    val total by viewModel.todayTotalTasks.collectAsState(initial = 0)
    val completed by viewModel.todayCompletedTasks.collectAsState(initial = 0)
    val progress = if (total > 0) completed.toFloat() / total.toFloat() else 0f
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = cardBgColor), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, borderColor)) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("TODAY'S FOCUS", color = Color(0xFF0058BC), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("$completed of $total completed", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = textColor)
            Spacer(modifier = Modifier.height(16.dp))
            Box(modifier = Modifier.fillMaxWidth().height(4.dp).background(Color(0xFFE4E2E4), CircleShape)) {
                Box(modifier = Modifier.fillMaxWidth(progress).height(4.dp).background(Color(0xFF0058BC), CircleShape))
            }
        }
    }
}

@Composable
fun StaySharpCard(cardBgColor: Color, textColor: Color, borderColor: Color, subTextColor: Color, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() }, colors = CardDefaults.cardColors(containerColor = cardBgColor), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, borderColor)) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Stay Sharp", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = textColor)
                Text("Review your evening routine.", style = MaterialTheme.typography.bodyMedium, color = subTextColor)
                Spacer(modifier = Modifier.height(8.dp))
                Text("View analytics →", style = MaterialTheme.typography.labelMedium, color = Color(0xFF0058BC), fontWeight = FontWeight.Bold)
            }
        }
    }
}