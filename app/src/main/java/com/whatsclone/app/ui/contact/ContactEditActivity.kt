package com.whatsclone.app.ui.contact

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.whatsclone.app.R
import kotlinx.coroutines.launch
import com.whatsclone.app.data.entity.Contact
import com.whatsclone.app.databinding.ActivityContactEditBinding
import com.whatsclone.app.ui.viewmodel.ContactViewModel

class ContactEditActivity : AppCompatActivity() {
    
    companion object {
        const val EXTRA_CONTACT_ID = "extra_contact_id"
    }
    
    private lateinit var binding: ActivityContactEditBinding
    private val contactViewModel: ContactViewModel by viewModels()
    private var currentContact: Contact? = null
    private var selectedImageUri: Uri? = null
    
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            selectedImageUri = result.data?.data
            selectedImageUri?.let { uri ->
                Glide.with(this)
                    .load(uri)
                    .placeholder(R.drawable.ic_person)
                    .into(binding.imageViewProfile)
            }
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityContactEditBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupActionBar()
        setupClickListeners()
        
        val contactId = intent.getLongExtra(EXTRA_CONTACT_ID, -1)
        if (contactId != -1L) {
            loadContact(contactId)
        }
    }
    
    private fun setupActionBar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        supportActionBar?.title = if (intent.hasExtra(EXTRA_CONTACT_ID)) {
            getString(R.string.edit_contact)
        } else {
            getString(R.string.add_contact)
        }
    }
    
    private fun setupClickListeners() {
        binding.imageViewProfile.setOnClickListener {
            openImagePicker()
        }
        
        binding.buttonSelectImage.setOnClickListener {
            openImagePicker()
        }
        
        binding.buttonSave.setOnClickListener {
            saveContact()
        }
    }
    
    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        imagePickerLauncher.launch(intent)
    }
    
    private fun loadContact(contactId: Long) {
        lifecycleScope.launch {
            val contact = contactViewModel.getContactById(contactId)
            contact?.let {
                currentContact = it
                runOnUiThread {
                    binding.editTextName.setText(it.name)
                    binding.editTextPhoneNumber.setText(it.phoneNumber)
                    binding.buttonSave.text = getString(R.string.update_contact)
                    
                    // Load profile picture if exists
                    if (!it.profilePicture.isNullOrEmpty()) {
                        Glide.with(this@ContactEditActivity)
                            .load(it.profilePicture)
                            .placeholder(R.drawable.ic_person)
                            .error(R.drawable.ic_person)
                            .into(binding.imageViewProfile)
                    }
                }
            }
        }
    }
    
    private fun saveContact() {
        val name = binding.editTextName.text.toString().trim()
        val phoneNumber = binding.editTextPhoneNumber.text.toString().trim()
        
        if (name.isEmpty()) {
            binding.editTextName.error = getString(R.string.name_required)
            return
        }
        
        if (phoneNumber.isEmpty()) {
            binding.editTextPhoneNumber.error = getString(R.string.phone_required)
            return
        }
        
        val contact = if (currentContact != null) {
            currentContact!!.copy(
                name = name,
                phoneNumber = phoneNumber,
                profilePicture = selectedImageUri?.toString() ?: currentContact!!.profilePicture
            )
        } else {
            Contact(
                name = name,
                phoneNumber = phoneNumber,
                profilePicture = selectedImageUri?.toString()
            )
        }
        
        if (currentContact != null) {
            contactViewModel.updateContact(contact)
            Toast.makeText(this, getString(R.string.contact_updated), Toast.LENGTH_SHORT).show()
        } else {
            contactViewModel.insertContact(contact)
            Toast.makeText(this, getString(R.string.contact_added), Toast.LENGTH_SHORT).show()
        }
        
        finish()
    }
    
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}