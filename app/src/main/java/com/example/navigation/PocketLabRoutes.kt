package com.example.navigation

object PocketLabRoutes {
    const val ROUTE_DASHBOARD = "dashboard"
    const val ROUTE_TOOLS = "tools"
    const val ROUTE_LIBRARY = "library"
    const val ROUTE_HISTORY = "history"
    const val ROUTE_SETTINGS = "settings"
    const val ROUTE_SEARCH = "search"
    const val ROUTE_FAVORITES = "favorites"

    const val ROUTE_TOOLS_CATEGORY = "tools/{categoryId}"
    const val ROUTE_TOOL_DETAIL = "tool/{toolId}"
    const val ROUTE_FORMULA_DETAIL = "formula/{formulaId}"
    const val ROUTE_COMPONENT_DETAIL = "component/{componentId}"
    const val ROUTE_MODULE_DETAIL = "module/{moduleId}"
    const val ROUTE_LEARN_HUB = "learn_hub"
    const val ROUTE_LEARNING_DETAIL = "learn/{learningId}"

    const val ROUTE_MEASUREMENT_LOGS = "measurements"
    const val ROUTE_MEASUREMENT_LOG_DETAIL = "measurement/{logId}"
    const val ROUTE_MEASUREMENT_LOG_CREATE = "measurement_edit"
    const val ROUTE_MEASUREMENT_LOG_EDIT = "measurement_edit/{logId}"

    fun toolsByCategory(categoryId: String) = "tools/$categoryId"
    fun toolDetail(toolId: String) = "tool/$toolId"
    fun formulaDetail(formulaId: String) = "formula/$formulaId"
    fun componentDetail(componentId: String) = "component/$componentId"
    fun moduleDetail(moduleId: String) = "module/$moduleId"
    fun learningDetail(learningId: String) = "learn/$learningId"
    fun measurementLogDetail(logId: String) = "measurement/$logId"
    fun measurementLogEdit(logId: String) = "measurement_edit/$logId"
}
