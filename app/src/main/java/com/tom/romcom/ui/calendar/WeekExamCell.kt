package com.tom.romcom.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tom.romcom.data.ExamWithCourse
import com.tom.romcom.ui.formatMinuteOfDay
import com.tom.romcom.ui.theme.LightPink
import com.tom.romcom.ui.theme.SoftRed

@Composable
fun WeekExamCell(
    exam: ExamWithCourse,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .heightIn(min = 40.dp)
            .background(color = SoftRed.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
            .border(width = 1.dp, color = SoftRed.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = exam.courseName,
            style = MaterialTheme.typography.labelSmall.copy(hyphens = Hyphens.Auto),
            maxLines = 1,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis
        )
        val startTime = formatMinuteOfDay(exam.exam.startMinuteOfDay)
        if (exam.exam.startMinuteOfDay != null) {
            Text(
                text = startTime,
                style = MaterialTheme.typography.bodySmall,
                color = LightPink
            )
        }
    }
}
