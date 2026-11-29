package com.tom.romcom.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults.itemShape
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tom.romcom.R
import com.tom.romcom.ui.CredoTopBar
import com.tom.romcom.ui.formatDayHeader
import com.tom.romcom.ui.formatMinuteOfDay
import com.tom.romcom.ui.formatShortDate
import com.tom.romcom.ui.tasks.TaskRow
import com.tom.romcom.ui.theme.NearBlack
import com.tom.romcom.ui.theme.SoftRed
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CalendarScreen(
    onEditTimetable: () -> Unit,
    onImportTimetable: () -> Unit,
    onTaskClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CalendarViewModel = viewModel()
) {
    val lectures by viewModel.lectures.collectAsState(initial = emptyList())
    val selectedDay by viewModel.selectedDay.collectAsState()
    val selectedView by viewModel.selectedView.collectAsState()
    val today = LocalDate.now().toEpochDay()
    val currentMinuteOfDay = LocalTime.now().hour * 60 + LocalTime.now().minute
    val slots by viewModel.slots.collectAsState(initial = null)
    val weekLectures by viewModel.weekLectures.collectAsState(initial = emptyList())
    val openDeadlineDays by viewModel.openDeadlineDays.collectAsState(initial = emptySet())
    val completedDeadlineDays by viewModel.completedDeadlineDays.collectAsState(initial = emptySet())
    val openExerciseCountByDay by viewModel.openExerciseCountByDay.collectAsState(initial = emptyMap())
    val examDays by viewModel.examDays.collectAsState(initial = emptySet())
    val examsForDay by viewModel.examsForDay.collectAsState(initial = emptyList())
    val examsForWeek by viewModel.examsForWeek.collectAsState(initial = emptyList())
    val tasksForDay by viewModel.tasksForDay.collectAsState(initial = emptyList())

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CredoTopBar(
                title = stringResource(R.string.calendar),
                onEdit = onEditTimetable,
                editDescription = stringResource(R.string.edit_timetable)
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            val currentSlots = slots
            when {
                (currentSlots == null) -> {}

                (currentSlots.isEmpty()) -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(
                            16.dp,
                            Alignment.CenterVertically
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.no_timetable),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = onImportTimetable) {
                            Text(stringResource(R.string.import_timetable))
                        }
                    }
                }

                currentSlots.none { it.attending } -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(
                            16.dp,
                            Alignment.CenterVertically
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.no_lectures_chosen),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = onEditTimetable) {
                            Text(stringResource(R.string.edit_timetable))
                        }
                    }
                }

                else -> {
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        CalendarView.entries.forEachIndexed { index, view ->
                            SegmentedButton(
                                selected = view == selectedView,
                                onClick = { viewModel.selectView(view) },
                                shape = itemShape(index = index, count = CalendarView.entries.size),
                                icon = {}
                            ) {
                                Text(viewLabel(view))
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { viewModel.previous() }) {
                            Icon(
                                painterResource(R.drawable.ic_chevron_left),
                                contentDescription = stringResource(R.string.previous_day)
                            )
                        }
                        Text(
                            text = headerLabel(selectedView, selectedDay, today),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .clickable(onClick = { viewModel.goToToday() })
                                .weight(1f)
                        )
                        IconButton(onClick = { viewModel.next() }) {
                            Icon(
                                painterResource(R.drawable.ic_chevron_right),
                                contentDescription = stringResource(R.string.next_day)
                            )
                        }
                    }
                    when (selectedView) {
                        CalendarView.DAY -> {
                            if (lectures.isEmpty() && examsForDay.isEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = stringResource(R.string.no_lectures),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                ) {
                                    items(examsForDay) { exam ->
                                        ExamRow(
                                            exam = exam,
                                            modifier = Modifier
                                                .padding(horizontal = 16.dp)
                                                .padding(bottom = 4.dp)
                                        )
                                    }
                                    items(lectures) { lecture ->
                                        LectureRow(
                                            lecture = lecture,
                                            isPast = (selectedDay == today && currentMinuteOfDay > lecture.endMinute) || selectedDay < today
                                        )
                                    }
                                }
                            }
                        }

                        CalendarView.WEEK -> {
                            val gridStartWeek = weekStart(selectedDay)
                            val hasWeekend =
                                weekLectures.any { it.epochDay >= gridStartWeek + 5 } ||
                                        examsForWeek.any { it.exam.epochDay >= gridStartWeek + 5 }
                            val daysListWeek =
                                (if (hasWeekend) 0..6 else 0..4).map { gridStartWeek + it }
                            val startTimesSorted =
                                weekLectures.map { it.startMinute }.distinct().sorted()
                            val timeColumnWidth = 38.dp

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Spacer(Modifier.width(timeColumnWidth))
                                    daysListWeek.forEach { day ->
                                        val date = LocalDate.ofEpochDay(day)
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .background(
                                                    color = if (day != today) Color.Transparent else MaterialTheme.colorScheme.secondaryContainer,
                                                    RoundedCornerShape(10.dp)
                                                )
                                                .padding(vertical = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = date.dayOfWeek.getDisplayName(
                                                    TextStyle.SHORT,
                                                    Locale.getDefault()
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (day == today) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(26.dp)
                                                    .background(
                                                        color = when {
                                                            day in examDays -> SoftRed
                                                            else -> Color.Transparent
                                                        },
                                                        shape = CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = date.dayOfMonth.toString(),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = when (day) {
                                                        in examDays -> NearBlack
                                                        today -> MaterialTheme.colorScheme.onSecondaryContainer
                                                        else -> MaterialTheme.colorScheme.onSurface
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                                if (examsForWeek.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth(),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Spacer(Modifier.width(timeColumnWidth))
                                        daysListWeek.forEach { day ->
                                            val dayExams =
                                                examsForWeek.filter { it.exam.epochDay == day }
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(2.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                dayExams.forEach { exam ->
                                                    WeekExamCell(
                                                        exam = exam,
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                val rowsEnd = startTimesSorted.associateWith { start ->
                                    weekLectures.filter { it.startMinute == start }
                                        .maxOf { it.endMinute }
                                }
                                if (weekLectures.isEmpty()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = stringResource(R.string.no_lectures_this_week),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else {
                                    LazyColumn(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                    ) {
                                        startTimesSorted.forEachIndexed { index, start ->
                                            val endOfRow = rowsEnd[start] ?: start
                                            item {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(96.dp)
                                                        .padding(top = 4.dp)
                                                ) {
                                                    Column(
                                                        modifier = Modifier
                                                            .width(timeColumnWidth)
                                                            .padding(top = 6.dp)
                                                    ) {
                                                        Text(
                                                            text = formatMinuteOfDay(start),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.width(
                                                                timeColumnWidth
                                                            )
                                                        )
                                                        Text(
                                                            text = formatMinuteOfDay(endOfRow),
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontSize = 10.sp
                                                            ),
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.width(
                                                                timeColumnWidth
                                                            )
                                                        )
                                                    }

                                                    daysListWeek.forEach { day ->
                                                        val lecture =
                                                            weekLectures.firstOrNull { it.epochDay == day && it.startMinute == start }
                                                        WeekDayCell(
                                                            lecture = lecture,
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .fillMaxHeight()
                                                                .padding(2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            if (index < startTimesSorted.lastIndex) {
                                                val nextStart = startTimesSorted[index + 1]
                                                if (nextStart - endOfRow >= 45) {
                                                    item {
                                                        Row(
                                                            modifier = Modifier
                                                                .padding(top = 4.dp)
                                                                .height(34.dp)
                                                                .fillMaxWidth(),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Column(
                                                                modifier = Modifier
                                                                    .width(timeColumnWidth)
                                                            ) {
                                                                Text(
                                                                    text = formatMinuteOfDay(
                                                                        endOfRow
                                                                    ),
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                    modifier = Modifier.width(
                                                                        timeColumnWidth
                                                                    )
                                                                )
                                                                Text(
                                                                    text = formatMinuteOfDay(
                                                                        nextStart
                                                                    ),
                                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                                        fontSize = 10.sp
                                                                    ),
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                    modifier = Modifier.width(
                                                                        timeColumnWidth
                                                                    )
                                                                )
                                                            }
                                                            Box(
                                                                modifier = Modifier
                                                                    .weight(1f)
                                                                    .fillMaxHeight()
                                                                    .padding(horizontal = 2.dp)
                                                                    .background(
                                                                        MaterialTheme.colorScheme.tertiary.copy(
                                                                            alpha = 0.15f
                                                                        ),
                                                                        RoundedCornerShape(8.dp)
                                                                    ),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Text(
                                                                    text = if (endOfRow <= 12 * 60 && nextStart >= 13 * 60) stringResource(
                                                                        R.string.lunch
                                                                    ) else stringResource(R.string.break_time),
                                                                    color = MaterialTheme.colorScheme.tertiary,
                                                                    style = MaterialTheme.typography.labelSmall
                                                                )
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

                        CalendarView.MONTH -> {
                            val gridStart = monthGridStart(selectedDay)
                            val daysList = (0..41).map { gridStart + it }
                            val weeks = daysList.chunked(7)
                            val shownMonth = YearMonth.from(LocalDate.ofEpochDay(selectedDay))

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp)
                            )
                            {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                ) {
                                    DayOfWeek.entries.forEach { weekday ->
                                        Text(
                                            text = weekday.getDisplayName(
                                                TextStyle.SHORT,
                                                Locale.getDefault()
                                            ),
                                            textAlign = TextAlign.Center,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                weeks.forEach { week ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                    ) {
                                        week.forEach { day ->
                                            val isInShownMonth =
                                                YearMonth.from(LocalDate.ofEpochDay(day)) == shownMonth

                                            MonthDayCell(
                                                day = day,
                                                isToday = day == today,
                                                isSelected = day == selectedDay,
                                                isPast = day < today,
                                                isInShownMonth = isInShownMonth,
                                                hasExam = day in examDays,
                                                hasOpenProjectOrLabDeadline = day in openDeadlineDays,
                                                hasCompletedProjectOrLabDeadline = day in completedDeadlineDays,
                                                openExercisesCount = openExerciseCountByDay[day]
                                                    ?: 0,
                                                onClick = { viewModel.selectDay(day) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                            val date = formatDayHeader(selectedDay)
                            val label = dayLabel(selectedDay, today)
                            Text(
                                text = if (date != label) "$date  ·  $label" else date,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedDay == today) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                            if (examsForDay.isEmpty() && tasksForDay.isEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = stringResource(R.string.no_tasks_or_exams),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                ) {
                                    items(examsForDay) { exam ->
                                        ExamRow(
                                            exam = exam,
                                            modifier = Modifier
                                                .padding(horizontal = 8.dp)
                                                .padding(bottom = 4.dp)
                                        )
                                    }

                                    items(tasksForDay) { taskWithCourse ->
                                        TaskRow(
                                            taskWithCourse = taskWithCourse,
                                            onClick = { onTaskClick(taskWithCourse.task.id) },
                                            onCheckedChange = { checked ->
                                                viewModel.setCompleted(taskWithCourse.task, checked)
                                            }
                                        )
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

@Composable
fun dayLabel(day: Long, today: Long): String =
    when (day) {
        today -> stringResource(R.string.today)
        today + 1 -> stringResource(R.string.tomorrow)
        today - 1 -> stringResource(R.string.yesterday)
        else -> formatDayHeader(day)
    }

@Composable
fun headerLabel(
    view: CalendarView,
    selectedDay: Long,
    today: Long
): String {
    val formatter = DateTimeFormatter.ofPattern("LLLL yyyy", Locale.getDefault())
    val date = LocalDate.ofEpochDay(selectedDay)
    return when (view) {
        CalendarView.DAY -> dayLabel(selectedDay, today)
        CalendarView.WEEK -> "${formatShortDate(weekStart(selectedDay))} – ${
            formatShortDate(
                weekStart(selectedDay) + 6
            )
        }"

        CalendarView.MONTH -> date.format(formatter)
    }
}
