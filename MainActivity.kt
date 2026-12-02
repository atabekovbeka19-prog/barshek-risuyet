package com.barshek.risuyet

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas as NativeCanvas
import android.graphics.Paint as NativePaint
import android.graphics.Path as NativePath
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class StrokeLine(
    val points: List<Offset>,
    val color: Color,
    val width: Float
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DrawingApp() }
    }
}

@Composable
private fun DrawingApp() {
    val context = LocalContext.current
    val colors = listOf(
        Color(0xFF222222), Color(0xFFE84A5F), Color(0xFFFF9F1C),
        Color(0xFFFFD166), Color(0xFF06D6A0), Color(0xFF118AB2),
        Color(0xFF5E60CE), Color(0xFFC77DFF), Color(0xFFFF70A6),
        Color.White
    )
    var selectedColor by remember { mutableStateOf(colors.first()) }
    var brushSize by remember { mutableFloatStateOf(8f) }
    var eraser by remember { mutableStateOf(false) }
    var lines by remember { mutableStateOf(listOf<StrokeLine>()) }
    var currentPoints by remember { mutableStateOf(listOf<Offset>()) }
    var canvasSize by remember { mutableStateOf(androidx.compose.ui.geometry.Size.Zero) }

    MaterialTheme(colorScheme = lightColorScheme(
        primary = Color(0xFF7657E8),
        background = Color(0xFFF7F5FF),
        surface = Color.White
    )) {
        Column(
            Modifier.fillMaxSize().background(Color(0xFFF7F5FF)).padding(16.dp)
        ) {
            Text("Баршек рисует 🎨", fontSize = 27.sp, fontWeight = FontWeight.Bold,
                color = Color(0xFF33245E))
            Text("Твоя маленькая творческая мастерская", color = Color(0xFF77718A),
                fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp, bottom = 14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                FilterChip(selected = !eraser, onClick = { eraser = false }, label = { Text("🖌 Кисть") })
                FilterChip(selected = eraser, onClick = { eraser = true }, label = { Text("⌫ Ластик") })
                Spacer(Modifier.weight(1f))
                TextButton(onClick = {
                    lines = emptyList()
                    currentPoints = emptyList()
                }) { Text("Очистить") }
            }

            Card(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 10.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Canvas(
                    Modifier.fillMaxSize().padding(2.dp)
                        .pointerInput(eraser, selectedColor, brushSize) {
                            detectDragGestures(
                                onDragStart = { offset -> currentPoints = listOf(offset) },
                                onDrag = { change, _ ->
                                    currentPoints = currentPoints + change.position
                                },
                                onDragEnd = {
                                    if (currentPoints.isNotEmpty()) {
                                        lines = lines + StrokeLine(
                                            currentPoints,
                                            if (eraser) Color.White else selectedColor,
                                            if (eraser) brushSize * 2.8f else brushSize
                                        )
                                    }
                                    currentPoints = emptyList()
                                }
                            )
                        }
                ) {
                    canvasSize = size
                    (lines + if (currentPoints.isNotEmpty()) listOf(
                        StrokeLine(currentPoints, if (eraser) Color.White else selectedColor,
                            if (eraser) brushSize * 2.8f else brushSize)
                    ) else emptyList()).forEach { line ->
                        if (line.points.size == 1) {
                            drawCircle(line.color, line.width / 2, line.points.first())
                        } else {
                            val path = Path().apply {
                                moveTo(line.points.first().x, line.points.first().y)
                                line.points.drop(1).forEach { lineTo(it.x, it.y) }
                            }
                            drawPath(path, line.color, style = Stroke(
                                width = line.width, cap = StrokeCap.Round
                            ))
                        }
                    }
                }
            }

            Text("Цвета", fontWeight = FontWeight.SemiBold, color = Color(0xFF33245E))
            Row(
                Modifier.fillMaxWidth().padding(top = 9.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                colors.forEach { color ->
                    val chosen = selectedColor == color
                    androidx.compose.foundation.clickable
                    Box(
                        Modifier.size(if (chosen) 34.dp else 29.dp)
                            .background(color, CircleShape)
                            .then(if (chosen) Modifier.padding(2.dp) else Modifier)
                            .pointerInput(color) {
                                detectDragGestures(onDragStart = { selectedColor = color }) { _, _ -> }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (chosen) Canvas(Modifier.fillMaxSize()) {
                            drawCircle(Color(0xFF7657E8), style = Stroke(2.dp.toPx()))
                        }
                    }
                }
            }

            Text("Толщина кисти", fontWeight = FontWeight.SemiBold,
                color = Color(0xFF33245E))
            Slider(value = brushSize, onValueChange = { brushSize = it },
                valueRange = 3f..28f, modifier = Modifier.padding(bottom = 4.dp))

            Button(
                onClick = {
                    val width = canvasSize.width.toInt().coerceAtLeast(1)
                    val height = canvasSize.height.toInt().coerceAtLeast(1)
                    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                    val nativeCanvas = NativeCanvas(bitmap)
                    nativeCanvas.drawColor(android.graphics.Color.WHITE)
                    lines.forEach { line ->
                        val path = NativePath()
                        line.points.forEachIndexed { index, point ->
                            if (index == 0) path.moveTo(point.x, point.y)
                            else path.lineTo(point.x, point.y)
                        }
                        val paint = NativePaint().apply {
                            color = line.color.toArgbInt()
                            strokeWidth = line.width
                            style = NativePaint.Style.STROKE
                            strokeCap = NativePaint.Cap.ROUND
                            strokeJoin = NativePaint.Join.ROUND
                            isAntiAlias = true
                        }
                        if (line.points.size == 1) {
                            nativeCanvas.drawCircle(line.points[0].x, line.points[0].y,
                                line.width / 2, paint.apply { style = NativePaint.Style.FILL })
                        } else nativeCanvas.drawPath(path, paint)
                    }
                    val filename = "Barshek_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.png"
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                        if (Build.VERSION.SDK_INT >= 29) {
                            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/BarshekRisuyet")
                            put(MediaStore.Images.Media.IS_PENDING, 1)
                        }
                    }
                    val uri = context.contentResolver.insert(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values
                    )
                    if (uri != null) {
                        context.contentResolver.openOutputStream(uri)?.use {
                            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
                        }
                        if (Build.VERSION.SDK_INT >= 29) {
                            values.clear()
                            values.put(MediaStore.Images.Media.IS_PENDING, 0)
                            context.contentResolver.update(uri, values, null, null)
                        }
                        Toast.makeText(context, "Рисунок сохранён в галерею!", Toast.LENGTH_SHORT).show()
                    } else Toast.makeText(context, "Не удалось сохранить рисунок", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("💾  Сохранить рисунок", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun Color.toArgbInt(): Int =
    android.graphics.Color.argb(
        (alpha * 255).toInt(), (red * 255).toInt(),
        (green * 255).toInt(), (blue * 255).toInt()
    )
