package io.github.and11.guarden.model

sealed interface AcceptedValue<out T> {
    data object Unconfirmed : AcceptedValue<Nothing>
    data class Confirmed<T>(val value: T) : AcceptedValue<T>
}