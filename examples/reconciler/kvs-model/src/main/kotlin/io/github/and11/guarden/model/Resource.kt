package io.github.and11.guarden.model

data class Resource<X,Y>(
    val address: X, val data: Y,
)