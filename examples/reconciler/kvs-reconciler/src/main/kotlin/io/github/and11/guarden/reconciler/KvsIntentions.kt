package io.github.and11.guarden.reconciler

import io.github.and11.guarden.model.ResourceAddress

interface KvsIntentions<I, A, V> {
    fun startObservingResource(address: A, collectionId: I) : Set<IntentionCommand>
    fun stopObservingResource(address: A, collectionId: I) : Set<IntentionCommand>
}