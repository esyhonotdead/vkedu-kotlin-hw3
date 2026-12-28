package com.vasko.vastur.domain.model

data class RouteSearchRequest(
    val city: String?,
    val name: String?,
    val tags: List<String>
) {
    val isCityOnly: Boolean
        get() = city != null && name == null && tags.isEmpty()
}
