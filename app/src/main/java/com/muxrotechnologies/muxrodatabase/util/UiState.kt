package com.muxrotechnologies.muxrodatabase.util

sealed class UiState<out T> {
    data object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String, val cause: Throwable? = null) : UiState<Nothing>()
}

sealed class OperationState {
    data object Idle : OperationState()
    data object Loading : OperationState()
    data object Success : OperationState()
    data class Error(val message: String) : OperationState()
}

fun <T> UiState<T>.getDataOrNull(): T? = when (this) {
    is UiState.Success -> data
    else -> null
}

fun <T> UiState<T>.getErrorMessage(): String? = when (this) {
    is UiState.Error -> message
    else -> null
}

fun <T, R> UiState<T>.map(transform: (T) -> R): UiState<R> = when (this) {
    is UiState.Success -> UiState.Success(transform(data))
    is UiState.Error -> UiState.Error(message, cause)
    is UiState.Loading -> UiState.Loading
}
