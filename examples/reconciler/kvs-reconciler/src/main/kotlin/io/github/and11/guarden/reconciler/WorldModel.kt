package io.github.and11.guarden.reconciler

import io.github.and11.guarden.model.KVS

data class WorldModel<T> (
    val serviceId: T,

    val resourceAddresses: Set<KVS.ResourceAddress>,

    val reportedResourceValue: String? = null

)