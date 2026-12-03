package com.tom.romcom.widget

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.components.CircleIconButton
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.tom.romcom.MainActivity
import com.tom.romcom.R
import com.tom.romcom.START_TAB_EXTRA
import com.tom.romcom.data.CredoDatabase
import com.tom.romcom.data.StudySession
import com.tom.romcom.notifications.BREAK_FIRST_MINUTES
import com.tom.romcom.notifications.cancelBreakReminder
import com.tom.romcom.notifications.scheduleBreakReminder
import com.tom.romcom.ui.Tab
import com.tom.romcom.ui.formatTime
import kotlinx.coroutines.flow.first

class StudySessionWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Exact
    override suspend fun provideGlance(context: Context, id: GlanceId) {

        val db = CredoDatabase.getDatabase(context)
        val semesterDao = db.semesterDao()
        val courseDao = db.courseDao()
        val studySessionDao = db.studySessionDao()

        val semester = semesterDao.getCurrentSemesterOnce() ?: provideContent {
            GlanceTheme {
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(GlanceTheme.colors.widgetBackground)
                        .clickable(onClick = actionStartActivity<MainActivity>()),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = context.getString(R.string.add_semester_widget),
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurface,
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }
        }
        val courses = courseDao.getCoursesForSemester(semester.id).first()
        provideContent {
            val runningSession by studySessionDao.getRunningSession().collectAsState(initial = null)
            GlanceTheme {
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(GlanceTheme.colors.widgetBackground)
                        .padding(16.dp)
                        .clickable(actionStartActivity<MainActivity>(parameters = actionParametersOf(StartTabKey to Tab.STUDY.name)))
                ) {
                    Column(
                        modifier = GlanceModifier
                            .fillMaxSize()
                    ) {
                        Row(
                            modifier = GlanceModifier
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = context.getString(R.string.app_name),
                                style = TextStyle(
                                    color = GlanceTheme.colors.onSurface,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = GlanceModifier.defaultWeight()
                            )
                            Text(
                                text = context.getString(R.string.study_session),
                                style = TextStyle(
                                    color = GlanceTheme.colors.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                )
                            )
                        }
                        if (courses.isEmpty()) {
                            Box(
                                modifier = GlanceModifier
                                    .fillMaxWidth()
                                    .defaultWeight(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = context.getString(R.string.add_course_first),
                                    style = TextStyle(
                                        color = GlanceTheme.colors.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = GlanceModifier
                                    .padding(top = 8.dp)
                                    .defaultWeight()
                            ) {
                                items(courses, itemId = { it.id.toLong() }) { course ->

                                    val isRunning = runningSession?.courseId == course.id
                                    val isOtherRunning = runningSession != null && !isRunning
                                    val icon = if (isRunning) ImageProvider(R.drawable.ic_stop) else ImageProvider(R.drawable.ic_play)
                                    val contentDescription = if (isRunning) context.getString(R.string.stop) else context.getString(R.string.start)
                                    val onClick = if (isRunning) actionRunCallback<StopSessionCallback>()
                                    else actionRunCallback<StartSessionCallback>(
                                        parameters = actionParametersOf(CourseIdKey to course.id)
                                    )
                                    val backgroundColor = when {
                                        isRunning -> GlanceTheme.colors.primary
                                        isOtherRunning -> GlanceTheme.colors.widgetBackground
                                        else -> GlanceTheme.colors.background
                                    }
                                    val enabled = !isOtherRunning
                                    val contentColor = when {
                                        isRunning -> GlanceTheme.colors.onPrimary
                                        isOtherRunning -> GlanceTheme.colors.outline
                                        else -> GlanceTheme.colors.onSurface
                                    }

                                    Row(
                                        modifier = GlanceModifier
                                            .fillMaxWidth()
                                            .padding(
                                                start = 8.dp,
                                                top = 4.dp,
                                                end = 4.dp,
                                                bottom = 4.dp
                                            )
                                            .background(
                                                if (isRunning) Color(course.color).copy(
                                                    alpha = 0.18f
                                                ) else Color.Transparent
                                            )
                                            .cornerRadius(12.dp)
                                            .clickable(onClick = actionStartActivity<MainActivity>(
                                                parameters = actionParametersOf(StartTabKey to Tab.STUDY.name)
                                            )),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = GlanceModifier
                                                .width(4.dp)
                                                .height(32.dp)
                                                .cornerRadius(2.dp)
                                                .background(Color(course.color))
                                        ) { }
                                        Column(
                                            modifier = GlanceModifier.defaultWeight()
                                                .padding(start = 12.dp)
                                        ) {
                                            Text(
                                                text = course.name,
                                                style = TextStyle(
                                                    color = GlanceTheme.colors.onSurface,
                                                    fontWeight = FontWeight.Medium
                                                ),
                                                maxLines = 1
                                            )
                                            if (isRunning) {
                                                Text(
                                                    text = context.getString(R.string.since,
                                                        formatTime(runningSession?.startTime ?: return@Column)
                                                    ),
                                                    style = TextStyle(
                                                        color = GlanceTheme.colors.onSurfaceVariant,
                                                        fontSize = 12.sp
                                                    )
                                                )
                                            }
                                        }
                                        CircleIconButton(
                                            imageProvider = icon,
                                            contentDescription = contentDescription,
                                            onClick = onClick,
                                            enabled = enabled,
                                            backgroundColor = backgroundColor,
                                            contentColor = contentColor,
                                            modifier = GlanceModifier.size(48.dp)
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

class StudySessionWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StudySessionWidget()
}

val CourseIdKey = ActionParameters.Key<Int>("courseIdKey")
val StartTabKey = ActionParameters.Key<String>(START_TAB_EXTRA)

class StartSessionCallback : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val courseId = parameters[CourseIdKey] ?: return
        val studySessionDao = CredoDatabase.getDatabase(context).studySessionDao()
        studySessionDao.startIfNoneRunning(
            session = StudySession(
                courseId = courseId,
                startTime = System.currentTimeMillis()
            )
        )
        val running = studySessionDao.getRunningSessionNow()
        if (running != null) {
            scheduleBreakReminder(
                context,
                running.startTime + BREAK_FIRST_MINUTES * 1000 * 60,
                BREAK_FIRST_MINUTES)
        }
        updateAllWidgets(context)
    }
}

class StopSessionCallback : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val studySessionDao = CredoDatabase.getDatabase(context).studySessionDao()
        val running = studySessionDao.getRunningSessionNow()
        if (running != null) {
            studySessionDao.update(
                running.copy(endTime = System.currentTimeMillis())
            )
        }
        cancelBreakReminder(context)
        updateAllWidgets(context)
    }
}

