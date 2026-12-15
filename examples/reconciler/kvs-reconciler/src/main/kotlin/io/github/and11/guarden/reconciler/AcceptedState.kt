package io.github.and11.guarden.reconciler

import io.github.and11.guarden.model.AcceptedValue

data class AcceptedState (
    val backendVersion: AcceptedValue<String?>
)