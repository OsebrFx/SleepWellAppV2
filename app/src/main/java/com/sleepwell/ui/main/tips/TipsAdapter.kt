package com.sleepwell.ui.main.tips

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.sleepwell.data.model.Tip
import com.sleepwell.databinding.ItemTipBinding

class TipsAdapter(
    private val onTipClick: (Tip) -> Unit,
    private val onShareClick: (Tip) -> Unit
) : ListAdapter<Tip, TipsAdapter.TipViewHolder>(TipDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TipViewHolder {
        val binding = ItemTipBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TipViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TipViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TipViewHolder(
        private val binding: ItemTipBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(tip: Tip) {
            binding.apply {
                tvTitle.text = root.context.getString(tip.titleRes)
                tvDescription.text = root.context.getString(tip.descriptionRes)
                ivIcon.setImageResource(tip.iconRes)

                // Set category badge
                tvCategory.text = when (tip.category) {
                    com.sleepwell.data.model.TipCategory.HYGIENE -> "Hygiène"
                    com.sleepwell.data.model.TipCategory.NUTRITION -> "Nutrition"
                    com.sleepwell.data.model.TipCategory.EXERCISE -> "Exercice"
                    com.sleepwell.data.model.TipCategory.RELAXATION -> "Détente"
                }

                root.setOnClickListener {
                    onTipClick(tip)
                }

                btnShare.setOnClickListener {
                    onShareClick(tip)
                }

                // Animate on bind
                root.alpha = 0f
                root.translationY = 50f
                root.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(300)
                    .setStartDelay((adapterPosition * 50).toLong())
                    .start()
            }
        }
    }

    private class TipDiffCallback : DiffUtil.ItemCallback<Tip>() {
        override fun areItemsTheSame(oldItem: Tip, newItem: Tip): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Tip, newItem: Tip): Boolean {
            return oldItem == newItem
        }
    }
}