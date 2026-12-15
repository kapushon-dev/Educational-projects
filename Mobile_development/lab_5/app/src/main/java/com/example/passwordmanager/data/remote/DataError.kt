package com.example.passwordmanager.data.remote

import io.github.jan.supabase.exceptions.HttpRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.CancellationException

sealed class DataError(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class NoConnection(cause: Throwable? = null) :
        DataError("Немає з'єднання з мережею", cause)

    class Timeout(cause: Throwable? = null) :
        DataError("Сервер не відповідає", cause)

    class Server(val code: Int, cause: Throwable? = null) :
        DataError("Помилка сервера ($code)", cause)

    class Unauthorized(cause: Throwable? = null) :
        DataError("Немає доступу до даних", cause)

    class Unknown(
        cause: Throwable? = null,
        message: String = "Сталася невідома помилка"
    ) : DataError(message, cause)
}

fun Throwable.toDataError(): DataError = when (this) {
    is DataError -> this
    is SocketTimeoutException, is HttpRequestTimeoutException -> DataError.Timeout(this)
    is HttpRequestException, is IOException -> DataError.NoConnection(this)
    else -> DataError.Unknown(this)
}

suspend fun <T> safeCall(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (error: CancellationException) {
    throw error
} catch (error: Exception) {
    Result.failure(error.toDataError())
}
