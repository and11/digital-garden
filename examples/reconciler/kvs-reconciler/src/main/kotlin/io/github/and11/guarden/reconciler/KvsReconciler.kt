package io.github.and11.guarden.reconciler

import io.github.and11.guarden.model.AcceptedValue
import io.github.and11.guarden.model.ReconciliationResult

class KvsReconciler<I,A, V> {
    val specs = Specs<A,V>()

    fun reconcile(specsModel: SpecsModel<I,A,V>, intentions: KvsIntentions<I,A,V>) : ReconciliationResult<IntentionCommand, AcceptedState> {

        specs.modelIsConverged.isSatisfiedBy(specsModel)

        //val commands = intentions.startObservingResource() + intentions.stopObservingResource()

        return ReconciliationResult.StabilizationWaiting(
            commands = setOf<IntentionCommand>(),
            acceptedValues = AcceptedState(backendVersion = AcceptedValue.Confirmed(null))
        )

    }
}