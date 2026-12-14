package io.github.and11.guarden.k8s.josdk

import io.github.and11.guarden.k8s.model.KvsCRD
import io.github.and11.guarden.reconciler.KvsReconciler
import io.github.and11.guarden.reconciler.WorldModel
import io.javaoperatorsdk.operator.api.reconciler.Context
import io.javaoperatorsdk.operator.api.reconciler.UpdateControl

class JosdkKvsReconcilingFunction : JosdkReconcilingFunction<KvsCRD> {

    val reconciler = KvsReconciler<String,String,String?>()

    override fun reconcile(
        se: KvsCRD,
        ctx: Context<KvsCRD>
    ): UpdateControl<KvsCRD> {

        val model = WorldModel<String,String, String?>(
            collectionId = se.metadata.name,
            resources = se.spec?.address?.filterNotNull()?.toSet() ?: emptySet(),
            sliceData = emptyMap(),
            sliceVersion = 0,
            isStale = false
        )

        //reconciler.reconcile(model, )
        TODO("Not yet implemented")
    }

}