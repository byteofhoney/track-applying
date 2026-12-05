package com.task.trackapplying.data.model

/** Where an application currently stands. [label] is the text on screen. */
enum class ApplicationStatus(val label: String) {
    SAVED("Saved"),
    APPLIED("Applied"),
    INTERVIEW("Interview"),
    OFFER("Offer"),
    REJECTED("Rejected")
}