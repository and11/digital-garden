package io.github.and11.guarden.k8s.model

import io.fabric8.kubernetes.client.CustomResource
import io.fabric8.kubernetes.model.annotation.Group
import io.fabric8.kubernetes.model.annotation.Kind
import io.fabric8.kubernetes.model.annotation.Version


@Group("io.github.and11.guarden")
@Version("v1alpha1")
@Kind("Kvs")
class KvsCRD : CustomResource<KvsSpec, KvsStatus>()