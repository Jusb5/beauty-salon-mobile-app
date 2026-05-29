package com.example.sk.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object LoginRoute

@Serializable
data object RegisterRoute

@Serializable
data object ServicesRoute

@Serializable
data class MastersRoute(val serviceId: Long)

@Serializable
data class BookingRoute(val serviceId: Long, val masterId: Long)

@Serializable
data object AppointmentsRoute
