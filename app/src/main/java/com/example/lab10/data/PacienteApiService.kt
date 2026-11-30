package com.example.lab10.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface PacienteApiService {

    @GET("paciente")
    suspend fun selectPacientes(): ArrayList<PacienteModel>

    @GET("paciente/{id}")
    suspend fun selectPaciente(@Path("id") id: String): Response<PacienteModel>

    @POST("paciente")
    suspend fun insertPaciente(@Body paciente: PacienteModel): Response<PacienteModel>

    @PUT("paciente/{id}")
    suspend fun updatePaciente(@Path("id") id: String, @Body paciente: PacienteModel): Response<PacienteModel>

    @DELETE("paciente/{id}")
    suspend fun deletePaciente(@Path("id") id: String): Response<PacienteModel>
}