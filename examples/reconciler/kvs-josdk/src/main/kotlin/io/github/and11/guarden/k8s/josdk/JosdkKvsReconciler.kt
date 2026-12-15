package io.github.and11.guarden.k8s.josdk

import io.github.and11.guarden.k8s.model.KvsCRD
import io.javaoperatorsdk.operator.api.reconciler.Context
import io.javaoperatorsdk.operator.api.reconciler.ControllerConfiguration
import io.javaoperatorsdk.operator.api.reconciler.Reconciler
import io.javaoperatorsdk.operator.api.reconciler.UpdateControl

@ControllerConfiguration(name = "kvs-controller")
class JosdkKvsReconciler : Reconciler<KvsCRD>{
    override fun reconcile(
        resource: KvsCRD,
        context: Context<KvsCRD?>
    ): UpdateControl<KvsCRD> {

        TODO("Not yet implemented")
    }
}