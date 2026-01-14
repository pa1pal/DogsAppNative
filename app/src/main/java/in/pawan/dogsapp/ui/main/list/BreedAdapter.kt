package `in`.pawan.dogsapp.ui.main.list

import `in`.pawan.dogsapp.databinding.ItemBreedBinding
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter

import androidx.recyclerview.widget.RecyclerView

class BreedAdapter(
    private val onBreedClickListener: onBreedClick
) : ListAdapter<String, BreedViewHolder>(Comparator) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BreedViewHolder {
        return BreedViewHolder(
            ItemBreedBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: BreedViewHolder, position: Int) {
        getItem(position)?.let { breedName -> holder.bind(breedName, onBreedClickListener) }
    }

    object Comparator : DiffUtil.ItemCallback<String>() {
        override fun areItemsTheSame(oldItem: String, newItem: String): Boolean {
            return oldItem == newItem
        }

        override fun areContentsTheSame(
            oldItem: String,
            newItem: String
        ): Boolean {
            return oldItem == newItem
        }
    }
}

class BreedViewHolder(private val binding: ItemBreedBinding) : RecyclerView.ViewHolder(binding.root) {
    fun bind(breedName: String, onBreedClickListener: onBreedClick) {
        binding.breedTv.text = breedName

        binding.breedCard.isFocusable = true
        binding.breedCard.isFocusableInTouchMode = true
        binding.breedCard.setOnClickListener { onBreedClickListener.invoke(breedName) }

        binding.breedCard.setOnKeyListener { v, keyCode, event ->
            if (event.action != KeyEvent.ACTION_UP) return@setOnKeyListener false
            when (keyCode) {
                KeyEvent.KEYCODE_DPAD_CENTER,
                KeyEvent.KEYCODE_ENTER,
                KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                    v.performClick()
                    true
                }
                else -> false
            }
        }
    }
}

typealias onBreedClick = (breedName: String) -> Unit