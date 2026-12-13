package ru.yarsu.web.domain.storage

import kotlin.math.ceil

/*!
Тип: вычисление
 */
fun <IN: Any> checkValueInCollectionsWithIgnore (value: IN?, ignore: IN? = null, collection: Collection<IN>): Boolean {
    return (value != null) && (
            collection
                .filter { it != ignore }
                .any {it == value}
            )
}

/*!
Тип: вычисление
 */
fun <IN: Any, OUT> getValueFromMap(id: OUT, storage: Map<OUT, IN>): IN? =
    storage[id]

/*!
Тип: вычисление
 */
fun <IN: Any, OUT> getAllValuesFromMap(storage: Map<OUT, IN>): List<IN> =
    storage.values.toList()

/*!
Тип: вычисление
 */
fun <IN: Any, OUT> getAllKeysFromMap(storage: Map<OUT, IN>): List<OUT> =
    storage.keys.toList()

/*!
Тип: вычисление
Функция по удалению элемента из предложенной коллекции Max<Int, Any>
Оперирует: бизнес-логика
 */
fun <IN: Any> removeValueFromMap(id: Int, storage: Map<Int, IN>) =
    storage - id

/*!
Тип: вычисление
Функция по добавлению элемента в предложенную коллекцию Max<Int, Any>
Оперирует: бизнес-логика
 */
fun <IN: Any, OUT> addValueToMap(id: OUT, element: IN, storage: Map<OUT, IN>) =
    storage + (id to element)

/*!
Тип: вычисление
 */
inline fun <K, V> Map<K, V>.nextId(
    defaultStart: Int = 1,
    selector: (K) -> Int
): Int = keys.maxOfOrNull(selector)?.plus(1) ?: defaultStart

/*!
Тип: вычисление
 */
fun <IN: Any> getValuesByIdsFromMap(ids: List<Int>, collection: Map<Int, IN>) =
    collection.filter { it.key in ids }.values

/*!
Тип: вычисление
 */
inline fun <T, R> Iterable<T>.sliceAndMap(
    pageNumber: Int,
    crossinline transform: (T) -> R
): List<R> = this
    .drop(pageNumber.coerceAtLeast(0) * INPAGE_DOP)
    .take(INPAGE_DOP)
    .map { transform(it) }

/*!
Тип: вычисление
Функция для определения количества страниц любой коллекции
Оперирует: бизнес-правила
 */
fun getPageAmount(inpage: Int, collection: Collection<*>): Int {
    return ceil(collection.size.toDouble() / inpage).toInt()
}

inline fun <T, V> Iterable<T>.filterIfNotEmpty(
    allowed: Collection<V>,
    selector: (T) -> V
): Iterable<T> = if (allowed.isEmpty()) this else filter { selector(it) in allowed }

inline fun <T, K> Iterable<T>.frequenciesBy(
    crossinline selector: (T) -> K
): Map<K, Int> = groupingBy(selector).eachCount()
