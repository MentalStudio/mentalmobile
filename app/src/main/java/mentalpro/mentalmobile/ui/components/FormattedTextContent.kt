package mentalpro.mentalmobile.ui.components

import android.text.Html
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Компонент для отображения HTML-форматированного текста
 */
@Composable
fun FormattedTextContent(
    htmlContent: String,
    modifier: Modifier = Modifier
) {
    val textColor = MaterialTheme.colorScheme.onSurface
    
    AndroidView(
        factory = { ctx ->
            TextView(ctx).apply {
                textSize = 16f
                setLineSpacing(8f, 1.0f)
                setPadding(0, 0, 0, 0)
            }
        },
        update = { textView ->
            val androidColor = android.graphics.Color.argb(
                (textColor.alpha * 255).toInt(),
                (textColor.red * 255).toInt(),
                (textColor.green * 255).toInt(),
                (textColor.blue * 255).toInt()
            )
            textView.setTextColor(androidColor)
            
            val formattedText = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                Html.fromHtml(htmlContent, Html.FROM_HTML_MODE_COMPACT)
            } else {
                @Suppress("DEPRECATION")
                Html.fromHtml(htmlContent)
            }
            textView.text = formattedText
        },
        modifier = modifier.fillMaxWidth()
    )
}





