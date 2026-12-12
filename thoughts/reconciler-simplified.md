## Что такое реконсайлер

В рассуждениях буду отталкиваться от модели, описанной в заметке [наивное определение k8s оператора](/thoughts/k8s-operator-naive-definition.md)

Как было ранее отмечено:

... *контроллер домена - это FSM, где состояние представлено в Read Model, а **реконсайлер** выполняет роль функции переходов.* ...

... *...ставят себе задачей приведение этой системы к тому виду, в котором она (система) описана в ресурсе. Эти сервисы принято называть **реконсайлер** ...*

Таким образом, реконсайлер можно рассматривать как чистую функцию переходов, без состояния. Входные данные функции - модель "мира" (WorldModel), т.е. состояние модели в доменном контексте, которому принадлежит реконсайлер. На этом слое абстракции есть чистая доменная модель, а CRD, ReadModel (кэши) и прочие радости появляются уровнем дальше - в следующем слое 'гексагональной луковицы". 

Чтобы реконсайлер мог выполнить задачу приведения модели к нужному состоянию, он должен:
1. обладать информацией о текущем состоянии модели
2. обладать информацией о целевом состоянии модели
3. иметь механизмы воздействия на систему

Чтобы реконсайлер мог быть чистой функцией, мне необходимо вписать целевое и текущее состояния модели в структуру WorldModel.

Разумеется, я не буду использовать понятия "целевой" и "текущий" в описании WorldModel, а вместо этого попытаюсь посмотреть на предметную область сверху, и представить эти два понятия в модели мира более естественным образом.

Возьмем самый простой пример - k8s контроллер, задачей которого является следить за состоянием какого-то внешнего сервиса, координаты которого описаны в спецификации ресурса (resource.spec), и это состояние своевременно отражать в секции статуса данного ресурса (resource.status). 

```yaml
metadata
  kind: MyRemoteObject
spec:
  objectAddress: ..
status:
  objectState: ...
```

Тогда стейт можно было бы вписать в картину мира самым примитивным образом

```kotlin

data class ResourceData ( .. ) 
data class ResourceState   ( .. )

data class WorldModel (
  val resourceAddress: ResourceAddress,
  ...
  val activeObservations: Map<ResourceAddress, ResourceData>
  val reportedResourceStatus: String?= null
)

```


Итак, сформулировав состояние как часть параметров входной модели реконсайлера, можно 
сформулировать задачу реконсайлера следующим образом:

1. проанализировать WorldModel и решить - консистентна она или нет. Я буду использовать термин "сходимость" (convergence) как свойство модели. Таким образом, если модель "сошлась" (converged) - значит желаемое состояние и текущее состояние полностью эквивалентны. 
2. если модель не сошлась, реконсайлер должен выполнить необходимые для обеспечения сходимости модели действия. Я буду использовать термин intentions для описания доступных для реконсайлера действий
3. реконсайлер завершает работу, возвращая информацию о состоянии модели - Converged (модель сошлась, никаких действий не нужнопредпринимать), StabilizationWaiting (в модели идет какой-то переходнй процесс, потребуется еще один цикл реконсиляции).

Для анализа модели мира я использую [specification pattern](/notes/ddd-specification-pattern.md), а для для описания доступных intentions - простой интерфейс 

```kotlin
interface Intentions {
  fun reportResourceStatus( status: String)
  fun startObservingResource( address: ResourceAddress )
  fun stopObservingResource( address: ResourceAddress )
}
```

Информация о том, кто и каким образом будет вытаскивать данные о состоянии данного ресурса, вне зоны ответственности реконсайлера. Это вопрос интеграции, и при формировании WorldModel тот сервис, который отвечает за коммуникации с внешней системой, дополняет модель мира данными о состоянии ресурсов, за которыми он наблюдает

Итак, в результате реконсайлер выглядит следующим образом

```kotlin
sealed class ReconciliationResult<T> {
  ...
  data object Converged : ReconciliationResult<Nothing>()
  data class StabilizationWaiting<T>(val payload: T ) : ReconciliationResult<T>())
}

fun<T> reconcile(model: WorldModel, intentions: Intentions) : ReconciliationResult<T>

```

Такая формулировка функции противоречит моему утверждению о ее чистоте. Тут вроде как есть сайдэффект в лице intentions. Это противоречие легко разрешить, если Intentions вместо интерфейса выразить например через command pattern, и сделать так, чтобы реконсайлер возвращал множество команд, которые необходимы для перевода модели в converged состояние.  В моем случае происходит примерно то же самое, т.к. реализация интерфейса - lazy и все действия выполняются в конце цикла реконсайла. Возможно я вернусь к функции с одним аргументом в дальнейшем, но пока я решил немного упростить реализацию реконсайлера, тем более что из этого представления легко сделать вот такой вариант:

```kotlin
sealed class IntentionCommand { 
  data class StartObservingResource(
     val address: ResourceAddress) : IntentionCommand() 
  ...
}

class IntentionsViaCommandPattern : Intentions {
  val commands = mutableListOf<IntentionCommand>()
  fun startObservingResource( address: ResourceAddress ){
    commands.add(StartObservingResource(address))
  }
}

class ResultWIntentions<T>(
  val commands: List<IntentionCommand>,
  val payload: T) 
  
class PureFunctionReconciler<T>(
  val delegate: (WorldModel, Intentions) -> ReconciliationResult<T>
) { 
  fun reconcile(model: WorldModel) : ReconciliationResult<ResultWIntentions<T>> {
    val commands = IntentionsViaCommandPattern()
    delegate(model, commands)
    ...
  }
}

```

Как может быть реализован реконсайлер я покажу на примере [TODO](/lab/reconcilers-revisited/README.md)