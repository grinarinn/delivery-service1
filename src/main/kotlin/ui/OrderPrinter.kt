package ui

import model.Order

/**
 * Отвечает только за то, как заказ выглядит на экране
 * Если захочется поменять оформление — правим тут, логику не трогаем
 */
class OrderPrinter {

    /** Короткая строка для списка заказов */
    fun printShort(order: Order) {
        val method = order.deliveryMethod?.title ?: "доставка не выбрана"
        println(
            "№${order.id} | ${order.client.name} | ${order.status.title} | " +
                    "$method | итого ${money(order.totalCost())}"
        )
    }

    /** Подробная карточка заказа */
    fun printFull(order: Order) {
        println("---------- Заказ №${order.id} ----------")
        println("Клиент:   ${order.client}")
        println("Адрес:    ${order.address} (${order.distanceKm} км)")
        println("Статус:   ${order.status.title}")

        println("Товары:")
        if (order.items.isEmpty()) {
            println("  (пока пусто)")
        } else {
            // forEachIndexed даёт и номер, и сам элемент
            order.items.forEachIndexed { index, item -> println("  ${index + 1}. $item") }
        }
        println("Сумма товаров: ${money(order.itemsTotal())}")

        val method = order.deliveryMethod
        if (method == null) {
            println("Доставка: не выбрана")
        } else {
            println("Доставка: ${method.title}")
            println("  стоимость: ${money(order.deliveryCost() ?: 0.0)}")
            println("  срок: ${method.estimateTime(order.distanceKm)}")
            if (method.needsCourier) {
                println("  курьер: ${order.courier?.name ?: "не назначен"}")
            }
        }
        println("ИТОГО: ${money(order.totalCost())}")
        println("-----------------------------------")
    }

    private fun money(value: Double) = "%.2f руб.".format(value)
}
