package com.vasko.vastur.presentation.navigation

import android.os.Bundle
import com.vasko.vastur.domain.model.RouteCriteria

private const val KEY_CITY = "city"
private const val KEY_THEMES = "themes"
private const val KEY_TRANSPORT = "transport"

fun criteriaToBundle(criteria: RouteCriteria): Bundle {
    val bundle = Bundle()
    bundle.putString(KEY_CITY, criteria.city)
    bundle.putStringArrayList(KEY_THEMES, ArrayList(criteria.themes))
    bundle.putString(KEY_TRANSPORT, criteria.transport)
    return bundle
}

fun criteriaFromBundle(bundle: Bundle?): RouteCriteria {
    if (bundle == null) return RouteCriteria()

    val themes = bundle.getStringArrayList(KEY_THEMES) ?: emptyList()
    return RouteCriteria(
        city = bundle.getString(KEY_CITY) ?: "",
        themes = themes.toSet(),
        transport = bundle.getString(KEY_TRANSPORT)
    )
}
