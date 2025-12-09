package com.sun.daymemo.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CalendarViewWeek
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sun.daymemo.model.Anniversary
import com.sun.daymemo.model.AnniversaryType
import com.sun.daymemo.model.CalendarType
import com.sun.daymemo.model.ReminderAdvance
import com.sun.daymemo.model.typeToString
import com.sun.daymemo.ui.theme.DayMemoTheme
import com.sun.daymemo.utils.LunarUtils
import com.sun.daymemo.viewmodel.AnniversaryViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.Year
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

enum class RepeatType {
    NONE,
    YEARLY,
    MONTHLY,
    WEEKLY
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAnniversaryScreen(
        onNavigateBack: () -> Unit,
        onSaveAnniversary: (Anniversary) -> Unit,
        viewModel: AnniversaryViewModel =
                viewModel(
                        factory =
                                ViewModelProvider.AndroidViewModelFactory.getInstance(
                                        LocalContext.current.applicationContext as
                                                android.app.Application
                                )
                ),
        editingAnniversaryId: Int = -1
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(LocalDate.now()) }
    var notes by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(AnniversaryType.CUSTOM) }
    var repeatType by remember { mutableStateOf(RepeatType.NONE) }

    // 日历类型
    var calendarType by remember { mutableStateOf(CalendarType.GREGORIAN) }

    // 农历日期
    var lunarMonth by remember { mutableIntStateOf(1) }
    var lunarDay by remember { mutableIntStateOf(1) }
    var isLeapMonth by remember { mutableStateOf(false) }

    // 每月重复的日期（1-31）
    var monthlyDay by remember { mutableIntStateOf(date.dayOfMonth) }

    // 每周重复的星期几（1-7）
    var weeklyDay by remember { mutableIntStateOf(date.dayOfWeek.value) }

    // 提醒设置
    var isReminderEnabled by remember { mutableStateOf(false) }
    var reminderHour by remember { mutableIntStateOf(9) }
    var reminderMinute by remember { mutableIntStateOf(0) }
    var reminderAdvanceDays by remember { mutableIntStateOf(0) }
    var repeatReminder by remember { mutableStateOf(false) }

    // 检查是否处于编辑模式
    val isEditing = editingAnniversaryId > 0

    // 如果是编辑模式，加载现有数据
    LaunchedEffect(editingAnniversaryId) {
        if (isEditing) {
            val anniversary = viewModel.getAnniversaryByIdSync(editingAnniversaryId)
            anniversary?.let {
                name = it.name
                notes = it.notes ?: ""
                selectedType = AnniversaryType.CUSTOM // 可以根据需要扩展类型映射
                calendarType = it.calendarType
                lunarMonth = it.lunarMonth
                lunarDay = it.lunarDay
                isLeapMonth = it.isLeapMonth
                isReminderEnabled = it.isReminderEnabled
                reminderHour = it.reminderTime.split(":")[0].toInt()
                reminderMinute = it.reminderTime.split(":")[1].toInt()
                reminderAdvanceDays = it.reminderAdvanceDays
                repeatReminder = it.repeatReminder

                if (it.calendarType == CalendarType.LUNAR) {
                    // 农历模式，date 字段为空，使用农历字段
                } else {
                    // 公历模式，从 date 字段解析
                    try {
                        date = LocalDate.parse(it.date)
                        monthlyDay = date.dayOfMonth
                        weeklyDay = date.dayOfWeek.value
                    } catch (e: Exception) {
                        date = LocalDate.now()
                    }
                }

                repeatType =
                        when {
                            it.weekly -> RepeatType.WEEKLY
                            it.monthly -> RepeatType.MONTHLY
                            it.yearly -> RepeatType.YEARLY
                            else -> RepeatType.NONE
                        }
            }
        }
    }

    // 对话框状态
    var showDatePicker by remember { mutableStateOf(false) }
    var showMonthDayPicker by remember { mutableStateOf(false) }
    var showWeekDayPicker by remember { mutableStateOf(false) }
    var showLunarMonthPicker by remember { mutableStateOf(false) }
    var showLunarDayPicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    // 协程作用域
    val coroutineScope = rememberCoroutineScope()

    // 权限请求启动器
    val notificationPermissionLauncher =
            rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                if (isGranted) {
                    isReminderEnabled = true
                } else {
                    Toast.makeText(context, "需要通知权限才能发送提醒", Toast.LENGTH_SHORT).show()
                    isReminderEnabled = false
                }
            }

    // 保存状态跟踪
    var isSaving by remember { mutableStateOf(false) }
    var saveComplete by remember { mutableStateOf(false) }

    // 监听保存完成状态，触发导航
    LaunchedEffect(saveComplete) {
        if (saveComplete) {
            onNavigateBack()
        }
    }

    Scaffold(
            topBar = {
                Surface(tonalElevation = 3.dp, shadowElevation = 4.dp) {
                    TopAppBar(
                            title = {
                                Text(
                                        if (isEditing) "编辑纪念日" else "添加纪念日",
                                        style = MaterialTheme.typography.titleLarge
                                )
                            },
                            navigationIcon = {
                                IconButton(onClick = onNavigateBack) {
                                    Icon(
                                            Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "返回",
                                            tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            colors =
                                    androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                                            containerColor = MaterialTheme.colorScheme.surface
                                    )
                    )
                }
            }
    ) { innerPadding ->
        Surface(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                color = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {
            Column(
                    modifier =
                            Modifier.fillMaxSize()
                                    .padding(16.dp)
                                    .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 基本信息卡片
                Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors =
                                CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                                text = "基本信息",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                        )

                        OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("事件名称") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                        )

                        Text(text = "事件类型", style = MaterialTheme.typography.bodyMedium)

                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AnniversaryType.entries.forEach { type ->
                                FilterChip(
                                        selected = (type == selectedType),
                                        onClick = { selectedType = type },
                                        label = { Text(typeToString(type)) },
                                        leadingIcon =
                                                if (type == selectedType) {
                                                    {
                                                        Icon(
                                                                Icons.Filled.Save,
                                                                contentDescription = null,
                                                                modifier = Modifier.height(18.dp)
                                                        )
                                                    }
                                                } else null
                                )
                            }
                        }
                    }
                }

                // 日历类型选择卡片
                Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors =
                                CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                                text = "日历类型",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                        )

                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CalendarType.entries.forEach { type ->
                                FilterChip(
                                        selected = (type == calendarType),
                                        onClick = { calendarType = type },
                                        label = { Text(type.displayName) }
                                )
                            }
                        }

                        // 农历闰月选项
                        if (calendarType == CalendarType.LUNAR) {
                            Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                        checked = isLeapMonth,
                                        onCheckedChange = { isLeapMonth = it }
                                )
                                Text(
                                        text = "闰月",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(start = 4.dp)
                                )
                            }
                        }
                    }
                }

                // 日期和重复选项卡片
                Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors =
                                CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                                text = "日期和重复设置",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                        )

                        Text(text = "重复选项", style = MaterialTheme.typography.bodyMedium)

                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                            Triple(RepeatType.NONE, "不重复", null),
                                            Triple(
                                                    RepeatType.YEARLY,
                                                    "每年",
                                                    Icons.Outlined.CalendarMonth
                                            ),
                                            Triple(
                                                    RepeatType.MONTHLY,
                                                    "每月",
                                                    Icons.Outlined.CalendarToday
                                            ),
                                            Triple(
                                                    RepeatType.WEEKLY,
                                                    "每周",
                                                    Icons.Outlined.CalendarViewWeek
                                            )
                                    )
                                    .forEach { (type, label, icon) ->
                                        FilterChip(
                                                selected = (type == repeatType),
                                                onClick = { repeatType = type },
                                                label = { Text(label) },
                                                leadingIcon =
                                                        if (icon != null) {
                                                            {
                                                                Icon(
                                                                        imageVector = icon,
                                                                        contentDescription = null,
                                                                        modifier =
                                                                                Modifier.height(
                                                                                        18.dp
                                                                                )
                                                                )
                                                            }
                                                        } else null
                                        )
                                    }
                        }

                        // 日期选择
                        if (calendarType == CalendarType.LUNAR) {
                            // 农历日期选择
                            Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // 月份选择
                                OutlinedTextField(
                                        value =
                                                if (isLeapMonth)
                                                        "闰${LunarUtils.getMonthName(lunarMonth)}"
                                                else LunarUtils.getMonthName(lunarMonth),
                                        onValueChange = {},
                                        label = { Text("月份") },
                                        modifier = Modifier.weight(1f),
                                        readOnly = true,
                                        trailingIcon = {
                                            IconButton(onClick = { showLunarMonthPicker = true }) {
                                                Icon(Icons.Outlined.CalendarMonth, "选择月份")
                                            }
                                        }
                                )

                                // 日期选择
                                OutlinedTextField(
                                        value = LunarUtils.getDayName(lunarDay),
                                        onValueChange = {},
                                        label = { Text("日期") },
                                        modifier = Modifier.weight(1f),
                                        readOnly = true,
                                        trailingIcon = {
                                            IconButton(onClick = { showLunarDayPicker = true }) {
                                                Icon(Icons.Outlined.CalendarToday, "选择日期")
                                            }
                                        }
                                )
                            }
                        } else {
                            // 公历日期选择
                            when (repeatType) {
                                RepeatType.NONE, RepeatType.YEARLY -> {
                                    OutlinedTextField(
                                            value =
                                                    date.format(
                                                            DateTimeFormatter.ofPattern(
                                                                    "yyyy年MM月dd日",
                                                                    Locale.CHINA
                                                            )
                                                    ),
                                            onValueChange = {},
                                            label = { Text("日期") },
                                            modifier = Modifier.fillMaxWidth(),
                                            readOnly = true,
                                            trailingIcon = {
                                                IconButton(onClick = { showDatePicker = true }) {
                                                    Icon(Icons.Outlined.CalendarMonth, "选择日期")
                                                }
                                            }
                                    )
                                }
                                RepeatType.MONTHLY -> {
                                    OutlinedTextField(
                                            value = "每月 $monthlyDay 日",
                                            onValueChange = {},
                                            label = { Text("每月日期") },
                                            modifier = Modifier.fillMaxWidth(),
                                            readOnly = true,
                                            trailingIcon = {
                                                IconButton(
                                                        onClick = { showMonthDayPicker = true }
                                                ) { Icon(Icons.Outlined.CalendarToday, "选择日期") }
                                            }
                                    )
                                }
                                RepeatType.WEEKLY -> {
                                    val weekDayNames =
                                            listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
                                    OutlinedTextField(
                                            value = "每周${weekDayNames[weeklyDay - 1]}",
                                            onValueChange = {},
                                            label = { Text("每周日期") },
                                            modifier = Modifier.fillMaxWidth(),
                                            readOnly = true,
                                            trailingIcon = {
                                                IconButton(onClick = { showWeekDayPicker = true }) {
                                                    Icon(Icons.Outlined.CalendarViewWeek, "选择星期")
                                                }
                                            }
                                    )
                                }
                            }
                        }
                    }
                }

                // 提醒设置卡片
                Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors =
                                CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                        Icons.Outlined.Notifications,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(end = 8.dp)
                                )
                                Text(
                                        text = "提醒设置",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Switch(
                                    checked = isReminderEnabled,
                                    onCheckedChange = { checked ->
                                        if (checked) {
                                            if (Build.VERSION.SDK_INT >=
                                                            Build.VERSION_CODES.TIRAMISU
                                            ) {
                                                if (ContextCompat.checkSelfPermission(
                                                                context,
                                                                Manifest.permission
                                                                        .POST_NOTIFICATIONS
                                                        ) == PackageManager.PERMISSION_GRANTED
                                                ) {
                                                    isReminderEnabled = true
                                                } else {
                                                    notificationPermissionLauncher.launch(
                                                            Manifest.permission.POST_NOTIFICATIONS
                                                    )
                                                }
                                            } else {
                                                isReminderEnabled = true
                                            }
                                        } else {
                                            isReminderEnabled = false
                                        }
                                    }
                            )
                        }

                        if (isReminderEnabled) {
                            // 提醒时间
                            OutlinedTextField(
                                    value =
                                            String.format(
                                                    "%02d:%02d",
                                                    reminderHour,
                                                    reminderMinute
                                            ),
                                    onValueChange = {},
                                    label = { Text("提醒时间") },
                                    modifier = Modifier.fillMaxWidth(),
                                    readOnly = true,
                                    trailingIcon = {
                                        IconButton(onClick = { showTimePicker = true }) {
                                            Icon(Icons.Outlined.Notifications, "选择时间")
                                        }
                                    }
                            )

                            // 提前提醒
                            Text(text = "提前提醒", style = MaterialTheme.typography.bodyMedium)
                            @OptIn(ExperimentalLayoutApi::class)
                            FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ReminderAdvance.entries.forEach { advance ->
                                    FilterChip(
                                            selected = (advance.days == reminderAdvanceDays),
                                            onClick = { reminderAdvanceDays = advance.days },
                                            label = { Text(advance.displayName) }
                                    )
                                }
                            }

                            // 重复提醒
                            Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                        text = "重复提醒（每2小时）",
                                        style = MaterialTheme.typography.bodyMedium
                                )
                                Checkbox(
                                        checked = repeatReminder,
                                        onCheckedChange = { repeatReminder = it }
                                )
                            }
                        }
                    }
                }

                // 备注卡片
                Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors =
                                CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                                text = "备注信息",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                        )
                        OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = { Text("备注") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3,
                                maxLines = 5
                        )
                    }
                }

                // 保存按钮
                Button(
                        onClick = {
                            val formattedDate =
                                    when {
                                        calendarType == CalendarType.LUNAR -> ""
                                        repeatType == RepeatType.NONE ||
                                                repeatType == RepeatType.YEARLY -> {
                                            date.format(DateTimeFormatter.ISO_LOCAL_DATE)
                                        }
                                        repeatType == RepeatType.MONTHLY -> {
                                            try {
                                                LocalDate.of(
                                                                date.year,
                                                                date.month,
                                                                monthlyDay.coerceAtMost(
                                                                        date.month.length(
                                                                                Year.isLeap(
                                                                                        date.year
                                                                                                .toLong()
                                                                                )
                                                                        )
                                                                )
                                                        )
                                                        .format(DateTimeFormatter.ISO_LOCAL_DATE)
                                            } catch (e: Exception) {
                                                date.format(DateTimeFormatter.ISO_LOCAL_DATE)
                                            }
                                        }
                                        else -> {
                                            val today = LocalDate.now()
                                            val daysToAdd =
                                                    (weeklyDay - today.dayOfWeek.value + 7) % 7
                                            today.plusDays(daysToAdd.toLong())
                                                    .format(DateTimeFormatter.ISO_LOCAL_DATE)
                                        }
                                    }

                            val newAnniversary =
                                    Anniversary(
                                            id = if (isEditing) editingAnniversaryId else 0,
                                            name =
                                                    if (name.isNotBlank()) name
                                                    else typeToString(selectedType),
                                            date = formattedDate,
                                            notes = if (notes.isNotBlank()) notes else null,
                                            monthly = repeatType == RepeatType.MONTHLY,
                                            yearly = repeatType == RepeatType.YEARLY,
                                            weekly = repeatType == RepeatType.WEEKLY,
                                            calendarType = calendarType,
                                            lunarMonth = lunarMonth,
                                            lunarDay = lunarDay,
                                            isLeapMonth = isLeapMonth,
                                            isReminderEnabled = isReminderEnabled,
                                            reminderTime =
                                                    String.format(
                                                            "%02d:%02d",
                                                            reminderHour,
                                                            reminderMinute
                                                    ),
                                            reminderAdvanceDays = reminderAdvanceDays,
                                            repeatReminder = repeatReminder
                                    )

                            // 禁用保存按钮，防止重复点击
                            if (!isSaving) {
                                isSaving = true
                                coroutineScope.launch {
                                    try {
                                        if (isEditing) {
                                            viewModel.updateAnniversary(newAnniversary)
                                        } else {
                                            viewModel.addAnniversary(newAnniversary)
                                        }
                                        onSaveAnniversary(newAnniversary)
                                        // 添加短暂延迟确保数据库写入完成
                                        kotlinx.coroutines.delay(300)
                                        saveComplete = true
                                    } finally {
                                        isSaving = false
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = MaterialTheme.shapes.extraLarge,
                        colors =
                                ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                        elevation =
                                ButtonDefaults.buttonElevation(
                                        defaultElevation = 6.dp,
                                        pressedElevation = 2.dp
                                )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Save, null, Modifier.padding(end = 8.dp))
                        Text(
                                if (isSaving) "保存中..." else if (isEditing) "更新" else "保存",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // 对话框
        if (showDatePicker) {
            val datePickerState =
                    rememberDatePickerState(
                            initialSelectedDateMillis =
                                    date.atStartOfDay(ZoneId.systemDefault())
                                            .toInstant()
                                            .toEpochMilli()
                    )
            DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(
                                onClick = {
                                    datePickerState.selectedDateMillis?.let {
                                        date =
                                                Instant.ofEpochMilli(it)
                                                        .atZone(ZoneId.systemDefault())
                                                        .toLocalDate()
                                        monthlyDay = date.dayOfMonth
                                        weeklyDay = date.dayOfWeek.value
                                    }
                                    showDatePicker = false
                                }
                        ) { Text("确定") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) { Text("取消") }
                    }
            ) { DatePicker(state = datePickerState) }
        }

        if (showMonthDayPicker) {
            AlertDialog(
                    onDismissRequest = { showMonthDayPicker = false },
                    title = { Text("选择每月几号") },
                    text = {
                        Column(
                                modifier =
                                        Modifier.fillMaxWidth()
                                                .height(300.dp)
                                                .verticalScroll(rememberScrollState())
                        ) {
                            (1..31).forEach { day ->
                                Row(
                                        modifier =
                                                Modifier.fillMaxWidth()
                                                        .selectable(
                                                                selected = (day == monthlyDay),
                                                                onClick = { monthlyDay = day },
                                                                role = Role.RadioButton
                                                        )
                                                        .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = (day == monthlyDay), onClick = null)
                                    Text(
                                            "$day 日",
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showMonthDayPicker = false }) { Text("确定") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showMonthDayPicker = false }) { Text("取消") }
                    }
            )
        }

        if (showWeekDayPicker) {
            val weekDayNames = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
            AlertDialog(
                    onDismissRequest = { showWeekDayPicker = false },
                    title = { Text("选择星期") },
                    text = {
                        Column(modifier = Modifier.fillMaxWidth().selectableGroup()) {
                            weekDayNames.forEachIndexed { index, dayName ->
                                val day = index + 1
                                Row(
                                        modifier =
                                                Modifier.fillMaxWidth()
                                                        .selectable(
                                                                selected = (day == weeklyDay),
                                                                onClick = { weeklyDay = day },
                                                                role = Role.RadioButton
                                                        )
                                                        .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = (day == weeklyDay), onClick = null)
                                    Text(
                                            dayName,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showWeekDayPicker = false }) { Text("确定") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showWeekDayPicker = false }) { Text("取消") }
                    }
            )
        }

        if (showLunarMonthPicker) {
            AlertDialog(
                    onDismissRequest = { showLunarMonthPicker = false },
                    title = { Text("选择农历月份") },
                    text = {
                        Column(
                                modifier =
                                        Modifier.fillMaxWidth()
                                                .height(300.dp)
                                                .verticalScroll(rememberScrollState())
                        ) {
                            LunarUtils.getAllMonths().forEach { (month, name) ->
                                Row(
                                        modifier =
                                                Modifier.fillMaxWidth()
                                                        .selectable(
                                                                selected = (month == lunarMonth),
                                                                onClick = { lunarMonth = month },
                                                                role = Role.RadioButton
                                                        )
                                                        .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = (month == lunarMonth), onClick = null)
                                    Text(
                                            name,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showLunarMonthPicker = false }) { Text("确定") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showLunarMonthPicker = false }) { Text("取消") }
                    }
            )
        }

        if (showLunarDayPicker) {
            AlertDialog(
                    onDismissRequest = { showLunarDayPicker = false },
                    title = { Text("选择农历日期") },
                    text = {
                        Column(
                                modifier =
                                        Modifier.fillMaxWidth()
                                                .height(300.dp)
                                                .verticalScroll(rememberScrollState())
                        ) {
                            LunarUtils.getAllDays().forEach { (day, name) ->
                                Row(
                                        modifier =
                                                Modifier.fillMaxWidth()
                                                        .selectable(
                                                                selected = (day == lunarDay),
                                                                onClick = { lunarDay = day },
                                                                role = Role.RadioButton
                                                        )
                                                        .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = (day == lunarDay), onClick = null)
                                    Text(
                                            name,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showLunarDayPicker = false }) { Text("确定") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showLunarDayPicker = false }) { Text("取消") }
                    }
            )
        }

        if (showTimePicker) {
            val timePickerState =
                    rememberTimePickerState(
                            initialHour = reminderHour,
                            initialMinute = reminderMinute
                    )
            AlertDialog(
                    onDismissRequest = { showTimePicker = false },
                    title = { Text("选择提醒时间") },
                    text = { TimePicker(state = timePickerState) },
                    confirmButton = {
                        TextButton(
                                onClick = {
                                    reminderHour = timePickerState.hour
                                    reminderMinute = timePickerState.minute
                                    showTimePicker = false
                                }
                        ) { Text("确定") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showTimePicker = false }) { Text("取消") }
                    }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddAnniversaryScreenPreview() {
    DayMemoTheme { AddAnniversaryScreen(onNavigateBack = {}, onSaveAnniversary = {}) }
}
