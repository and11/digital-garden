package io.github.and11.guarden.reconciler

data class WorldModel<ID,ADDR,VALUE> (
    val collectionId: ID,
    val resources: Set<ADDR>,
    val sliceData: Map<ADDR, VALUE>,
    val sliceVersion: Long,
    val sliceRevision: Int,
    val isStale: Boolean
)
