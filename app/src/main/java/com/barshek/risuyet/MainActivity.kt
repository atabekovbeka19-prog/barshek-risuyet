package com.barshek.risuyet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.geometry.Offset

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DrawingApp() }
    }
}

@Composable
fun DrawingApp() {
    var color by remember { mutableStateOf(Color.Black) }
    var lines by remember { mutableStateOf(listOf<Pair<Path, Color>>()) }
    var currentPath by remember { mutableStateOf(Path()) }

    val colors = listOf(
        Color.Black, Color.Red, Color.Blue,
        Color.Green, Color.Yellow, Color.Magenta,
        Color.Cyan, Color(0xFFFF9800), Color.White
    )

    Column(
        Modifier.fillMaxSize().background(Color(0xFFF5F0FF))
            .padding(16.dp)
    ) {
        Text(
            "Баршек рисует 🎨",
            fontSize = 28.sp,
            color = Color(0xFF7657E8)
        )

        Text("Создавай свои шедевры!",
            modifier = Modifier.padding(vertical = 12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            colors.forEach { c ->
                Box(
                    Modifier.size(30.dp)
                        .background(c, CircleShape)
                        .clickable { color = c }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Canvas(
            Modifier.weight(1f).fillMaxWidth()
                .background(Color.White)
                .pointerInput(color) {
                    detectDragGestures(
                        onDragStart = { point ->
                            currentPath = Path().apply {
                                moveTo(point.x, point.y)
                            }
                        },
                        onDrag = { change, _ ->
                            currentPath.lineTo(
                                change.position.x,
                                change.position.y
                            )
                        },
                        onDragEnd = {
                            lines = lines + (currentPath to color)
                            currentPath = Path()
                        }
                    )
                }
        ) {
            lines.forEach { (path, c) ->
                drawPath(
                    path, c,
                    style = Stroke(
                        width = 9f,
                        cap = StrokeCap.Round
                    )
                )
            }

            drawPath(
                currentPath, color,
                style = Stroke(
                    width = 9f,
                    cap = StrokeCap.Round
                )
            )
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                lines = emptyList()
                currentPath = Path()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Очистить холст 🧹")
        }
    }
}
