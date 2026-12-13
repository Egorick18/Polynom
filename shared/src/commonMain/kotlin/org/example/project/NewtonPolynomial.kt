package org.example.project

class NewtonPolynomial(vararg nodes: Point) {
    private val xNodes = DoubleArray(nodes.size) { nodes[it].x }
    private val coefficients = DoubleArray(nodes.size)

    init {
        for (i in nodes.indices) {
            coefficients[i] = nodes[i].y
        }
        for (j in 1 until xNodes.size) {
            for (i in xNodes.size - 1 downTo j) {
                val denominator = xNodes[i] - xNodes[i - j]
                // Защита от деления на ноль, если две точки имеют одинаковый X
                coefficients[i] = if (denominator != 0.0) {
                    (coefficients[i] - coefficients[i - 1]) / denominator
                } else {
                    coefficients[i]
                }
            }
        }
    }

    fun calculate(x: Double): Double {
        var result = coefficients[xNodes.size - 1]
        for (i in xNodes.size - 2 downTo 0) {
            result = result * (x - xNodes[i]) + coefficients[i]
        }
        return result
    }
}