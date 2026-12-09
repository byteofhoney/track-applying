package com.task.trackapplying.ui.cv

const val MAX_CV_NAME_LENGTH = 40
const val MAX_CV_NOTE_LENGTH = 200

/**
 * Checks a CV version name and returns an error message or null if name is fine.
 * [otherNames] are the names of the OTHER CV versions, so a CV can keep its own name when edited.
 */
fun validateCvName(name: String, otherNames: List<String>): String? {
    val trimmed = name.trim()
    return when {
        trimmed.isEmpty() -> "Please enter a name"
        trimmed.length > MAX_CV_NAME_LENGTH -> "Name is too long (max $MAX_CV_NAME_LENGTH characters)"
        otherNames.any { it.trim().equals(trimmed, ignoreCase = true) } -> "A CV version with this name already exists"
        else -> null
    }
}

/** The "used in" line on a CV card, for example "Used in 4 applications". */
fun usageLabel(count: Int): String = when (count) {
    0 -> "Not used yet"
    1 -> "Used in 1 application"
    else -> "Used in $count applications"
}

/** The message in the delete dialog. It says what will happen to applications that use this CV. */
fun deleteWarning(name: String, usageCount: Int): String = when (usageCount) {
    0 -> "\"$name\" will be removed. This cannot be undone."
    1 -> "1 application uses \"$name\". It will be kept but will show \"No CV linked\". This cannot be undone."
    else -> "$usageCount applications use \"$name\". They will be kept but will show \"No CV linked\". This cannot be undone."
}