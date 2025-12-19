package com.whatsclone.app.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.whatsclone.app.data.entity.AutoResponse
import com.whatsclone.app.databinding.ItemAutoResponseBinding

class AutoResponseAdapter(
    private val onEditClick: (AutoResponse) -> Unit,
    private val onDeleteClick: (AutoResponse) -> Unit,
    private val getContactName: (Long?) -> String = { "Unknown Contact" }
) : ListAdapter<AutoResponse, AutoResponseAdapter.AutoResponseViewHolder>(AutoResponseDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AutoResponseViewHolder {
        val binding = ItemAutoResponseBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AutoResponseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AutoResponseViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class AutoResponseViewHolder(
        private val binding: ItemAutoResponseBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(autoResponse: AutoResponse) {
            binding.apply {
                textViewKeyword.text = autoResponse.keyword
                textViewResponse.text = autoResponse.response
                switchEnabled.isChecked = autoResponse.isEnabled
                
                // Show if it's global or contact-specific
                if (autoResponse.contactId == null) {
                    textViewScope.text = "Global (All Contacts)"
                } else {
                    textViewScope.text = getContactName(autoResponse.contactId)
                }
                
                buttonEdit.setOnClickListener {
                    onEditClick(autoResponse)
                }
                
                buttonDelete.setOnClickListener {
                    onDeleteClick(autoResponse)
                }
                
                switchEnabled.setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked != autoResponse.isEnabled) {
                        onEditClick(autoResponse.copy(isEnabled = isChecked))
                    }
                }
            }
        }
    }
}

class AutoResponseDiffCallback : DiffUtil.ItemCallback<AutoResponse>() {
    override fun areItemsTheSame(oldItem: AutoResponse, newItem: AutoResponse): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: AutoResponse, newItem: AutoResponse): Boolean {
        return oldItem == newItem
    }
}