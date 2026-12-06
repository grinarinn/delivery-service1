package model

/**
 * Клиент, который делает заказ.
 *
 * Поля задаются один раз при создании (val), поэтому снаружи их не поменять.
 * Проверка данных делается сразу в блоке init — если что-то не так,
 * объект просто не создастся и вылетит IllegalArgumentException.
 */
class Client(name: String, phone: String) {

    // trim() убирает пробелы по краям, чтобы " Анна " и "Анна" считались одинаково
    val name: String = name.trim()
    val phone: String = phone.trim()

    init {
        // require(условие) { "текст" } — если условие ложно, кидает исключение с этим текстом
        require(this.name.isNotEmpty()) { "Имя клиента не может быть пустым" }
        require(PHONE_REGEX.matches(this.phone)) {
            "Телефон должен быть в формате +79991234567 или 89991234567"
        }
    }

    override fun toString(): String = "$name ($phone)"

    // companion object — что-то вроде static в Java: общее для всех объектов класса
    companion object {
        // либо +7 и 10 цифр, либо 8 и 10 цифр
        private val PHONE_REGEX = Regex("""^(\+7|8)\d{10}$""")
    }
}
