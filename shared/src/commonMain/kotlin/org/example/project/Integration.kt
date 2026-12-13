package org.example.project

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlin.math.max
import kotlin.math.min // <-- Используем надежный min из kotlin.math

fun calculateIntegral(n: Int, xMin: Double, xMax: Double, method: RectMethod, poly: NewtonPolynomial?): Double {
    if (n <= 0 || poly == null) return 0.0
    val dx = (xMax - xMin) / n
    var sum = 0.0
    for (i in 0 until n) {
        val xLeft = xMin + i * dx
        val xRight = xLeft + dx
        val area = when (method) {
            RectMethod.LEFT -> poly.calculate(xLeft) * dx
            RectMethod.RIGHT -> poly.calculate(xRight) * dx
            RectMethod.TRAPEZOID -> (poly.calculate(xLeft) + poly.calculate(xRight)) / 2.0 * dx
            RectMethod.NONE -> 0.0
            RectMethod.LOWER, RectMethod.UPPER -> {
                var m = Double.POSITIVE_INFINITY
                var M = Double.NEGATIVE_INFINITY
                for (k in 0..20) {
                    val y = poly.calculate(xLeft + (xRight - xLeft) * k / 20.0)
                    if (y < m) m = y
                    if (y > M) M = y
                }
                if (method == RectMethod.LOWER) m * dx else M * dx
            }
        }
        sum += area
    }
    return sum
}

suspend fun calculateCoru(n: Int, xMin: Double, xMax: Double, method: RectMethod, poly: NewtonPolynomial?): Double {
    if (n <= 0 || poly == null) return 0.0
    val dx = (xMax - xMin) / n
    val parts = 8
    val perWorker = (n + parts - 1) / parts
    return coroutineScope {
        (0 until parts).map { w ->
            async(Dispatchers.Default) {
                val i0 = w * perWorker
                // ИСПРАВЛЕНО: используем min вместо minOf
                val i1 = min(n, i0 + perWorker)
                var localsum = 0.0
                for (j in i0 until i1) {
                    val xLeft = xMin + j * dx
                    val xRight = xLeft + dx
                    val area = when (method) {
                        RectMethod.LEFT -> poly.calculate(xLeft) * dx
                        RectMethod.RIGHT -> poly.calculate(xRight) * dx
                        RectMethod.TRAPEZOID -> (poly.calculate(xLeft) + poly.calculate(xRight)) / 2.0 * dx
                        RectMethod.NONE -> 0.0
                        RectMethod.LOWER, RectMethod.UPPER -> {
                            var m = Double.POSITIVE_INFINITY
                            var M = Double.NEGATIVE_INFINITY
                            for (k in 0..20) {
                                val y = poly.calculate(xLeft + (xRight - xLeft) * k / 20.0)
                                if (y < m) m = y
                                if (y > M) M = y
                            }
                            if (method == RectMethod.LOWER) m * dx else M * dx
                        }
                    }
                    localsum += area
                }
                localsum
            }
        }.awaitAll().sum()
    }
}

fun darbou(poly: NewtonPolynomial, xMin: Double, xMax: Double, n: Int, samples: Int = 20): List<Bound> {
    val dx = (xMax - xMin) / n
    val res = mutableListOf<Bound>()
    for (i in 0 until n) {
        val a = xMin + i * dx
        val b = a + dx
        var lower = Double.POSITIVE_INFINITY
        var upper = Double.NEGATIVE_INFINITY
        for (j in 0 until samples) {
            val x = a + (b - a) * j / samples
            val y = poly.calculate(x)
            lower = min(lower, y)
            upper = max(upper, y)
        }
        res.add(Bound(a, b, lower, upper))
    }
    return res
}