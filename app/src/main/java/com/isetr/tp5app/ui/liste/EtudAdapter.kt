package com.isetr.tp5app.ui.liste

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.isetr.tp5app.Model.Etudiant

import com.isetr.tp5app.databinding.ItemBinding

class EtudAdapter(
    private val etudiants: MutableList<Etudiant>,
    private val onItemClicked: (Etudiant) -> Unit,
    private val onItemlongClicked: (Etudiant) -> Boolean = { false }
) : RecyclerView.Adapter<EtudAdapter.EtudiantViewHolder>() {

    inner class EtudiantViewHolder(private val binding: ItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(etudiant: Etudiant) {
            binding.tvId.text = "CIN : ${etudiant.cin} - ${etudiant.nom} ${etudiant.prenom}"
            binding.tvMail.text = "Mail : ${etudiant.email}"
            binding.tvClasse.text = "Classe : ${etudiant.classe}"

            binding.root.setOnClickListener { onItemClicked(etudiant) }
            binding.root.setOnLongClickListener { onItemlongClicked(etudiant) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EtudiantViewHolder {
        val binding = ItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return EtudiantViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EtudiantViewHolder, position: Int) {
        holder.bind(etudiants[position])
    }

    override fun getItemCount() = etudiants.size
    fun trierLesDonnees(actionType: String) {
        when (actionType) {
            "SORT_NAME" -> {
                etudiants.sortBy { e -> e.nom }
            }
            "SORT_CLASS" -> {
                etudiants.sortBy { e -> e.classe }
            }
        }
        notifyDataSetChanged()
    }
    fun deleteEtudiant(etudiant: Etudiant) {
        val index = etudiants.indexOf(etudiant)
        if (index != -1) {
            etudiants.removeAt(index)
            notifyItemRemoved(index)
            notifyItemRangeChanged(index, etudiants.size - index)
        }
    }

    fun updateList(newList: List<Etudiant>) {
        this.etudiants.clear()
        this.etudiants.addAll(newList)
        notifyDataSetChanged()
    }

}