package app.atlas.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlin.math.*

val palette
    @Composable get() = MaterialTheme.colorScheme
val round = RoundedCornerShape(20.dp)

@Composable
fun Glyph(type: String, desc: String, tint: Color = palette.onSurface) {
    Canvas(Modifier.size(22.dp).semantics { contentDescription = desc }) {
        val u = size.width / 24
        fun line(x: Int, y: Int, b: Int, c: Int) =
            drawLine(tint, Offset(x * u, y * u), Offset(b * u, c * u), 1.9f * u, StrokeCap.Round)
        when (type) {
            "search" -> {
                drawCircle(tint, 7 * u, Offset(10 * u, 10 * u), style = Stroke(2 * u))
                line(15, 15, 21, 21)
            }
            "reload" -> {
                drawArc(
                    tint,
                    -58f,
                    300f,
                    false,
                    Offset(3 * u, 3 * u),
                    size * 0.75f,
                    style = Stroke(2 * u, cap = StrokeCap.Round),
                )
                line(10, 1, 16, 4)
                line(16, 4, 12, 8)
            }
            "filter" ->
                for ((y, x) in listOf(6 to 8, 17 to 16)) {
                    line(2, y, x - 3, y)
                    line(x + 3, y, 22, y)
                    drawCircle(tint, 2.8f * u, Offset(x * u, y * u), style = Stroke(1.9f * u))
                }
            "close" -> {
                line(5, 5, 19, 19)
                line(19, 5, 5, 19)
            }
            "logo" ->
                for ((x, y) in listOf(5 to 9, 12 to 3, 19 to 12)) drawLine(
                    tint,
                    Offset(x * u, y * u),
                    Offset(x * u, 20 * u),
                    4 * u,
                    StrokeCap.Round,
                )
            else -> {
                val p = Path()
                repeat(10) { i ->
                    val a = i * PI / 5 - PI / 2
                    val r = (if (i % 2 == 0) 10 else 5) * u
                    val x = center.x + cos(a).toFloat() * r
                    val y = center.y + sin(a).toFloat() * r
                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                p.close()
                drawPath(
                    p,
                    tint,
                    style = if (type == "fav") Fill else Stroke(1.7f * u, join = StrokeJoin.Round),
                )
            }
        }
    }
}

@Composable
fun Chip(text: String, on: Boolean, action: () -> Unit) {
    Surface(
        onClick = action,
        shape = CircleShape,
        color = if (on) palette.primary else palette.surfaceVariant,
        contentColor = if (on) palette.onPrimary else palette.onSurface,
    ) {
        Text(
            text,
            Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
fun Heading(text: String) =
    Text(text, fontSize = 22.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold)

@Composable
fun Hint(text: String) =
    Text(text, fontSize = 14.sp, lineHeight = 20.sp, color = palette.onSurfaceVariant)
