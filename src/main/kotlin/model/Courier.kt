package model

/**
 * Курьер службы доставки.
 *
 * У курьера есть ограничение: одновременно он может везти не больше
 * [maxOrders] заказов. Номера заказов, которые сейчас у него, хранятся
 * в закрытом списке, менять его можно только через [takeOrder] и [releaseOrder].
 */
class Courier(val id: Int, name: String, val maxOrders: Int = 3) {

    val name: String = name.trim()

    // private — снаружи этот список не видно и напрямую его не изменить
    private val activeOrders = mutableListOf<Int>()

    init {
        require(this.name.isNotEmpty()) { "Имя курьера не может быть пустым" }
        require(maxOrders > 0) { "Курьер должен брать хотя бы один заказ" }
    }

    /** Сколько заказов у курьера прямо сейчас. */
    val currentLoad: Int
        get() = activeOrders.size

    /** Может ли курьер взять ещё один заказ. */
    fun isFree(): Boolean = activeOrders.size < maxOrders

    /** Курьер берёт заказ. Если он уже загружен — ошибка. */
    fun takeOrder(orderId: Int) {
        // check похож на require, но кидает IllegalStateException —
        // так принято, когда проблема в состоянии объекта, а не во входных данных
        check(isFree()) { "Курьер $name уже везёт максимум заказов ($maxOrders)" }
        if (orderId !in activeOrders) {
            activeOrders.add(orderId)
        }
    }

    /** Заказ доставлен или отменён — курьер освобождается от него. */
    fun releaseOrder(orderId: Int) {
        activeOrders.remove(orderId)
    }

    override fun toString(): String = "#$id $name (заказов: $currentLoad/$maxOrders)"
}
