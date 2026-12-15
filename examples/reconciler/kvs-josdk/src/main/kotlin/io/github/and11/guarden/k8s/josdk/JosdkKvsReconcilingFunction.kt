package io.github.and11.guarden.k8s.josdk

import io.github.and11.guarden.k8s.model.KvsCRD
import io.github.and11.guarden.k8s.model.KvsStatus
import io.github.and11.guarden.model.ReconciliationResult
import io.github.and11.guarden.model.ResourcesObserver
import io.github.and11.guarden.reconciler.AcceptedState
import io.github.and11.guarden.reconciler.IntentionCommand
import io.github.and11.guarden.reconciler.KvsIntentions
import io.github.and11.guarden.reconciler.KvsReconciler
import io.github.and11.guarden.reconciler.SpecsModel
import io.github.and11.guarden.reconciler.WorldModel
import io.javaoperatorsdk.operator.api.reconciler.Context
import io.javaoperatorsdk.operator.api.reconciler.UpdateControl

class JosdkKvsReconcilingFunction(
    val oberver: ResourcesObserver<String,String>
) : JosdkReconcilingFunction<KvsCRD> {

    val reconciler = KvsReconciler<String,String,String?>()

    class SimpleIntentions : KvsIntentions<String,String,String?> {
        override fun startObservingResource(
            address: String,
            collectionId: String
        ): Set<IntentionCommand> {
            TODO("Not yet implemented")
        }

        override fun stopObservingResource(
            address: String,
            collectionId: String
        ): Set<IntentionCommand> {
            TODO("Not yet implemented")
        }

    }
    override fun reconcile(
        se: KvsCRD,
        ctx: Context<KvsCRD>
    ): UpdateControl<KvsCRD> {

        val model = WorldModel<String,String, String?>(
            collectionId = se.metadata.name,
            resources = se.spec?.addresses?.filterNotNull()?.toSet() ?: emptySet(),
            sliceData = emptyMap(),
            sliceRevision = 0,
            sliceVersion = 0,
            isStale = false
        )

        val specsM = SpecsModel(model = model, observer = TODO())

        val result: ReconciliationResult<IntentionCommand, AcceptedState> = reconciler.reconcile(specsM, SimpleIntentions())

        return when(result){
            ReconciliationResult.Converged -> UpdateControl.noUpdate()
            is ReconciliationResult.StabilizationWaiting<*, *> -> UpdateControl.noUpdate()
            is ReconciliationResult.TerminalError -> UpdateControl.noUpdate()
            ReconciliationResult.Terminating -> UpdateControl.noUpdate()
        }
    }

}