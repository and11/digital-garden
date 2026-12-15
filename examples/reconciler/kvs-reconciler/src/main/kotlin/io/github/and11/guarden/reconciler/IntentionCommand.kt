package io.github.and11.guarden.reconciler

sealed class IntentionCommand {
    data class StartObservingResource<ADDR>(val addresses: Set<ADDR>) : IntentionCommand()
    data class StopObservingResource<ADDR>(val addresses: Set<ADDR>) : IntentionCommand()
}