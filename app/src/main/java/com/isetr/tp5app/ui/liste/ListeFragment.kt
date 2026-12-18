package com.isetr.tp5app.ui.liste

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.isetr.tp5app.R
import com.isetr.tp5app.databinding.FragmentListeBinding
import com.isetr.tp5app.viewModel.EtudiantViewModel

class ListeFragment : Fragment() {

    private var _binding: FragmentListeBinding? = null
    private val binding get() = _binding!!

    private val etudiantViewModel: EtudiantViewModel by activityViewModels()
    private lateinit var etudiantAdapter: EtudAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListeBinding.inflate(inflater, container, false)
        val root: View = binding.root
        val textView: TextView? = binding.textListe
        textView?.text = "Liste des Etudiants"
        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fillRecyclerView()
        observeLiveData()
    }

        private fun observeLiveData() {
            // Observation des données (RecyclerView)
            etudiantViewModel.etudiants.observe(viewLifecycleOwner, Observer { etudiants ->
                etudiantAdapter.updateList(etudiants)
                // Si on a des données, on affiche la liste et on masque le texte d'erreur
                if (etudiants.isNotEmpty()) {
                    binding.recyclerView.visibility = View.VISIBLE
                    binding.textError.visibility = View.GONE
                } else if (etudiantViewModel.errorMessage.value == null) {
                    // Si la liste est vide, afficher le message "Aucun étudiant trouvé"
                    binding.textError.text = "Aucun etudiant trouve."
                }
            })
            binding.textError.visibility = View.VISIBLE
            binding.recyclerView.visibility = View.GONE
            // Observation des messages d'erreur
            etudiantViewModel.errorMessage.observe(viewLifecycleOwner, Observer { errorMsg ->
                if (errorMsg != null) {
                    binding.textError.text = errorMsg
                    binding.textError.visibility = View.VISIBLE
                    binding.recyclerView.visibility = View.GONE
                } else { // Masquer le texte d'erreur si l'erreur a été effacée
                    binding.textError.visibility = View.GONE

                }

            })}

    private fun fillRecyclerView() {


        val recyclerView: RecyclerView = binding.recyclerView
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.setHasFixedSize(true)

         etudiantAdapter = EtudAdapter(
            etudiants = mutableListOf(),
            onItemClicked = { etudiant ->
                etudiantViewModel.selectEtudiant(etudiant)
                findNavController().navigate(R.id.action_liste_to_detail)
            }
        )
        recyclerView.adapter = etudiantAdapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}