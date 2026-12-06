package model

/**
 * Одна позиция в заказе: какой товар, сколько штук и почём.
 *
 * data class — Kotlin сам сделает для него toString, equals и copy.
 * Удобно для простых "контейнеров с данными".
 */
data class OrderItem(
    val title: String,
    val quantity: Int,
    val price: Double
) {
    init {
        require(title.isNotBlank()) { "Название товара не может быть пустым" }
        require(quantity > 0) { "Количество должно быть больше нуля" }
        require(price > 0) { "Цена должна быть больше нуля" }
    }

    /** Стоимость позиции целиком (цена * количество). */
    fun total(): Double = price * quantity

    override fun toString(): String =
        "$title x$quantity по %.2f руб. = %.2f руб.".format(price, total())
}
