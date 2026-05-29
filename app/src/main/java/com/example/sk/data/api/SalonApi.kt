package com.example.sk.data.api

import com.example.sk.data.model.Appointment
import com.example.sk.data.model.CreateAppointmentRequest
import com.example.sk.data.model.LoginRequest
import com.example.sk.data.model.Master
import com.example.sk.data.model.RegisterRequest
import com.example.sk.data.model.Service
import com.example.sk.data.model.TimeSlot
import com.example.sk.data.model.User
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface SalonApi {
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): User

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): User

    @GET("api/services")
    suspend fun getServices(): List<Service>

    @GET("api/services/search")
    suspend fun searchServices(@Query("q") query: String): List<Service>

    @GET("api/masters")
    suspend fun getMasters(@Query("serviceId") serviceId: Long): List<Master>

    @GET("api/slots")
    suspend fun getTimeSlots(
        @Query("masterId") masterId: Long,
        @Query("serviceId") serviceId: Long,
        @Query("date") date: String,
    ): List<TimeSlot>

    @GET("api/appointments")
    suspend fun getAppointments(@Query("phone") phone: String): List<Appointment>

    @POST("api/appointments")
    suspend fun createAppointment(@Body request: CreateAppointmentRequest): Appointment

    @DELETE("api/appointments/{id}")
    suspend fun cancelAppointment(@Path("id") id: Long)
}
