package io.github.and11.guarden.reconciler

data class ModelState (
    val sliceData: Map<String,String?>,
    val sliceVersion: Long,
    val sliceRevision: Int
)