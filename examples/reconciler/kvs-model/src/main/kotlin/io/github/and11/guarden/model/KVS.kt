package io.github.and11.guarden.model

object KVS {
    enum class DataReadinessStateId {
        READY, INITIALISING, RETRIEVAL_FAILURE
    }
    sealed class DataReadinessState(
        val state: DataReadinessStateId
    ) {
        data object Ready : DataReadinessState(DataReadinessStateId.READY)
        data object Initializing : DataReadinessState(DataReadinessStateId.INITIALISING)
        data class Failed( val reason: Throwable): DataReadinessState(DataReadinessStateId.RETRIEVAL_FAILURE)
    }

    class ResourceAddress;
    data class Resource(
        val address: ResourceAddress, val data: String?,
    )
    data class ResourcesCollection(
        val collectionId: ResourceAddress,
        val resources: Set<Resource>,
    )

    data class ResourceObservation<T> (
        val readinessState: DataReadinessState,
        val node: T
    )

    data class ResourceObservationModel (
        val resourceObservers: List<ResourceObservation<ResourcesCollection>>

        // dataReadyResources
        // dataWaitingResources
        // nodesUnderObservation
    )
}