package delivery

import kotlin.math.ceil

/**
 * Обычная доставка курьером.
 * Стоимость: базовая цена + доплата за каждый километр.
 * Если товаров набрали на крупную сумму — доставка бесплатная.
 */
class StandardDelivery : DeliveryMethod {

    override val title = "Стандартная доставка курьером"
    override val needsCourier = true

    override fun calculateCost(itemsTotal: Double, distanceKm: Double): Double {
        if (itemsTotal >= FREE_FROM) return 0.0
        return BASE_PRICE + PRICE_PER_KM * distanceKm
    }

    override fun estimateTime(distanceKm: Double): String {
        // каждые 20 км добавляют день; ceil округляет вверх (5.1 -> 6.0)
        val days = 1 + ceil(distanceKm / 20).toInt()
        return "$days-${days + 1} дн."
    }

    // константы держу рядом с классом, чтобы потом легко менять тарифы
    private companion object {
        const val BASE_PRICE = 250.0
        const val PRICE_PER_KM = 15.0
        const val FREE_FROM = 5000.0
    }
}
