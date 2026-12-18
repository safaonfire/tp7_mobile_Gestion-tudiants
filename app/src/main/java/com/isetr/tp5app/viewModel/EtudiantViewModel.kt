package com.isetr.tp5app.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isetr.tp5app.Model.Etudiant
import com.isetr.tp5app.repository.EtudiantRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class EtudiantViewModel(
    private val repository: EtudiantRepository
) : ViewModel() {

    private val _etudiants = MutableLiveData<MutableList<Etudiant>>()
    val etudiants: LiveData<MutableList<Etudiant>> = _etudiants

    // Stocker l'étudiant sélectionné
    private val _selectedEtudiant = MutableLiveData<Etudiant?>()
    val selectedEtudiant: LiveData<Etudiant?> = _selectedEtudiant

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _addResult = MutableLiveData<Etudiant?>()
    val addResult: LiveData<Etudiant?> = _addResult

    // Indique si la mise à jour ou la suppression a réussi (pour déclencher la navigation vers la liste)
    private val _actionSuccess = MutableLiveData<Boolean>()
    val actionSuccess: LiveData<Boolean> = _actionSuccess

    init {
        getAllEtudiants()
    }

    fun selectEtudiant(etudiant: Etudiant) {
        _selectedEtudiant.value = etudiant
    }

    fun resetActionSuccess() {
        _actionSuccess.value = false
    }

    // Effectue l'appel API pour ajouter un nouvel étudiant
    fun addNewEtudiant(newEtudiant: Etudiant) {
        _errorMessage.postValue(null)
        _addResult.postValue(null)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = repository.addEtudiant(newEtudiant)
                if (response.isSuccessful && response.body() != null) {
                    val createdEtudiant = response.body()
                    _addResult.postValue(createdEtudiant)
                    // Après l'ajout, on rafraîchit la liste pour inclure le nouvel étudiant
                    getAllEtudiants()
                } else {
                    val errorMsg = "Erreur lors de l'ajout (Code: ${response.code()})."
                    _errorMessage.postValue(errorMsg)
                    _addResult.postValue(null)
                    Log.e("API_CALL", errorMsg)
                }
            } catch (e: Exception) {
                val errorMsg = "Erreur réseau lors de l'ajout."
                _errorMessage.postValue(errorMsg)
                _addResult.postValue(null)
                Log.e("API_CALL", "Erreur réseau/parsing (POST): ${e.message}", e)
            }
        }
    }

    fun getAllEtudiants() {
        _errorMessage.postValue(null)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = repository.getEtudiants()
                val errorMsg = "Erreur de serveur: ${response.code()}"
                if (response.isSuccessful && response.body() != null) {
                    val etudiantsList = response.body()!!
                    if (etudiantsList.isNotEmpty()) {
                        Log.d("API_CALL", "liste étudiant trouvée.")
                        _etudiants.postValue(etudiantsList.toMutableList())
                        _errorMessage.postValue(null)
                    } else {
                        Log.d("API_CALL", "Aucun etudiant trouve.")
                        _etudiants.postValue(mutableListOf())
                        _errorMessage.postValue("Aucun etudiant trouve.")
                    }
                } else {
                    _errorMessage.postValue(errorMsg)
                    _etudiants.postValue(mutableListOf())
                    Log.e("API_CALL", errorMsg)
                }
            } catch (e: Exception) {
                val errorMsg = "Erreur de connexion. Verifiez l'URL de l'API."
                _errorMessage.postValue(errorMsg)
                _etudiants.postValue(mutableListOf())
                Log.e("API_CALL", "Erreur reseau/parsing: ${e.message}", e)
            }
        }
    }

    // Met à jour un étudiant existant
    fun updateEtudiant(updatedEtudiant: Etudiant) {
        _errorMessage.postValue(null)
        _actionSuccess.postValue(false)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = repository.updateEtudiant(updatedEtudiant)
                if (response.isSuccessful) {
                    _selectedEtudiant.postValue(updatedEtudiant)
                    _actionSuccess.postValue(true)
                    getAllEtudiants()
                } else {
                    val errorMsg = "Erreur lors de la mise à jour (Code: ${response.code()})."
                    _errorMessage.postValue(errorMsg)
                    Log.e("API_CALL", errorMsg)
                }
            } catch (e: Exception) {
                val errorMsg = "Erreur réseau lors de la mise à jour."
                _errorMessage.postValue(errorMsg)
                Log.e("API_CALL", "Erreur réseau/parsing (PUT): ${e.message}", e)
            }
        }
    }

    // Supprime un étudiant par son CIN
    fun deleteEtudiant(cin: Int) {
        _errorMessage.postValue(null)
        _actionSuccess.postValue(false)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = repository.deleteEtudiant(cin)
                if (response.isSuccessful) {
                    _selectedEtudiant.postValue(null)
                    _actionSuccess.postValue(true)
                    getAllEtudiants()
                } else {
                    val errorMsg = "Erreur lors de la suppression (Code: ${response.code()})."
                    _errorMessage.postValue(errorMsg)
                    Log.e("API_CALL", errorMsg)
                }
            } catch (e: Exception) {
                val errorMsg = "Erreur réseau lors de la suppression."
                _errorMessage.postValue(errorMsg)
                Log.e("API_CALL", "Erreur réseau/parsing (DELETE): ${e.message}", e)
            }
        }
    }
}
