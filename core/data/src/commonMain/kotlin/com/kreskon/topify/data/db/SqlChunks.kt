package com.kreskon.topify.data.db

/**
 * The longest list one `IN (:list)` gets: SQLite before 3.32, on Android 8 to 11 (minSdk 26),
 * refuses a statement with more than 999 variables.
 */
internal const val SQL_IN_CHUNK = 900

/** [query] over [ids] a piece at a time ([SQL_IN_CHUNK]), its results in the same order. */
internal inline fun <T> inChunks(
    ids: List<String>,
    query: (List<String>) -> List<T>,
): List<T> = ids.chunked(SQL_IN_CHUNK).flatMap { query(it) }
