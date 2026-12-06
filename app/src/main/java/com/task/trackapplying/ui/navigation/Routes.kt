package com.task.trackapplying.ui.navigation

/** Every screen address in the app*/
object Routes {
    const val HOME = "home"
    const val SEARCH = "search"
    const val CV_VERSIONS = "cv_versions"
    const val STATISTICS = "statistics"
    const val SETTINGS = "settings"

    const val ARG_APPLICATION_ID = "applicationId"

    // Detail needs an id, for example detail/3
    const val DETAIL = "detail/{$ARG_APPLICATION_ID}"
    // Add/Edit has an optional id: "edit" means add new, "edit?applicationId=3" means edit application 3
    const val EDIT = "edit?$ARG_APPLICATION_ID={$ARG_APPLICATION_ID}"

    /** Value used when no id is passed, meaning "add a new application". */
    const val NO_ID = -1L

    fun detail(id: Long) = "detail/$id"
    fun edit(id: Long? = null) = if (id == null) "edit" else "edit?$ARG_APPLICATION_ID=$id"
}

/** The screens reached from the drawer. Only these allow opening the drawer by swiping. */
val TopLevelRoutes = setOf(Routes.HOME, Routes.CV_VERSIONS, Routes.STATISTICS, Routes.SETTINGS)