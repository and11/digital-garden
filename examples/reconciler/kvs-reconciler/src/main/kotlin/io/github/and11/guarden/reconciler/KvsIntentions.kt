package io.github.and11.guarden.reconciler

import io.github.and11.guarden.model.ResourceAddress

interface KvsIntentions<I, A, V> {
    fun startObservingResource(address: A, collectionId: I)
    fun stopObservingResource(address: A, collectionId: I)
    fun reportObservation(address: A, value: V)
}