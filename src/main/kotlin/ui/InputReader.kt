package ui

/**
 * Чтение данных с клавиатуры
 *
 * Все функции спрашивают заново, пока пользователь не введёт что-то нормальное,
 * поэтому остальной код может не переживать, что придёт буква вместо числа
 */
class InputReader {

    /** Прочитать строку. Если ввод закончился (Ctrl+D), завершаем программу */
    fun readText(prompt: String): String {
        print("$prompt: ")
        val line = readlnOrNull() ?: throw InputClosedException()
        return line.trim()
    }

    /** Прочитать непустую строку */
    fun readNotEmpty(prompt: String): String {
        while (true) {
            val text = readText(prompt)
            if (text.isNotEmpty()) return text
            println("  Поле не может быть пустым, попробуйте ещё раз.")
        }
    }

    /** Прочитать целое число в диапазоне [min]..[max] */
    fun readInt(prompt: String, min: Int = Int.MIN_VALUE, max: Int = Int.MAX_VALUE): Int {
        while (true) {
            // toIntOrNull вернёт null, если ввели не число — без падения программы
            val number = readText(prompt).toIntOrNull()
            when {
                number == null -> println("  Нужно ввести целое число.")
                number < min || number > max -> println("  Число должно быть от $min до $max.")
                else -> return number
            }
        }
    }

    /** Прочитать дробное число не меньше [min]. Понимает и точку, и запятую */
    fun readDouble(prompt: String, min: Double = 0.0): Double {
        while (true) {
            val number = readText(prompt).replace(',', '.').toDoubleOrNull()
            when {
                // isFinite() отсекает "особые" значения NaN и Infinity
                number == null || !number.isFinite() -> println("  Нужно ввести число, например 12.5")
                number < min -> println("  Число не может быть меньше $min.")
                else -> return number
            }
        }
    }

    /** Вопрос да/нет */
    fun readYesNo(prompt: String): Boolean {
        while (true) {
            when (readText("$prompt (д/н)").lowercase()) {
                "д", "да", "y", "yes" -> return true
                "н", "нет", "n", "no" -> return false
                else -> println("  Ответьте \"д\" или \"н\".")
            }
        }
    }
}

/** Бросается, когда ввод с клавиатуры закрыт и читать больше нечего */
class InputClosedException : RuntimeException("Ввод закрыт")
