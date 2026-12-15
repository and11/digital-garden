module reconciler {
    type ConnectionState = CONNECTED | DISCONNECTED | RECONNECTING | TERMINAL_ERROR
    type DataReadinessState = Ready | Initializing | Failed
    type ResourceAddress = str
    type ResourceValue = str
    
    type ReconciliationResult = Converged 
        | StabilizationWaiting 
        | Terminating 
        | TerminalError

    type WorldModel = {
        resources: Set[ResourceAddress],
        sliceData: ResourceAddress -> ResourceValue,
        sliceVersion: int,
        isDataStale: bool
    }

    // invariant sliceVersionIsPositive = 
    //     sliceVersion >= 0 

    type IntentionCommand =
        | StartObservingResource(ResourceAddress)
        | StopObservingResource(ResourceAddress)
        | ReportObservation(ResourceAddress -> ResourceValue)


    pure val ALL_ADDRESSES: Set[ResourceAddress] = Set("addr1", "addr2", "addr3")
    pure val ALL_VALUES: Set[ResourceValue] = Set("v1", "v2")

    var world: WorldModel

    pure def reconciler(w: WorldModel) : Set[IntentionCommand] {

    }


    action registerResourceAddress = {

    }
}