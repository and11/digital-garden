package io.github.and11.guarden.k8s.josdk

import io.fabric8.kubernetes.api.model.HasMetadata
import io.javaoperatorsdk.operator.api.reconciler.Context
import io.javaoperatorsdk.operator.api.reconciler.UpdateControl

@FunctionalInterface
interface JosdkReconcilingFunction <T : HasMetadata> {
    fun reconcile(se: T, ctx: Context<T>) : UpdateControl<T>
}