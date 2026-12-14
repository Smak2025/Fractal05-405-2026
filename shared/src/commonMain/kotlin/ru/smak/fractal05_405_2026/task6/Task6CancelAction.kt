package ru.smak.fractal05_405_2026.application

import ru.smak.fractal05_405_2026.domain.Plane

class Task6CancelAction(
    private val capacity: Int = 150,
) {
    private val _history = ArrayDeque<Plane>()

    // История сохранённых состояний (последний элемент — самый свежий)
    val history: List<Plane> get() = _history

    // Сохраняет копию plane. При переполнении самое старое состояние отбрасывается
    fun save(plane: Plane) {
        if (_history.size >= capacity) _history.removeFirst()
        _history.addLast(plane.copy())
    }

    // Берёт последнее состояние и удаляет его из истории. При пустой истории возвращает null
    fun undo(): Plane? = _history.removeLastOrNull()
}