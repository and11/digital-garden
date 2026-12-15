package io.github.and11.guarden.model

sealed class ReconciliationResult<C, T>(val type: ReconciliationResultType) {

    enum class ReconciliationResultType {
        TERMINATING, CONVERGED, STABILIZATION_WAITING, TERMINAL_ERROR
    }

    data object Terminating : ReconciliationResult<Nothing,Nothing>(ReconciliationResultType.TERMINATING)

    // Мир сошелся
    data object Converged : ReconciliationResult<Nothing,Nothing>(ReconciliationResultType.CONVERGED)

    // Мы выдали команды, но системе нужно время на стабилизацию (например, поднятие подов).
    data class StabilizationWaiting<C, T>(
        val commands: Set<C>,
        val acceptedValues: T  ) : ReconciliationResult<C,T>(ReconciliationResultType.STABILIZATION_WAITING)

    // Произошла критическая бизнес-ошибка
    data class TerminalError(val message: String) : ReconciliationResult<Nothing,Nothing>(ReconciliationResultType.TERMINAL_ERROR)
}