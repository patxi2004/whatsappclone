package com.whatsclone.app.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.whatsclone.app.R
import com.whatsclone.app.data.entity.Contact
import com.whatsclone.app.databinding.ItemContactBinding
import java.text.SimpleDateFormat
import java.util.*

class ContactAdapter(
    private val onContactClick: (Contact) -> Unit,
    private val onContactLongClick: (Contact) -> Unit
) : ListAdapter<Contact, ContactAdapter.ContactViewHolder>(ContactDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val binding = ItemContactBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ContactViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ContactViewHolder(
        private val binding: ItemContactBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(contact: Contact) {
            binding.apply {
                textViewName.text = contact.name
                textViewPhoneNumber.text = contact.phoneNumber
                
                // Format last message time
                if (contact.lastMessageTime > 0) {
                    val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
                    textViewTime.text = formatter.format(Date(contact.lastMessageTime))
                } else {
                    textViewTime.text = ""
                }
                
                // Load profile picture
                if (!contact.profilePicture.isNullOrEmpty()) {
                    Glide.with(root.context)
                        .load(contact.profilePicture)
                        .placeholder(R.drawable.ic_person)
                        .error(R.drawable.ic_person)
                        .into(imageViewProfile)
                } else {
                    imageViewProfile.setImageResource(R.drawable.ic_person)
                }
                
                root.setOnClickListener {
                    onContactClick(contact)
                }
                
                root.setOnLongClickListener {
                    onContactLongClick(contact)
                    true
                }
            }
        }
    }
}

class ContactDiffCallback : DiffUtil.ItemCallback<Contact>() {
    override fun areItemsTheSame(oldItem: Contact, newItem: Contact): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Contact, newItem: Contact): Boolean {
        return oldItem == newItem
    }
}