package com.vasko.vastur.domain.model

data class RouteCriteria(
    val city: String = "",
    val themes: Set<String> = emptySet(),
    val transport: String? = null
) {
    val tags: List<String>
        get() = themes.toList() + listOfNotNull(transport)

    fun isEmpty(): Boolean = city.isBlank() && tags.isEmpty()
}
