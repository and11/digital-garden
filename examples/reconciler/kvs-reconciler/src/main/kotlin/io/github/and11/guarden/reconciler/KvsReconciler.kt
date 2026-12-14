package io.github.and11.guarden.reconciler

import io.github.and11.guarden.model.ReconciliationResult

class KvsReconciler<I,A, V> {
    val specs = Specs<A,V>()

    fun reconcile(worldModel: SpecsModel<I,A,V>, intentions: KvsIntentions<I,A,V>) : ReconciliationResult<V> {
        specs.modelIsConverged.isSatisfiedBy(worldModel)

        TODO()
    }
}