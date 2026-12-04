package com.tom.romcom.ui.progress

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tom.romcom.ui.theme.Purple40
import kotlinx.coroutines.delay
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds

data class BirthdayDrop(
    val emoji: String,
    val xFraction: Float,
    val size: Int,
    val duration: Int,
    val delay: Int
)

@Composable
fun EmojiRain(modifier: Modifier = Modifier) {

    val emojis = listOf("🎉", "🎊", "🎂", "🎁", "🥳", "✨", "💜", "❤️", "💕")
    val drops = remember {
        List(88) {
            BirthdayDrop(
                emoji = emojis.random(),
                xFraction = Random.nextFloat(),
                size = Random.nextInt(24, 44),
                duration = Random.nextInt(4000, 16000),
                delay = Random.nextInt(0, 12000)
            )
        }
    }
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        drops.forEach { drop ->
            FallingEmoji(
                drop = drop,
                maxWidth = maxWidth,
                maxHeight = maxHeight
            )
        }
        BirthdayMessage(Modifier.align(Alignment.Center))
    }
}

@Composable
fun FallingEmoji(
    drop: BirthdayDrop,
    maxWidth: Dp,
    maxHeight: Dp
) {
    val fallProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        fallProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = drop.duration,
                delayMillis = drop.delay,
                easing = LinearEasing
            )
        )
    }
    Text(
        text = drop.emoji,
        fontSize = drop.size.sp,
        modifier = Modifier.offset(
            x = (maxWidth - 40.dp) * drop.xFraction,
            y = (-100).dp + (maxHeight + 100.dp) * fallProgress.value
        )
    )
}

@Composable
fun BirthdayMessage(
    modifier: Modifier = Modifier
) {
    val messageAlpha = remember { Animatable(0f) }
    Box(
        modifier = modifier
            .alpha(messageAlpha.value)
            .padding(horizontal = 24.dp)
            .background(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Text(
            text = "Happy Birthday amore 💜 " +
                    "Ich wünsche dir für dis nechste Lebensjahr ganz viel Gsundheit, Glück, Lebensfreud, und natürlich unendlich Knuddels vom Benji. " +
                    "Danke dass es dich git und dass ich mit dir das Lebe derf erlebe. " +
                    "Blieb so wie du bisch my love. Alles Gueti 💜",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
    LaunchedEffect(Unit) {
        delay(12000.milliseconds)
        messageAlpha.animateTo(1f, tween(1500))
        delay(60000.milliseconds)
        messageAlpha.animateTo(0f, tween(1500))
    }
}
