package org.example.project

data class CartesianPoint(val x: Double, val y: Double) {
    fun toScreenPoint(cc: CoordinateConverter): ScreenPoint = cc.toScreenPoint(this)
}

data class ScreenPoint(val x: Float, val y: Float) {
    fun toCartesianPoint(cc: CoordinateConverter): CartesianPoint = cc.toCartesianPoint(this)
}

class CoordinateConverter(
    val xMin: Double, val yMin: Double,
    val xMax: Double, val yMax: Double,
    val width: Float, val height: Float
) {
    fun toScreenPoint(cp: CartesianPoint): ScreenPoint {
        val x = ((cp.x - xMin) / (xMax - xMin) * width).toFloat()
        val y = ((yMax - cp.y) / (yMax - yMin) * height).toFloat()
        return ScreenPoint(x, y)
    }

    fun toCartesianPoint(sp: ScreenPoint): CartesianPoint {
        val x = xMin + (sp.x / width) * (xMax - xMin)
        val y = yMax - (sp.y / height) * (yMax - yMin)
        return CartesianPoint(x, y)
    }
}