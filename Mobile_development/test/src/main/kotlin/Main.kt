import kotlinx.coroutines.*

fun main() = runBlocking {
    println("1. Старт программы [поток: ${Thread.currentThread().name}]")


    val riskyTask1 = launch {
        delay(50000)
        println("   [Ребенок] 500-й мс...")
        11
    }

    val riskyTask = async {
        delay(5000)
        throw IllegalStateException("Ошибка внутри async")
    }

    println("2. Прошло совсем немного времени, ребенок еще даже не падал...")
     // Ждем 700мс. Ребенок уже давно упал (на 500мс), но программа ЖИВА!
    println("3. Прошло 700мс. Программа не упала, потому что async прятал ошибку в Deferred.")
    println(riskyTask1.isActive)
    // Теперь вызываем await и ловим её
    try {
        println("4. Открываем коробку через await()...")
        val a = riskyTask.await()
    } catch (e: Exception) {
        println("   -> [УСПЕХ] Поймали ошибку через поздний await(): ${e.message}")
        println(riskyTask1.isActive)
    }
    println("5. Программа завершилась штатно!")
}