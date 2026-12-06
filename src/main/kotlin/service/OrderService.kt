package service

import delivery.DeliveryMethod
import delivery.ExpressDelivery
import delivery.Pickup
import delivery.StandardDelivery
import model.Client
import model.Courier
import model.Order
import model.OrderItem
import model.OrderStatus

/**
 * Сервис, который управляет заказами и курьерами.
 *
 * С консолью работает отдельный класс ConsoleMenu, а он уже вызывает методы сервиса.
 * Все данные хранятся в обычных списках, пока программа запущена.
 */
class OrderService {

    private val orders = mutableListOf<Order>()
    private val couriers = mutableListOf<Courier>()

    // счётчик для номеров заказов: 1, 2, 3...
    private var nextOrderId = 1

    /** Способы доставки, из которых можно выбирать. */
    val deliveryMethods: List<DeliveryMethod> = listOf(
        StandardDelivery(),
        ExpressDelivery(),
        Pickup()
    )

    fun addCourier(name: String, maxOrders: Int = 3): Courier {
        val courier = Courier(couriers.size + 1, name, maxOrders)
        couriers.add(courier)
        return courier
    }

    fun createOrder(client: Client, address: String, distanceKm: Double): Order {
        val order = Order(nextOrderId, client, address, distanceKm)
        // номер увеличиваем только после того, как заказ успешно создался
        nextOrderId++
        orders.add(order)
        return order
    }

    fun getAllOrders(): List<Order> = orders.toList()

    fun getAllCouriers(): List<Courier> = couriers.toList()

    fun findOrder(id: Int): Order =
        // find вернёт null, если не нашёл; ?: — "если null, то..."
        orders.find { it.id == id } ?: throw IllegalArgumentException("Заказ №$id не найден")

    fun findCourier(id: Int): Courier =
        couriers.find { it.id == id } ?: throw IllegalArgumentException("Курьер #$id не найден")

    fun addItem(orderId: Int, item: OrderItem) {
        findOrder(orderId).addItem(item)
    }

    fun chooseDelivery(orderId: Int, method: DeliveryMethod) {
        findOrder(orderId).chooseDelivery(method)
    }

    fun assignCourier(orderId: Int, courierId: Int) {
        val order = findOrder(orderId)
        val courier = findCourier(courierId)
        order.assignCourier(courier)
    }

    fun changeStatus(orderId: Int, newStatus: OrderStatus) {
        findOrder(orderId).changeStatus(newStatus)
    }
}
