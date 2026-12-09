package com.task.trackapplying.data.model

/** The ways the search results can be ordered. [label] is the text in the sort menu. */
enum class SearchSort(val label: String) {
    DEADLINE("Deadline"),
    COMPANY("Company A-Z"),
    RECENT("Recently applied")
}

/**
 * Filters and orders applications for the Search screen.
 * - [query] matches the company or role anywhere in the text ignoring capitals and outer spaces.
 * - [filter] is the status chip. ALL lets everything through.
 * - [sort] decides the order of what is left.
 */
fun searchApplications(
    applications: List<JobApplication>,
    query: String,
    filter: StatusFilter,
    sort: SearchSort
): List<JobApplication> {
    val needle = query.trim()
    val matches = applications.filter { app ->
        filter.matches(app) && (
                needle.isEmpty() ||
                        app.company.contains(needle, ignoreCase = true) ||
                        app.role.contains(needle, ignoreCase = true)
                )
    }
    return when (sort) {
        SearchSort.DEADLINE ->
            matches.sortedWith(compareBy<JobApplication> { it.deadline }.thenByDescending { it.id })
        SearchSort.COMPANY ->
            matches.sortedBy { it.company.lowercase() }
        SearchSort.RECENT ->
            matches.sortedWith(compareByDescending<JobApplication> { it.dateApplied }.thenByDescending { it.id })
    }
}