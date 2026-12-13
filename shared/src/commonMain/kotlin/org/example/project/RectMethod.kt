package org.example.project

enum class RectMethod {
    LEFT, RIGHT, TRAPEZOID, NONE, LOWER, UPPER;

    fun label(): String = when (this) {
        LEFT -> "Левые прямоуг."
        RIGHT -> "Правые прямоуг."
        TRAPEZOID -> "Трапеции"
        NONE -> "Ничего"
        LOWER -> "Нижние Дарбу"
        UPPER -> "Верхние Дарбу"
    }
}