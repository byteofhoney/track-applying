package com.task.trackapplying.data.model

/**
 * The filter chips shown on Home and Search.
 * ALL has no status, so it matches everything. The others match one status only.
 * (Saved and Rejected applications show up under All, as in the design.)
 */
enum class StatusFilter(val label: String, private val status: ApplicationStatus?) {
    ALL("All", null),
    APPLIED("Applied", ApplicationStatus.APPLIED),
    INTERVIEW("Interview", ApplicationStatus.INTERVIEW),
    OFFER("Offer", ApplicationStatus.OFFER);

    /** True if [application] should be shown under this filter. */
    fun matches(application: JobApplication): Boolean =
        status == null || application.status == status
}