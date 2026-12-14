module reconciler {
    type ConnectionState = CONNECTED | DISCONNECTED | RECONNECTING | TERMINAL_ERROR
    type DataReadinessState = Ready | Initializing | Failed
    type ResourceAddress = str
    type ResourceValue = str
    type ReconciliationResult[a] = Converged 
        | StabilizationWaiting(a) 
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

    action registerResourceAddress = {

    }
}