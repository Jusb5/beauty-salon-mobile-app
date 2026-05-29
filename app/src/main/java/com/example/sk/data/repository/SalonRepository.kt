package com.example.sk.data.repository

import com.example.sk.data.api.ApiClient
import com.example.sk.data.model.Appointment
import com.example.sk.data.model.CreateAppointmentRequest
import com.example.sk.data.model.LoginRequest
import com.example.sk.data.model.Master
import com.example.sk.data.model.RegisterRequest
import com.example.sk.data.model.Service
import com.example.sk.data.model.TimeSlot
import com.example.sk.data.model.User
import retrofit2.HttpException
import java.io.IOException

class SalonRepository {
    private val api = ApiClient.salonApi

    suspend fun register(name: String, phone: String, password: String): Result<User> =
        safeCall { api.register(RegisterRequest(name, phone, password)) }

    suspend fun login(phone: String, password: String): Result<User> =
        safeCall { api.login(LoginRequest(phone, password)) }

    suspend fun getServices(): Result<List<Service>> = safeCall { api.getServices() }

    suspend fun searchServices(query: String): Result<List<Service>> =
        safeCall { api.searchServices(query) }

    suspend fun getMasters(serviceId: Long): Result<List<Master>> =
        safeCall { api.getMasters(serviceId) }

    suspend fun getTimeSlots(masterId: Long, serviceId: Long, date: String): Result<List<TimeSlot>> =
        safeCall { api.getTimeSlots(masterId, serviceId, date) }

    suspend fun getAppointments(phone: String): Result<List<Appointment>> =
        safeCall { api.getAppointments(phone) }

    suspend fun createAppointment(request: CreateAppointmentRequest): Result<Appointment> =
        safeCall { api.createAppointment(request) }

    suspend fun cancelAppointment(id: Long): Result<Unit> =
        safeCall { api.cancelAppointment(id) }

    private suspend inline fun <T> safeCall(block: () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: IOException) {
            Result.failure(NetworkException(e))
        } catch (e: HttpException) {
            Result.failure(ServerException(e.code(), e.message()))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class NetworkException(cause: Throwable) : Exception("Ошибка сети", cause)
class ServerException(val code: Int, message: String?) : Exception(message ?: "Ошибка сервера")
