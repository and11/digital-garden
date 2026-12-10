package io.github.and11.guarden.specs

fun interface Specification<T> {
    fun isSatisfiedBy(candidate: T): Boolean
}

fun <T> Specification(description: String, predicate: (T) -> Boolean): Specification<T> =
    object : Specification<T> {
        override fun isSatisfiedBy(candidate: T): Boolean = predicate(candidate)
        override fun toString(): String = description
    }

// 2. Скрытое AST (недоступно снаружи модуля/файла)
internal class AndSpec<T>(val left: Specification<T>, val right: Specification<T>) : Specification<T> {
    override fun isSatisfiedBy(candidate: T): Boolean = left.isSatisfiedBy(candidate) && right.isSatisfiedBy(candidate)
    override fun toString(): String = "$left AND $right"
}

internal class OrSpec<T>(val left: Specification<T>, val right: Specification<T>) : Specification<T> {
    override fun isSatisfiedBy(candidate: T): Boolean = left.isSatisfiedBy(candidate) || right.isSatisfiedBy(candidate)
    override fun toString(): String = "$left OR $right"
}

internal class NotSpec<T>(val inner: Specification<T>) : Specification<T> {
    override fun isSatisfiedBy(candidate: T): Boolean = !inner.isSatisfiedBy(candidate)
    override fun toString(): String = "NOT ($inner)"
}

// 3. Публичный DSL (возвращает только Specification<T>)
infix fun <T> Specification<T>.and(other: Specification<T>): Specification<T> = AndSpec(this, other)
infix fun <T> Specification<T>.or(other: Specification<T>): Specification<T> = OrSpec(this, other)
fun <T> Specification<T>.not(): Specification<T> = NotSpec(this)


