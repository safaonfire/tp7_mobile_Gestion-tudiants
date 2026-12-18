package com.isetr.tp5app.Model

import com.google.gson.annotations.SerializedName


data class Etudiant(
    val cin: Int,
    val nom: String,
    val prenom: String,
    @SerializedName("mail") val email: String,
    val password: String = "",
    val classe: String

)
