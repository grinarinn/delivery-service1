package model

/**
 * Статусы заказа.
 *
 * У каждого статуса есть русское название для вывода на экран.
 * Какие переходы разрешены — описано в функции [canMoveTo],
 * так вся логика "что за чем идёт" лежит в одном месте.
 *
 * Схема:
 * NEW -> CONFIRMED -> SHIPPED -> DELIVERED
 * из NEW и CONFIRMED можно перейти в CANCELLED
 */
enum class OrderStatus(val title: String) {
    NEW("Новый"),
    CONFIRMED("Подтверждён"),
    SHIPPED("Передан в доставку / готов к выдаче"),
    DELIVERED("Выполнен"),
    CANCELLED("Отменён");

    /** Можно ли из текущего статуса перейти в [next]. */
    fun canMoveTo(next: OrderStatus): Boolean = next in allowedNext()

    /** Список статусов, в которые можно перейти из текущего. */
    fun allowedNext(): List<OrderStatus> = when (this) {
        NEW -> listOf(CONFIRMED, CANCELLED)
        CONFIRMED -> listOf(SHIPPED, CANCELLED)
        SHIPPED -> listOf(DELIVERED)
        // из конечных статусов уже никуда
        DELIVERED, CANCELLED -> emptyList()
    }

    /** Заказ закрыт и больше не меняется. */
    fun isFinal(): Boolean = allowedNext().isEmpty()
}
