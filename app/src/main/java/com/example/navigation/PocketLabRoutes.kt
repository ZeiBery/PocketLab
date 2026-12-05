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

    fun toolsByCategory(categoryId: String) = "tools/$categoryId"
    fun toolDetail(toolId: String) = "tool/$toolId"
    fun formulaDetail(formulaId: String) = "formula/$formulaId"
    fun componentDetail(componentId: String) = "component/$componentId"
    fun moduleDetail(moduleId: String) = "module/$moduleId"
}
