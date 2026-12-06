package delivery

import kotlin.math.ceil

/**
 * Экспресс-доставка: быстрее, но дороже стандартной.
 * Бесплатной не бывает, а срок считается в часах.
 */
class ExpressDelivery : DeliveryMethod {

    override val title = "Экспресс-доставка"
    override val needsCourier = true

    override fun calculateCost(itemsTotal: Double, distanceKm: Double): Double =
        BASE_PRICE + PRICE_PER_KM * distanceKm

    override fun estimateTime(distanceKm: Double): String {
        // примерно 1 час на каждые 15 км, но не меньше 2 часов
        val hours = maxOf(2, ceil(distanceKm / 15).toInt() + 1)
        return "до $hours ч."
    }

    private companion object {
        const val BASE_PRICE = 600.0
        const val PRICE_PER_KM = 30.0
    }
}
