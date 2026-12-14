package io.github.and11.guarden.k8s.model

data class KvsStatus (
    val slice: Map<String,String?>,
    val sliceVersion: Long
)