package com.vasko.vastur.domain.model

data class Walk(
    val id: Int,
    val routeId: Int,
    val participantsCount: Int,
    val participantsLimit: Int,
    val meetingPlace: String,
    val startsAt: String
)
