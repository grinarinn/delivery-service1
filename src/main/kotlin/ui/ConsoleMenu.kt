package ui

import model.Client
import model.Order
import model.OrderItem
import service.OrderService

/**
 * Консольное меню: показывает пункты, читает выбор и вызывает сервис
 *
 * Сам меню ничего не считает и не проверяет бизнес-правила —
 * это делают Order и OrderService, если они кидают ошибку,
 * меню ловит её и показывает пользователю понятный текст
 */
class ConsoleMenu(
    private val service: OrderService,
    private val input: InputReader = InputReader(),
    private val printer: OrderPrinter = OrderPrinter()
) {

    /** Главный цикл программы. Крутится, пока пользователь не выберет "0" */
    fun run() {
        println("=== Служба доставки ===")
        var working = true
        while (working) {
            printMenu()
            try {
                when (input.readInt("Выберите пункт", 0, 7)) {
                    1 -> createOrder()
                    2 -> addItemsToOrder()
                    3 -> showAllOrders()
                    4 -> showOneOrder()
                    5 -> chooseDelivery()
                    6 -> assignCourier()
                    7 -> changeStatus()
                    0 -> working = false
                }
            } catch (e: InputClosedException) {
                // пользователь закрыл ввод — просто выходим
                working = false
            } catch (e: IllegalArgumentException) {
                // сюда попадают ошибки в данных (пустое имя, неверный телефон и т.п.)
                println("Ошибка: ${e.message}")
            } catch (e: IllegalStateException) {
                // а сюда — недопустимые действия (не тот статус, курьер занят и т.п.)
                println("Нельзя: ${e.message}")
            }
            println()
        }
        println("Работа завершена. До свидания!")
    }

    private fun printMenu() {
        println("1. Создать новый заказ")
        println("2. Добавить товары в заказ")
        println("3. Список заказов")
        println("4. Подробно о заказе")
        println("5. Выбрать способ доставки")
        println("6. Назначить курьера")
        println("7. Изменить статус заказа")
        println("0. Выход")
    }

    private fun createOrder() {
        println("-- Новый заказ --")
        val name = input.readNotEmpty("Имя клиента")
        val client=readClient(name)
        val address = input.readNotEmpty("Адрес доставки")
        val distance = input.readDouble("Расстояние до адреса, км")
        val order = service.createOrder(client, address, distance)

        println("Теперь добавим товары (нужен хотя бы один).")
        readItemsInto(order)
        println("Заказ №${order.id} создан.")
        printer.printFull(order)
    }
    /** Спрашивает телефон, пока не введут правильный, и создаёт клиента */
    private fun readClient(name: String): Client {
        while (true) {
            val phone = input.readNotEmpty("Телефон")
            try {
                return Client(name, phone)
            } catch (e: IllegalArgumentException) {
                // показываем ошибку и спрашиваем телефон ещё раз
                println("  ${e.message}")
            }
        }
    }

    private fun addItemsToOrder() {
        val order = selectOrder() ?: return
        readItemsInto(order)
        printer.printFull(order)
    }

    /** Спрашивает товары по одному, пока пользователь не скажет "хватит" */
    private fun readItemsInto(order: Order) {
        do {
            val title = input.readNotEmpty("Название товара")
            val quantity = input.readInt("Количество", 1, 1000)
            val price = input.readDouble("Цена за штуку", 0.01)
            service.addItem(order.id, OrderItem(title, quantity, price))
            println("Добавлено.")
        } while (input.readYesNo("Добавить ещё товар?"))
    }

    private fun showAllOrders() {
        val orders = service.getAllOrders()
        if (orders.isEmpty()) {
            println("Заказов пока нет.")
            return
        }
        println("-- Все заказы --")
        orders.forEach { printer.printShort(it) }
    }

    private fun showOneOrder() {
        val order = selectOrder() ?: return
        printer.printFull(order)
    }

    private fun chooseDelivery() {
        val order = selectOrder() ?: return
        val methods = service.deliveryMethods

        // Показываем все способы сразу с ценой и сроком именно для этого заказа.
        // Тут нет никаких if по типу доставки — каждый способ сам знает, как считать.
        println("Способы доставки:")
        methods.forEachIndexed { index, method ->
            val cost = method.calculateCost(order.itemsTotal(), order.distanceKm)
            val time = method.estimateTime(order.distanceKm)
            println("  ${index + 1}. ${method.title} — %.2f руб., $time".format(cost))
        }

        val choice = input.readInt("Номер способа", 1, methods.size)
        service.chooseDelivery(order.id, methods[choice - 1])
        println("Способ доставки выбран.")
        printer.printFull(order)
    }

    private fun assignCourier() {
        val order = selectOrder() ?: return
        val method = order.deliveryMethod
        // эти проверки есть и в Order, но тут они нужны, чтобы
        // не показывать зря список курьеров
        if (method == null) {
            println("Сначала выберите способ доставки (пункт 5).")
            return
        }
        if (!method.needsCourier) {
            println("Для способа \"${method.title}\" курьер не нужен.")
            return
        }

        val free = service.getAllCouriers().filter { it.isFree() }
        if (free.isEmpty()) {
            println("Сейчас все курьеры заняты.")
            return
        }
        println("Свободные курьеры:")
        free.forEach { println("  $it") }

        val courierId = input.readInt("Номер курьера (#)")
        service.assignCourier(order.id, courierId)
        println("Курьер назначен.")
        printer.printFull(order)
    }

    private fun changeStatus() {
        val order = selectOrder() ?: return
        val options = order.status.allowedNext()
        if (options.isEmpty()) {
            println("Заказ уже в конечном статусе \"${order.status.title}\", менять нечего.")
            return
        }

        println("Текущий статус: ${order.status.title}. Можно перевести в:")
        options.forEachIndexed { index, status -> println("  ${index + 1}. ${status.title}") }
        val choice = input.readInt("Номер статуса", 1, options.size)

        service.changeStatus(order.id, options[choice - 1])
        println("Статус изменён.")
        printer.printFull(order)
    }

    /** Просит номер заказа. Возвращает null, если заказов нет вообще */
    private fun selectOrder(): Order? {
        if (service.getAllOrders().isEmpty()) {
            println("Заказов пока нет. Сначала создайте заказ (пункт 1).")
            return null
        }
        showAllOrders()
        val id = input.readInt("Номер заказа", 1)
        return service.findOrder(id)
    }
}
