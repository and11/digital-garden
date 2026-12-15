package io.github.and11.guarden.model

sealed class DataReadinessState(
    val state: DataReadinessStateId
) {
    data object Ready : DataReadinessState(DataReadinessStateId.READY)
    data object Initializing : DataReadinessState(DataReadinessStateId.INITIALISING)
    data class Failed( val reason: Throwable): DataReadinessState(DataReadinessStateId.RETRIEVAL_FAILURE)
}