package com.example.sk.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Service(
    val id: Long,
    val name: String,
    val description: String,
    val durationMinutes: Int,
    val price: Int,
)

@Serializable
data class Master(
    val id: Long,
    val name: String,
    val specialization: String,
    val rating: Double,
    val serviceIds: List<Long>,
)

@Serializable
data class TimeSlot(
    val time: String,
    val available: Boolean,
)

@Serializable
data class CreateAppointmentRequest(
    val serviceId: Long,
    val masterId: Long,
    val clientName: String,
    val clientPhone: String,
    val date: String,
    val time: String,
)

@Serializable
data class Appointment(
    val id: Long,
    val serviceId: Long,
    val serviceName: String,
    val masterId: Long,
    val masterName: String,
    val clientName: String,
    val clientPhone: String,
    val date: String,
    val time: String,
    val price: Int,
)

@Serializable
data class RegisterRequest(
    val name: String,
    val phone: String,
    val password: String,
)

@Serializable
data class LoginRequest(
    val phone: String,
    val password: String,
)

@Serializable
data class User(
    val id: Long,
    val name: String,
    val phone: String,
)

@Serializable
data class ErrorResponse(val message: String)
