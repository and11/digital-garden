**co-authored by gemini**


## Зачем здесь КНФ?

Классический паттерн Specification позволяет собирать сложные правила из простых предикатов, но порождает **проблему потери контекста при логировании ошибок**:

Представьте дерево `A OR (B AND C)`. Если при проверке объекта внутри правой ветки упала листовая спецификация `C` (например, проверка размера), её **нельзя** сразу залогировать как причину отказа — соседняя ветка `A` ещё может вернуть `true`, и правило в целом пройдёт. Если же в итоге упадут обе ветки, останется набор разрозненных сбоев из глубин дерева, из которого непонятно, что именно стало достаточной причиной отказа.

Компиляция в КНФ переводит произвольное дерево спецификаций (включая вложенные `NOT`) в **плоский массив глобальных инвариантов** (`CnfFormula` = `List<Clause>`):

1. **Каждый элемент массива (`Clause`) обязателен.** На верхнем уровне больше нет `OR`-развилок — чтобы объект прошёл проверку, должны выполниться **все** дизъюнкты списка.
2. **Мгновенный вердикт с полным контекстом.** Как только не сработал первый же `Clause`, мы на 100% уверены, что вся формула ложна. Никакая другая ветка её не спасёт.
3. **Плоский список вместо дерева.** Внутри проваленного `Clause` нет вложенных скобок и отрицаний над группами — только плоский список атомарных условий (`Literal`), ни одно из которых не выполнилось.

> **Итог:** Вместо отладки дерева при отказе мы получаем чёткий однострочный факт: *«Объект не прошёл проверку, так как не выполнилось ни одно условие из плоского списка: `[L1, L2, L3]`»*.

---

## Пример использования

```kotlin
data class OrderRequest(
    val user: String,
    val isVerified: Boolean,
    val isAlcohol: Boolean,
    val age: Int,
    val isCardPayment: Boolean,
    val bonusBalance: Int
)

fun example() {
    val isVerified = Specification<OrderRequest>("user is verified") { it.isVerified }
    val isAlcohol = Specification<OrderRequest>("item is alcohol") { it.isAlcohol }
    val isUnderage = Specification<OrderRequest>("user is underage") { it.age < 18 }
    val isCardPayment = Specification<OrderRequest>("card payment") { it.isCardPayment }
    val hasEnoughBonus = Specification<OrderRequest>("bonus >= 100") { it.bonusBalance >= 100 }

    // Исходное дерево с вложенным отрицанием и OR-ветками
    val checkoutRule = isVerified
        .and((isAlcohol and isUnderage).not())
        .and(isCardPayment or hasEnoughBonus)

    // Компиляция в плоский массив глобальных инвариантов (Clause)
    val cnfRule = CnfSpec(checkoutRule) { request, failedClause ->
        println("Rejected '${request.user}'. None of the required alternatives matched: [${failedClause.literals.joinToString()}]")
    }

    val request = OrderRequest(
        user = "Alex",
        isVerified = true,
        isAlcohol = true,
        age = 16,
        isCardPayment = true,
        bonusBalance = 0
    )

    cnfRule.isSatisfiedBy(request) // -> false
}
```

**Вывод:**
```text
Rejected 'Alex'. None of the required alternatives matched: [NOT (item is alcohol), NOT (user is underage)]
```

---

## Архитектурные гарантии

* **Инвариант на уровне типов:** `CnfFormula` состоит из `List<Clause>`, а `Clause` — строго из `List<Literal>` (`Positive` или `Negative`). Ненормализованные узлы (`AndSpec`, `OrSpec`, `NotSpec`) не могут попасть в результат на уровне системы типов.
* **Детерминированная редукция:** `CnfCompiler` выполняет только два математически эквивалентных шага: проталкивание отрицаний до листьев (NNF по законам де Моргана) и раскрытие дистрибутивности `OR` над `AND`.
* **Совместимость с формальными спецификациями:** Отсутствие эвристик при преобразовании позволяет напрямую переносить и верифицировать те же предикаты и инварианты в **Quint**.
    