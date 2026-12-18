package com.isetr.tp5app.repository

import com.isetr.tp5app.Model.Etudiant
import com.isetr.tp5app.Model.EtudiantApi
import retrofit2.Response

class EtudiantRepository(private val api: EtudiantApi) {
    suspend fun getEtudiants(): Response<List<Etudiant>> = api.getEtudiants()

    suspend fun addEtudiant(etudiant: Etudiant): Response<Etudiant> = api.addEtudiant(etudiant)

    suspend fun updateEtudiant(etudiant: Etudiant): Response<Unit> = api.updateEtudiant(etudiant)

    suspend fun deleteEtudiant(cin: Int): Response<Unit> = api.deleteEtudiant(cin)
}
