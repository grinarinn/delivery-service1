package delivery

/**
 * Самовывоз: клиент сам забирает заказ из пункта выдачи.
 * Курьер не нужен, доставка бесплатная, расстояние не важно.
 */
class Pickup(private val pointAddress: String = "ул. Ленина, 1") : DeliveryMethod {

    override val title = "Самовывоз ($pointAddress)"
    override val needsCourier = false

    override fun calculateCost(itemsTotal: Double, distanceKm: Double): Double = 0.0

    override fun estimateTime(distanceKm: Double): String = "можно забрать на следующий день"
}
