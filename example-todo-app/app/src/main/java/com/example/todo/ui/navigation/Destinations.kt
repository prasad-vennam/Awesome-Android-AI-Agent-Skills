package com.example.todo.ui.navigation

/**
 * Global definitions of navigation destination IDs and path generator functions.
 */
object Destinations {
    const val TASK_LIST = "task_list"
    const val TASK_DETAIL = "task_detail/{taskId}"
    const val STATISTICS = "statistics"

    const val NAV_ARG_TASK_ID = "taskId"

    fun taskDetailRoute(taskId: String): String {
        return "task_detail/$taskId"
    }
}
