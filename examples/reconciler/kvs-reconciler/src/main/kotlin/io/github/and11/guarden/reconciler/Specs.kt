package io.github.and11.guarden.reconciler

import io.github.and11.guarden.specs.Specification
import io.github.and11.guarden.specs.and
import io.github.and11.guarden.specs.not
import kotlin.collections.all

class Specs<ADDR,VALUE> {

    val modelHasStaleResources = Specification { candidate : SpecsModel<*,ADDR,VALUE> ->
        candidate.staleResources.isNotEmpty()
    }

    val modelHasUnobservedResources = Specification { candidate : SpecsModel<*,ADDR,VALUE> ->
        candidate.observationsMissingResources.isNotEmpty()
    }

    val resourcesBeenRequested = Specification { candidate : SpecsModel<*,ADDR,VALUE> ->
        candidate.model.resources.isNotEmpty()
    }

    val allResourcesHaveBeenReported = Specification { candidate : SpecsModel<*,ADDR,VALUE> ->
        candidate.model.resources.all(candidate.model.sliceData::containsKey)
    }

    val slicesHaveUpdateToDateValues = Specification<SpecsModel<*,VALUE,ADDR>> { candidate ->
        candidate.model.resources.all(candidate.resourceHasReceivedValue::isSatisfiedBy)
    }

    /**
     * условие обнуления счетчика
     * ресурсы не совпадают
     */

    /**
     * модель сошлась, если:
     * 1. ресурсов не было запрошено, нет stale, и в slices пусто
     * 2. ресурсы были запрошены, нет stale, нет underwatched, в slices есть все ресурсы, данные в слайсах для ресурсвов сопадают
     *    с наблюдаемыми в observer
     *
     */

    val modelIsConverged = modelHasUnobservedResources.not() and modelHasStaleResources.not()
}