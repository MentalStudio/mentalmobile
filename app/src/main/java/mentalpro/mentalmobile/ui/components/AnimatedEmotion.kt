package mentalpro.mentalmobile.ui.components

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition

/**
 * Тип эмоции для определения анимации
 */
enum class EmotionType {
    NEUTRAL,    // Нейтрально
    HAPPY,      // Счастлив
    SAD,        // Грустно
    ANXIOUS,    // Тревожно
    ANGRY       // Злой
}

/**
 * Компонент анимированного эмодзи эмоции
 * Поддерживает как простые анимации через Compose, так и Lottie файлы
 */
@Composable
fun AnimatedEmotion(
    emotionType: EmotionType,
    emoji: String,
    modifier: Modifier = Modifier,
    size: Float = 28f,
    useLottie: Boolean = true
) {
    // Попытка загрузить Lottie файл, если включено
    if (useLottie) {
        val lottieFileName = when (emotionType) {
            EmotionType.NEUTRAL -> "neutral.json"
            EmotionType.HAPPY -> "happy.json"
            EmotionType.SAD -> "sad.json"
            EmotionType.ANXIOUS -> "anxious.json"
            EmotionType.ANGRY -> "angry.json"
        }
        
        // Пытаемся загрузить из assets/animations/
        val composition by rememberLottieComposition(
            spec = LottieCompositionSpec.Asset("animations/$lottieFileName")
        )
        
        // Если Lottie файл найден, используем его
        if (composition != null) {
            Box(
                modifier = modifier.size(size.dp),
                contentAlignment = Alignment.Center
            ) {
                LottieAnimation(
                    composition = composition,
                    iterations = Int.MAX_VALUE,
                    modifier = Modifier.size(size.dp)
                )
            }
            return
        }
    }
    
    // Fallback на анимированное эмодзи через Compose
    AnimatedEmoji(
        emoji = emoji,
        modifier = modifier,
        size = size,
        emotionType = emotionType
    )
}

/**
 * Анимированное эмодзи с использованием Compose анимаций
 */
@Composable
private fun AnimatedEmoji(
    emoji: String,
    modifier: Modifier = Modifier,
    size: Float = 28f,
    emotionType: EmotionType
) {
    // Анимация пульсации/масштабирования в зависимости от эмоции
    val infiniteTransition = rememberInfiniteTransition(label = "emoji_pulse")
    
    val scaleValue = when (emotionType) {
        EmotionType.HAPPY -> {
            val scale = infiniteTransition.animateFloat(
                initialValue = 0.95f,
                targetValue = 1.05f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1500, delayMillis = 0),
                    repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
                ),
                label = "happy_scale"
            )
            scale.value
        }
        EmotionType.SAD -> {
            val scale = infiniteTransition.animateFloat(
                initialValue = 1f,
                targetValue = 0.98f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 2000, delayMillis = 0),
                    repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
                ),
                label = "sad_scale"
            )
            scale.value
        }
        EmotionType.ANXIOUS -> {
            val scale = infiniteTransition.animateFloat(
                initialValue = 1f,
                targetValue = 1.03f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 800, delayMillis = 0),
                    repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
                ),
                label = "anxious_scale"
            )
            scale.value
        }
        EmotionType.ANGRY -> {
            val scale = infiniteTransition.animateFloat(
                initialValue = 1f,
                targetValue = 1.08f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 600, delayMillis = 0),
                    repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
                ),
                label = "angry_scale"
            )
            scale.value
        }
        EmotionType.NEUTRAL -> 1f
    }
    
    Box(
        modifier = modifier
            .size(size.dp)
            .scale(scaleValue),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = emoji,
            fontSize = size.sp,
            modifier = Modifier
        )
    }
}

/**
 * Вспомогательная функция для получения типа эмоции по строке
 */
fun getEmotionType(emotion: String): EmotionType {
    return when (emotion.lowercase()) {
        "нейтрально" -> EmotionType.NEUTRAL
        "счастлив" -> EmotionType.HAPPY
        "грустно" -> EmotionType.SAD
        "тревожно" -> EmotionType.ANXIOUS
        "злой" -> EmotionType.ANGRY
        else -> EmotionType.NEUTRAL
    }
}

