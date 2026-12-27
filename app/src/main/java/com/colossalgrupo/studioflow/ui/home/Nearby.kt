package com.colossalgrupo.studioflow.ui.home

/** Até onde um local conta como "perto". */
const val NEARBY_RADIUS_METERS = 50_000f

/**
 * Separa os locais em perto e longe, cada grupo do mais próximo ao mais distante.
 * Sem [origin] não há como medir, então todos contam como perto.
 */
fun <T> splitByDistance(
    items: List<T>,
    origin: Boolean,
    distance: (T) -> Float?
): Pair<List<T>, List<T>> {
    val sorted = items.sortedBy { distance(it) ?: Float.MAX_VALUE }
    if (!origin) return sorted to emptyList()
    return sorted.partition { (distance(it) ?: Float.MAX_VALUE) <= NEARBY_RADIUS_METERS }
}
