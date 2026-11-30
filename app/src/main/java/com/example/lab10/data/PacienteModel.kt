package com.example.lab10.data

import com.google.gson.annotations.SerializedName

data class PacienteModel(
    @SerializedName("id")
    var id: Int,
    @SerializedName("nombres")
    var nombres: String,
    @SerializedName("apellidos")
    var apellidos: String,
    @SerializedName("dni")
    var dni: String,
    @SerializedName("telefono")
    var telefono: String,
    @SerializedName("fecha_nacimiento")
    var fecha_nacimiento: String
)