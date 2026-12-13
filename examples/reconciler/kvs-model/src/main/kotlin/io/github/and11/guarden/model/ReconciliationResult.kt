package io.github.and11.guarden.model

sealed class ReconciliationResult<out T>(val type: ReconciliationResultType) {

    enum class ReconciliationResultType {
        TERMINATING, CONVERGED, STABILIZATION_WAITING, TERMINAL_ERROR
    }

    data object Terminating : ReconciliationResult<Nothing>(ReconciliationResultType.TERMINATING)

    // Мир сошелся
    data object Converged : ReconciliationResult<Nothing>(ReconciliationResultType.CONVERGED)

    // Мы выдали команды, но системе нужно время на стабилизацию (например, поднятие подов).
    data class StabilizationWaiting<T>(
        val payload: T  ) : ReconciliationResult<T>(ReconciliationResultType.STABILIZATION_WAITING)

    // Произошла критическая бизнес-ошибка
    data class TerminalError(val message: String) : ReconciliationResult<Nothing>(ReconciliationResultType.TERMINAL_ERROR)
}