package model

import delivery.DeliveryMethod

/**
 * Заказ — главная сущность программы.
 *
 * Заказ "содержит" клиента, список позиций и способ доставки (композиция).
 * Все поля, которые могут меняться, закрыты на запись снаружи (private set),
 * поэтому поменять их можно только через методы ниже — а методы проверяют,
 * можно ли вообще это сделать в текущем статусе.
 */
class Order(
    val id: Int,
    val client: Client,
    address: String,
    val distanceKm: Double
) {
    val address: String = address.trim()

    // Внутри храню изменяемый список, а наружу отдаю только для чтения.
    private val _items = mutableListOf<OrderItem>()
    val items: List<OrderItem>
        get() = _items.toList()

    // "?" значит, что значение может быть null (пока не выбрано)
    var deliveryMethod: DeliveryMethod? = null
        private set

    var courier: Courier? = null
        private set

    var status: OrderStatus = OrderStatus.NEW
        private set

    init {
        require(this.address.isNotEmpty()) { "Адрес доставки не может быть пустым" }
        require(distanceKm >= 0) { "Расстояние не может быть отрицательным" }
    }

    /** Добавить позицию. Можно только пока заказ новый. */
    fun addItem(item: OrderItem) {
        check(status == OrderStatus.NEW) {
            "Добавлять товары можно только в новый заказ (сейчас: ${status.title})"
        }
        _items.add(item)
    }

    /**
     * Выбрать (или поменять) способ доставки.
     * После передачи в доставку менять уже поздно.
     */
    fun chooseDelivery(method: DeliveryMethod) {
        check(status == OrderStatus.NEW || status == OrderStatus.CONFIRMED) {
            "Способ доставки уже нельзя поменять (статус: ${status.title})"
        }
        deliveryMethod = method
        // если перешли, например, на самовывоз — курьер больше не нужен
        if (!method.needsCourier) {
            removeCourier()
        }
    }

    /** Назначить курьера. Проверяем, что он вообще нужен и что он свободен. */
    fun assignCourier(newCourier: Courier) {
        val method = deliveryMethod
        checkNotNull(method) { "Сначала выберите способ доставки" }
        check(method.needsCourier) { "Для способа \"${method.title}\" курьер не нужен" }
        check(status == OrderStatus.NEW || status == OrderStatus.CONFIRMED) {
            "Курьера можно назначить только до передачи в доставку"
        }
        if (courier == newCourier) return  // тот же самый — ничего не делаем

        newCourier.takeOrder(id)   // если курьер занят, тут вылетит ошибка и ничего не поменяется
        removeCourier()            // старого курьера освобождаем
        courier = newCourier
    }

    /**
     * Перевести заказ в новый статус.
     * Сначала проверяем, что такой переход вообще разрешён,
     * потом — что для него всё готово.
     */
    fun changeStatus(next: OrderStatus) {
        check(status.canMoveTo(next)) {
            "Нельзя перейти из \"${status.title}\" в \"${next.title}\""
        }
        when (next) {
            OrderStatus.CONFIRMED -> {
                check(_items.isNotEmpty()) { "В заказе нет ни одного товара" }
                checkNotNull(deliveryMethod) { "Не выбран способ доставки" }
            }
            OrderStatus.SHIPPED -> {
                // "== true" потому что deliveryMethod может быть null
                if (deliveryMethod?.needsCourier == true) {
                    checkNotNull(courier) { "Нельзя отправить заказ без курьера" }
                }
            }
            // заказ закрыт — курьер свободен
            OrderStatus.DELIVERED, OrderStatus.CANCELLED -> courier?.releaseOrder(id)
            OrderStatus.NEW -> Unit // в NEW вернуться нельзя, сюда не попадём
        }
        status = next
    }

    /** Сумма за товары без доставки. */
    fun itemsTotal(): Double = _items.sumOf { it.total() }

    /** Стоимость доставки, или null, если способ ещё не выбран. */
    fun deliveryCost(): Double? = deliveryMethod?.calculateCost(itemsTotal(), distanceKm)

    /** Итого к оплате. Если доставка не выбрана, считаем её как 0. */
    fun totalCost(): Double = itemsTotal() + (deliveryCost() ?: 0.0)

    private fun removeCourier() {
        courier?.releaseOrder(id)
        courier = null
    }
}
