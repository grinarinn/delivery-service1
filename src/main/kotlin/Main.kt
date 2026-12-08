import service.OrderService
import ui.ConsoleMenu

/**
 * мэйн)
 */
fun main() {
    val service = OrderService()

    // курьеры заранее "в штате", чтобы было кого назначать
    service.addCourier("Иван Иванов")
    service.addCourier("Марфа Педалькина", maxOrders = 2)
    service.addCourier("Кузнец Кузнецов", maxOrders = 1)

    ConsoleMenu(service).run()
}
