package io.github.and11.guarden.k8s.model

data class KvsStatus (
    val sliceData: Map<String,String?>,
    val sliceVersion: Long,
    val sliceRevision: Int
)