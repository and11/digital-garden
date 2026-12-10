package io.github.and11.guarden.specs


object CnfCompiler {

    /**
     * Выделяем подмножество типов, на которых мы строим CNF, тем самым
     * используем компилятор как гарант того, что в Cnf будет использовано только данное подмножествоы
     */
    sealed interface Literal<T> : Specification<T> {
        data class Positive<T>(val spec: Specification<T>) : Literal<T> {
            override fun isSatisfiedBy(candidate: T): Boolean = spec.isSatisfiedBy(candidate)
            override fun toString(): String = spec.toString()
        }

        data class Negative<T>(val spec: Specification<T>) : Literal<T> {
            override fun isSatisfiedBy(candidate: T): Boolean = !spec.isSatisfiedBy(candidate)
            override fun toString(): String = "NOT ($spec)"
        }
    }

    fun <T> compile(spec: Specification<T>): CnfFormula<T> {
        val nnf = pushNegations(spec)
        val clauses = distributeOr(nnf).map { Clause(it) }
        return CnfFormula(clauses)
    }

    // Шаг 1: Приведение к негативной нормальной форме (NNF)
    // Инвариант: на выходе отсутствуют NotSpec, все отрицания упакованы в Literal.Negative
    private fun <T> pushNegations(spec: Specification<T>): Specification<T> = when (spec) {
        is AndSpec -> AndSpec(pushNegations(spec.left), pushNegations(spec.right))
        is OrSpec -> OrSpec(pushNegations(spec.left), pushNegations(spec.right))
        is NotSpec -> when (val inner = spec.inner) {
            is NotSpec -> pushNegations(inner.inner)
            is AndSpec -> OrSpec(pushNegations(NotSpec(inner.left)), pushNegations(NotSpec(inner.right)))
            is OrSpec -> AndSpec(pushNegations(NotSpec(inner.left)), pushNegations(NotSpec(inner.right)))
            is Literal.Positive -> Literal.Negative(inner.spec)
            is Literal.Negative -> Literal.Positive(inner.spec)
            else -> Literal.Negative(inner)
        }
        is Literal -> spec
        else -> Literal.Positive(spec)
    }

    // Шаг 2: Применение дистрибутивности (A ∧ B) ∨ C ≡ (A ∨ C) ∧ (B ∨ C)
    // Инвариант: на входе NNF, на выходе List<List<Literal<T>>> (КНФ)
    private fun <T> distributeOr(nnf: Specification<T>): List<List<Literal<T>>> = when (nnf) {
        is AndSpec -> distributeOr(nnf.left) + distributeOr(nnf.right)
        is OrSpec -> {
            val left = distributeOr(nnf.left)
            val right = distributeOr(nnf.right)
            left.flatMap { l -> right.map { r -> l + r } }
        }
        is Literal -> listOf(listOf(nnf))
        else -> error("Unreachable: NNF invariant violated by $nnf")
    }


    /**
     * Original specification being transformed into CNF form + calling lambda on first
     * "isn't satisfied" clause
     */
    class CnfSpec<T>(
        rootSpec: Specification<T>,
        private val onFailedClause: (T, Clause<T>) -> Unit = { _, _ -> }
    ) : Specification<T> {
        private val formula: CnfFormula<T> = CnfCompiler.compile(rootSpec)

        private fun isSatisfiedBy(candidate: T, onFailedClause: (T, Clause<T>) -> Unit): Boolean {
            for (clause in formula.clauses) {
                if (!clause.isSatisfiedBy(candidate)) {
                    onFailedClause(candidate, clause)
                    return false
                }
            }
            return true
        }


        override fun isSatisfiedBy(candidate: T): Boolean = isSatisfiedBy(candidate, onFailedClause)
        override fun toString(): String {
            return "CnfSpec(formula=$formula)"
        }
    }

    data class Clause<T>(val literals: List<Literal<T>>) : Specification<T> {
        override fun isSatisfiedBy(candidate: T): Boolean = literals.any { it.isSatisfiedBy(candidate) }
        override fun toString(): String = literals.joinToString(" OR ")
    }

    data class CnfFormula<T>(val clauses: List<Clause<T>>)

}
