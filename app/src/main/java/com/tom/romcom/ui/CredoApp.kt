package com.tom.romcom.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.tom.romcom.R
import com.tom.romcom.data.readNotificationPermissionAsked
import com.tom.romcom.data.setNotificationPermissionAsked
import com.tom.romcom.ui.calendar.TimetableSetupScreen
import com.tom.romcom.ui.course.CourseSetupScreen
import com.tom.romcom.ui.semester.SemesterSetupScreen
import com.tom.romcom.ui.study.SessionEditScreen
import com.tom.romcom.ui.tasks.ExamEditScreen
import com.tom.romcom.ui.tasks.TaskEditScreen

@Composable
fun CredoApp(
    startTab: Tab = Tab.PROGRESS,
    tabRequest: Tab? = null,
    onTabRequestHandled: () -> Unit = {}
) {
    val backStack = rememberNavBackStack(MainAreaRoute)
    val context = LocalContext.current
    var showNotificationDialog by rememberSaveable { mutableStateOf(false) }
    val permissionLauncher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.RequestPermission()) { granted -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !readNotificationPermissionAsked(context)
        ) {
            showNotificationDialog = true
            setNotificationPermissionAsked(context)
        }
    }

    if (showNotificationDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationDialog = false },
            title = { Text(stringResource(R.string.notification_permission_title)) },
            text = { Text(stringResource(R.string.notification_permission_text)) },
            confirmButton = {
                TextButton(onClick = {
                    showNotificationDialog = false
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }) {
                    Text(stringResource(R.string.continue_label))
                }
            },
            dismissButton = {
                TextButton(onClick = { showNotificationDialog = false }
                ) {
                    Text(stringResource(R.string.not_now))
                }
            }
        )
    }

    NavDisplay(
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<MainAreaRoute> {
                MainArea(
                    onTaskClick = { id -> backStack.add(TaskEditRoute(id)) },
                    onAddTask = { backStack.add(TaskEditRoute()) },
                    onAddSemester = { backStack.add(SemesterSetupRoute) },
                    onAddCourse = { backStack.add(CourseSetupRoute()) },
                    onCourseClick = { id -> backStack.add(CourseSetupRoute(id)) },
                    onSessionClick = { id -> backStack.add(SessionEditRoute(id)) },
                    onAddSession = { backStack.add(SessionEditRoute()) },
                    onEditTimetable = { backStack.add(TimetableSetupRoute()) },
                    onExamClick = { id -> backStack.add(ExamEditRoute(id)) },
                    onImportTimetable = { backStack.add(TimetableSetupRoute(openPicker = true)) },
                    startTab = startTab,
                    tabRequest = tabRequest,
                    onTabRequestHandled = onTabRequestHandled
                )
            }
            entry<SemesterSetupRoute> {
                SemesterSetupScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onSaved = { backStack.removeLastOrNull() })
            }
            entry<TimetableSetupRoute> { route ->
                TimetableSetupScreen(
                    onBack = { backStack.removeLastOrNull() },
                    openPicker = route.openPicker
                )
            }
            entry<CourseSetupRoute> { route ->
                CourseSetupScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onSaved = { backStack.removeLastOrNull() },
                    onDeleted = { backStack.removeLastOrNull() },
                    courseId = route.courseId
                )
            }
            entry<SessionEditRoute> { route ->
                SessionEditScreen(
                    sessionId = route.sessionId,
                    onBack = { backStack.removeLastOrNull() },
                    onSaved = { backStack.removeLastOrNull() },
                    onDeleted = { backStack.removeLastOrNull() }
                )
            }
            entry<TaskEditRoute> { route ->
                TaskEditScreen(
                    taskId = route.taskId,
                    onBack = { backStack.removeLastOrNull() },
                    onSaved = { backStack.removeLastOrNull() },
                    onDeleted = { backStack.removeLastOrNull() }
                )
            }
            entry<ExamEditRoute> { route ->
                ExamEditScreen(
                    examId = route.examId,
                    onBack = { backStack.removeLastOrNull() },
                    onSaved = { backStack.removeLastOrNull() },
                    onDeleted = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}
