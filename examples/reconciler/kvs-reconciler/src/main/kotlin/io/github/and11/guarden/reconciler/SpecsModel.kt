package io.github.and11.guarden.reconciler

import io.github.and11.guarden.model.DataReadinessState
import io.github.and11.guarden.model.Resource
import io.github.and11.guarden.model.ResourceObservation
import io.github.and11.guarden.model.ResourcesObserver
import io.github.and11.guarden.specs.Specification

// WorldModel + доп. ресурсы и интеграци + какие-то вычисляемые данные
class SpecsModel<ID, ADDR, VALUE> (
    val model: WorldModel<ID, ADDR, VALUE>,
    observer: ResourcesObserver<ADDR,VALUE>
) {

    // куда отнести спецификацию - в SpecsModel или в Specs ?
    // индикатор - использование параметров конструктора

    val observations: Set<ResourceObservation<Resource<ADDR,VALUE>>> = observer.observations()
    private val observers: Map<ADDR, ResourceObservation<Resource<ADDR,VALUE>>> =  observations.associateBy { it.node.address }

    val currentlyObservedResources: Set<ADDR> = observers.keys
    //val currentlyObservedValues = observers

    // алиас - на вырост
    val resourcesPOI = model.resources
    val staleResources: Set<ADDR> = currentlyObservedResources - resourcesPOI
    val observationsMissingResources =  resourcesPOI - currentlyObservedResources

//    val resourceHasObserver : Specification<ResourceAddress> = Specification(currentlyObservedResources::contains)

    // данные доехали до ресурса
    val resourceHasReceivedValue : Specification<ADDR> by lazy {
        observers.values.filter { it.readinessState == DataReadinessState.Ready }
            .map { it.node.address }
            .toSet()
            .let { pn -> Specification(pn::contains) }
    }
//
//    val resourceIsAwaitingValue: Specification<ResourceAddress> = resourceHasObserver
//        .and(resourceHasReceivedValue.not())

    //val connectionState: ConnectionState
}