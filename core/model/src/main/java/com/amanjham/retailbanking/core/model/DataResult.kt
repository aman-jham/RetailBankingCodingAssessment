package com.amanjham.retailbanking.core.model

/** Result of a data operation. Failures carry a typed [DataError] instead of an exception. */
sealed interface DataResult<out T> {
    data class Success<T>(val data: T) : DataResult<T>
    data class Failure(val error: DataError) : DataResult<Nothing>
}

sealed interface DataError {
    /** No connection or the request timed out. */
    data object Network : DataError

    /** The server answered with a non-success HTTP code. */
    data class Server(val code: Int) : DataError

    /** The response arrived but had no usable data. */
    data object NoData : DataError

    data object Unknown : DataError
}
