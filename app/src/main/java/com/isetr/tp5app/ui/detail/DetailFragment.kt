package com.isetr.tp5app.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.isetr.tp5app.EtudiantApplication
import com.isetr.tp5app.Model.Etudiant
import com.isetr.tp5app.Model.RetrofitInstance
import com.isetr.tp5app.databinding.FragmentDetailBinding
import com.isetr.tp5app.repository.EtudiantRepository
import com.isetr.tp5app.viewModel.EtudiantViewModel
import com.isetr.tp5app.viewModel.EtudiantViewModelFactory

class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EtudiantViewModel by activityViewModels {
        val repo = (requireActivity().application as? EtudiantApplication)?.repository
            ?: EtudiantRepository(RetrofitInstance.api)
        EtudiantViewModelFactory(repo)
    }

    private var currentEtudiant: Etudiant? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.selectedEtudiant.observe(viewLifecycleOwner) { etudiant ->
            currentEtudiant = etudiant
            if (etudiant != null) {
                binding.etIdentifiant.setText(etudiant.cin.toString())
                binding.etNom.setText(etudiant.nom)
                binding.etPrenom.setText(etudiant.prenom)
                binding.etClasse.setText(etudiant.classe)
                binding.etEmail.setText(etudiant.email)
            }
        }

        viewModel.actionSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                Toast.makeText(requireContext(), "Opération réussie", Toast.LENGTH_SHORT).show()
                viewModel.resetActionSuccess()
                findNavController().popBackStack()
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            if (!error.isNullOrBlank()) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnUpdate.setOnClickListener {
            val base = currentEtudiant ?: return@setOnClickListener
            val updated = base.copy(
                nom = binding.etNom.text.toString().trim(),
                prenom = binding.etPrenom.text.toString().trim(),
                classe = binding.etClasse.text.toString().trim(),
                email = binding.etEmail.text.toString().trim()
            )
            viewModel.updateEtudiant(updated)
        }

        binding.btnDelete.setOnClickListener {
            val cin = currentEtudiant?.cin ?: return@setOnClickListener
            viewModel.deleteEtudiant(cin)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
