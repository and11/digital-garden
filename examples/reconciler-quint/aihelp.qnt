module reconciler {

    type ResourceValue = str
    type ResourceAddress = str

    type DataState = 
        | Initializing
        | Ready(ResourceValue)

    type ObserverConnectionState =
        | Connected
        | Disconnected
        | Connecting      
        | Failed

    type Observer = {
        data: DataState
    }

    type ReconciliationResult = 
        | Converged 
        | StabilizationWaiting 
        | Terminating 
        | TerminalError

    type WorldModel = {
        resources: Set[ResourceAddress],
        sliceData: ResourceAddress -> ResourceValue,
        sliceVersion: int
    }

    type IntentionCommand =
        | StartObservingResource(ResourceAddress)
        | StopObservingResource(ResourceAddress)

    pure val ALL_ADDRESSES: Set[ResourceAddress] = Set("addr1", "addr2", "addr3")
    pure val ALL_VALUES: Set[ResourceValue] = Set("v1", "v2")
    pure val ALL_CONNECTION_STATES: Set[ObserverConnectionState] = Set(
        Connected, Disconnected, Connecting, Failed
    )

    type SpecModel = {
        world: WorldModel,
        observers: ResourceAddress -> Observer,
        staleResources: Set[ResourceAddress],
        observationPendingResources: Set[ResourceAddress],
        resourcesWithoutData: Set[ResourceAddress]
    }

    pure def allDataIsReady(w: SpecModel): bool = {
        w.resourcesWithoutData.size() == 0
    }

    pure def hasResources(w: SpecModel): bool = {
        w.world.resources.size() > 0
    }

    pure def hasUnobservedResources(w: SpecModel): bool = {
        w.observationPendingResources.size() > 0
    }

    pure def hasStaleResources(w: SpecModel): bool = {
        w.staleResources.size() > 0
    }   

    pure def hasUnsyncedResources(w: SpecModel): bool = or {
        hasStaleResources(w), 
        hasUnobservedResources(w)
    }   

    pure def isConverged(w: SpecModel): bool = all {
        not(hasUnsyncedResources(w)),
        or { 
            all { hasResources(w), allDataIsReady(w) },
            not(hasResources(w))
        }
    }   

    pure def reconcile(w: SpecModel): Set[IntentionCommand] = {
        val startObserving = w.observationPendingResources.map(addr => StartObservingResource(addr))
        val stopObserving = w.staleResources.map(addr => StopObservingResource(addr))
        startObserving.union(stopObserving)
    }

    var world: WorldModel
    var observers: ResourceAddress -> Observer

    action init = all {  
        world' = {
            resources: Set(),
            sliceData: Map(),
            sliceVersion: 0
        }, 
        observers' = Map()
    }

    action dataIsReady(addr: ResourceAddress, dataValue: ResourceValue): bool = all {
        addr.in(observers.keys()),
        observers' = observers.setBy(addr, oVal => { ...oVal, data: Ready(dataValue) }),
        world' = world
    } 

    action updateResourceValue(addr: ResourceAddress, newValue: ResourceValue): bool = all {
        addr.in(observers.keys()),
        observers' = observers.setBy(addr, oVal => match oVal.data {
            | Initializing => oVal
            | Ready(_) => { ...oVal, data: Ready(newValue) }
        }),
        world' = world
    } 

    action addResource(addr: ResourceAddress): bool = all {
        not(addr.in(world.resources)),
        world' = { ...world, resources: world.resources.union(Set(addr)) },
        observers' = observers
    }

    action removeResource(addr: ResourceAddress): bool = all {
        addr.in(world.resources),
        world' = { ...world, resources: world.resources.exclude(Set(addr)) },
        observers' = observers
    }

    action reconcilerStep: bool = {
        val specWorld: SpecModel = { 
            world: world,
            observers: observers,
            staleResources: observers.keys().exclude(world.resources),
            observationPendingResources: world.resources.exclude(observers.keys()),
            resourcesWithoutData: world.resources.filter(addr => 
                not(addr.in(observers.keys())) or match observers.get(addr).data {
                    | Ready(_) => false
                    | _ => true
                }
            )
        }

        val cmds = reconcile(specWorld)
        
        val nextObservers = observers.keys()
            .filter(o => not(StopObservingResource(o).in(cmds)))
            .mapBy(o => observers.get(o))

        val startedObservers = ALL_ADDRESSES
            .filter(addr => StartObservingResource(addr).in(cmds))
            .mapBy(_ => { data: Initializing })

        val allNextKeys = nextObservers.keys().union(startedObservers.keys())

        all {
            world' = world,
            observers' = allNextKeys.mapBy(k =>
                if (k.in(startedObservers.keys())) startedObservers.get(k)
                else nextObservers.get(k)
            )
        }
    }

    action step: bool = any {
        {
            nondet addr = oneOf(ALL_ADDRESSES)
            nondet value = oneOf(ALL_VALUES)
            dataIsReady(addr, value)
        },
        {
            nondet addr = oneOf(ALL_ADDRESSES)
            removeResource(addr)
        },
        {
            nondet addr = oneOf(ALL_ADDRESSES)
            addResource(addr)
        },
        {
            nondet addr = oneOf(ALL_ADDRESSES)
            nondet value = oneOf(ALL_VALUES)
            updateResourceValue(addr, value)
        },
        reconcilerStep
    }
}
