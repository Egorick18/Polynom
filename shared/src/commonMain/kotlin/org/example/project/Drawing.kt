package org.example.project

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.abs
import kotlin.math.min

fun drawAxis(sizeInfo: CoordinateConverter, drawScope: DrawScope) {
    val origin = CartesianPoint(0.0, 0.0).toScreenPoint(sizeInfo)
    drawScope.drawLine(color = Color.Black, start = Offset(0f, origin.y), end = Offset(drawScope.size.width, origin.y))
    drawScope.drawLine(color = Color.Black, start = Offset(origin.x, 0f), end = Offset(origin.x, drawScope.size.height))
}

fun functionScreenPoint(p: Int, sizeInfo: CoordinateConverter, polynomial: NewtonPolynomial?): Offset {
    val spX = p.toFloat()
    val dpX = ScreenPoint(spX, 0f).toCartesianPoint(sizeInfo).x
    val dpY = polynomial?.calculate(dpX) ?: 0.0
    val spY = CartesianPoint(dpX, dpY).toScreenPoint(sizeInfo).y
    return Offset(spX, spY)
}

fun drawTrapezoids(n: Int, xMin: Double, xMax: Double, poly: NewtonPolynomial?, sizeInfo: CoordinateConverter, drawScope: DrawScope) {
    if (poly == null) return
    val dx = (xMax - xMin) / n
    for (i in 0 until n) {
        val xLeft = xMin + i * dx
        val xRight = xLeft + dx
        val bottomLeft = CartesianPoint(xLeft, 0.0).toScreenPoint(sizeInfo)
        val bottomRight = CartesianPoint(xRight, 0.0).toScreenPoint(sizeInfo)
        val topLeft = CartesianPoint(xLeft, poly.calculate(xLeft)).toScreenPoint(sizeInfo)
        val topRight = CartesianPoint(xRight, poly.calculate(xRight)).toScreenPoint(sizeInfo)
        val path = Path().apply {
            moveTo(bottomLeft.x, bottomLeft.y)
            lineTo(topLeft.x, topLeft.y)
            lineTo(topRight.x, topRight.y)
            lineTo(bottomRight.x, bottomRight.y)
            close()
        }
        drawScope.drawPath(path = path, color = Color.Blue, style = Stroke(width = 2f))
    }
}

fun drawRightRectangles(n: Int, xMin: Double, xMax: Double, poly: NewtonPolynomial?, sizeInfo: CoordinateConverter, drawScope: DrawScope) {
    if (poly == null) return
    val dx = (xMax - xMin) / n
    for (i in 0 until n) {
        val xLeft = xMin + i * dx
        val xRight = xLeft + dx
        val yRight = poly.calculate(xRight)
        val bottomLeft = CartesianPoint(xLeft, 0.0).toScreenPoint(sizeInfo)
        val bottomRight = CartesianPoint(xRight, 0.0).toScreenPoint(sizeInfo)
        val topLeft = CartesianPoint(xLeft, yRight).toScreenPoint(sizeInfo)
        drawScope.drawRect(
            topLeft = Offset(topLeft.x, topLeft.y),
            size = Size(width = bottomRight.x - bottomLeft.x, height = bottomRight.y - topLeft.y),
            color = Color.Green.copy(alpha = 0.5f)
        )
    }
}

fun drawLeftRectangles(n: Int, xMin: Double, xMax: Double, poly: NewtonPolynomial?, sizeInfo: CoordinateConverter, drawScope: DrawScope) {
    if (poly == null) return
    val dx = (xMax - xMin) / n
    for (i in 0 until n) {
        val xLeft = xMin + i * dx
        val xRight = xLeft + dx
        val yLeft = poly.calculate(xLeft)
        val bottomLeft = CartesianPoint(xLeft, 0.0).toScreenPoint(sizeInfo)
        val bottomRight = CartesianPoint(xRight, 0.0).toScreenPoint(sizeInfo)
        val topLeft = CartesianPoint(xLeft, yLeft).toScreenPoint(sizeInfo)
        drawScope.drawRect(
            topLeft = Offset(topLeft.x, topLeft.y),
            size = Size(width = bottomRight.x - bottomLeft.x, height = bottomRight.y - topLeft.y),
            color = Color.Green.copy(alpha = 0.5f)
        )
    }
}

private fun drawDarbouxRect(a: Double, b: Double, h: Double, sizeInfo: CoordinateConverter, drawScope: DrawScope, color: Color) {
    val bl = CartesianPoint(a, 0.0).toScreenPoint(sizeInfo)
    val tr = CartesianPoint(b, h).toScreenPoint(sizeInfo)
    drawScope.drawRect(
        topLeft = Offset(x = bl.x, y = min(bl.y, tr.y)),
        size = Size(width = tr.x - bl.x, height = abs(bl.y - tr.y)),
        color = color.copy(alpha = 0.35f)
    )
}

fun drawDarboux(bounds: List<Bound>, rectMethod: RectMethod, sizeInfo: CoordinateConverter, drawScope: DrawScope) {
    for ((a, b, lower, upper) in bounds) {
        val same = abs(upper - lower) < 1e-9
        when (rectMethod) {
            RectMethod.LOWER -> drawDarbouxRect(a, b, lower, sizeInfo, drawScope, Color.Blue)
            RectMethod.UPPER -> if (!same) drawDarbouxRect(a, b, upper, sizeInfo, drawScope, Color.Red)
            else -> Unit
        }
    }
}