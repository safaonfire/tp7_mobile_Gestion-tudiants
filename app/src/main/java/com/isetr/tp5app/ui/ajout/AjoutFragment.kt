package com.isetr.tp5app.ui.ajout

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.isetr.tp5app.Model.Etudiant
import com.isetr.tp5app.R
import com.isetr.tp5app.databinding.FragmentAjoutBinding
import com.isetr.tp5app.viewModel.EtudiantViewModel

class AjoutFragment : Fragment() {

    private var _binding: FragmentAjoutBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EtudiantViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAjoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.boutonAjouter.setOnClickListener {
            val cinText = binding.etCin.text.toString().trim()
            val nom = binding.etNom.text.toString().trim()
            val prenom = binding.etPrenom.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val classe = binding.etClasse.text.toString().trim()

            if (cinText.isEmpty() || nom.isEmpty() || prenom.isEmpty() || email.isEmpty() || classe.isEmpty()) {
                Toast.makeText(requireContext(), "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val cin = cinText.toIntOrNull()
            if (cin == null) {
                Toast.makeText(requireContext(), "Le CIN doit être un nombre valide", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.addNewEtudiant(
                Etudiant(
                    cin = cin,
                    nom = nom,
                    prenom = prenom,
                    email = email,
                    classe = classe
                )
            )
        }

        viewModel.addResult.observe(viewLifecycleOwner) { created ->
            if (created != null) {
                Toast.makeText(requireContext(), "Étudiant ajouté avec succès", Toast.LENGTH_SHORT).show()
                binding.etCin.text?.clear()
                binding.etNom.text?.clear()
                binding.etPrenom.text?.clear()
                binding.etEmail.text?.clear()
                binding.etClasse.text?.clear()
                findNavController().navigate(R.id.action_ajoutEtudiantFragnent2_to_listeEtudiantFragment2)
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { msg ->
            if (!msg.isNullOrEmpty()) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}