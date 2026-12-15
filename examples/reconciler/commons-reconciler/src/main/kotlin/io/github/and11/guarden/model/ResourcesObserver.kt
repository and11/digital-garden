package io.github.and11.guarden.model

interface ResourcesObserver<K,V> {
    fun observations() : Set<ResourceObservation<Resource<K,V>>>
}