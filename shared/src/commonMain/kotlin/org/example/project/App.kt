package org.example.project

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun App() {
    val mathPoints = remember { mutableStateListOf<Point>() }
    var xMin by remember { mutableStateOf(-10.0) }
    var xMax by remember { mutableStateOf(10.0) }
    var yMin by remember { mutableStateOf(-10.0) }
    var yMax by remember { mutableStateOf(10.0) }

    var rectangleCountStr by remember { mutableStateOf("30") }
    val rectangleCount = rectangleCountStr.toIntOrNull()?.coerceIn(1, 1000000) ?: 1

    var method by remember { mutableStateOf(RectMethod.NONE) }
    var useCoroutines by remember { mutableStateOf(false) }

    var computeTime by remember { mutableStateOf(0L) }
    var resultMain by remember { mutableStateOf(0.0) }

    var menuVisible by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    val sortedPoints = mathPoints.sortedBy { it.x }
    val polynomial = remember(sortedPoints) {
        if (sortedPoints.size >= 2) NewtonPolynomial(*sortedPoints.toTypedArray()) else null
    }

    val bounds = remember(polynomial, rectangleCount, xMin, xMax) {
        polynomial?.let { darbou(it, xMin, xMax, rectangleCount) } ?: emptyList<Bound>()
    }

    Box(modifier = Modifier.fillMaxSize()) {

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .onPointerEvent(eventType = PointerEventType.Press) {
                    val offset = it.changes.first().position
                    val converter = CoordinateConverter(
                        xMin = xMin, yMin = yMin, xMax = xMax, yMax = yMax,
                        width = size.width.toFloat(),
                        height = size.height.toFloat()
                    )
                    val cartesianPt = ScreenPoint(offset.x, offset.y).toCartesianPoint(converter)
                    mathPoints.add(Point(cartesianPt.x, cartesianPt.y))
                }
        ) {
            val sizeInfo = CoordinateConverter(
                xMin = xMin, yMin = yMin, xMax = xMax, yMax = yMax,
                width = size.width,
                height = size.height
            )

            for (p in mathPoints) {
                val screenP = CartesianPoint(p.x, p.y).toScreenPoint(sizeInfo)
                drawCircle(color = Color.Red, radius = 5f, center = Offset(screenP.x, screenP.y))
            }

            drawAxis(sizeInfo, this)

            when (method) {
                RectMethod.LEFT      -> if (rectangleCount < 1000) drawLeftRectangles(rectangleCount, xMin, xMax, polynomial, sizeInfo, this)
                RectMethod.RIGHT     -> if (rectangleCount < 1000) drawRightRectangles(rectangleCount, xMin, xMax, polynomial, sizeInfo, this)
                RectMethod.TRAPEZOID -> if (rectangleCount < 1000) drawTrapezoids(rectangleCount, xMin, xMax, polynomial, sizeInfo, this)
                RectMethod.LOWER     -> if (rectangleCount < 1000) drawDarboux(bounds, method, sizeInfo, this)
                RectMethod.UPPER     -> if (rectangleCount < 1000) drawDarboux(bounds, method, sizeInfo, this)
                RectMethod.NONE      -> Unit
            }

            if (polynomial != null) {
                for (i in 0 until this.size.width.toInt()) {
                    drawLine(
                        color = Color.Red,
                        start = functionScreenPoint(i, sizeInfo, polynomial),
                        end = functionScreenPoint(i + 1, sizeInfo, polynomial)
                    )
                }
            }
        }

        IconButton(
            onClick = { menuVisible = !menuVisible },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .background(Color.White.copy(alpha = 0.9f), MaterialTheme.shapes.small)
        ) {
            Text(if (menuVisible) "✕" else "☰", style = MaterialTheme.typography.titleLarge)
        }

        if (menuVisible) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 56.dp, top = 8.dp, end = 16.dp, bottom = 16.dp)
                    .width(300.dp)
                    .background(Color.White.copy(alpha = 0.95f), MaterialTheme.shapes.medium)
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Параметры", style = MaterialTheme.typography.titleMedium)

                // Количество прямоугольников
                Text("Количество прямоугольников (n)", fontSize = 13.sp)
                OutlinedTextField(
                    value = rectangleCountStr,
                    onValueChange = { newValue ->
                        if (newValue.all { it.isDigit() } || newValue.isEmpty()) {
                            rectangleCountStr = newValue
                        }
                    },
                    label = { Text("Введите n", fontSize = 12.sp) },
                    textStyle = TextStyle(fontSize = 14.sp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Используется: $rectangleCount", fontSize = 11.sp, color = Color.Gray)

                Text("Метод интегрирования", fontSize = 13.sp)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    RectMethod.entries.forEach { m ->
                        OutlinedButton(
                            onClick = { method = m },
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                if (method == m) "• ${m.label()}" else m.label(),
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Text("Границы области", fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = xMin.toString(),
                        onValueChange = { it.toDoubleOrNull()?.let { v -> xMin = v } },
                        label = { Text("xMin", fontSize = 10.sp) },
                        textStyle = TextStyle(fontSize = 12.sp),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = xMax.toString(),
                        onValueChange = { it.toDoubleOrNull()?.let { v -> xMax = v } },
                        label = { Text("xMax", fontSize = 10.sp) },
                        textStyle = TextStyle(fontSize = 12.sp),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = yMin.toString(),
                        onValueChange = { it.toDoubleOrNull()?.let { v -> yMin = v } },
                        label = { Text("yMin", fontSize = 10.sp) },
                        textStyle = TextStyle(fontSize = 12.sp),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = yMax.toString(),
                        onValueChange = { it.toDoubleOrNull()?.let { v -> yMax = v } },
                        label = { Text("yMax", fontSize = 10.sp) },
                        textStyle = TextStyle(fontSize = 12.sp),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = { mathPoints.clear() },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Очистить точки") }

                Button(
                    onClick = {
                        scope.launch {
                            val t0 = System.currentTimeMillis()
                            resultMain = if (useCoroutines)
                                calculateCoru(rectangleCount, xMin, xMax, method, polynomial)
                            else
                                calculateIntegral(rectangleCount, xMin, xMax, method, polynomial)
                            computeTime = System.currentTimeMillis() - t0
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Вычислить") }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = useCoroutines,
                        onCheckedChange = { useCoroutines = it }
                    )
                    Text("Использовать корутины", fontSize = 13.sp)
                }

                HorizontalDivider()

                Text("Интеграл: %.4f".format(resultMain), style = MaterialTheme.typography.titleMedium)
                Text("Время: $computeTime мс", fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}