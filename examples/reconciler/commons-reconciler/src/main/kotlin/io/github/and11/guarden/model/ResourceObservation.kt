package io.github.and11.guarden.model

data class ResourceObservation<T> (
    val readinessState: DataReadinessState,
    val node: T
)