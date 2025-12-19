package com.whatsclone.app.ui.settings

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.whatsclone.app.R
import com.whatsclone.app.data.database.WhatsCloneDatabase
import com.whatsclone.app.data.entity.AutoResponse
import com.whatsclone.app.data.entity.Contact
import com.whatsclone.app.data.repository.WhatsCloneRepository
import com.whatsclone.app.databinding.ActivityAutoResponseSettingsBinding
import com.whatsclone.app.databinding.DialogAutoResponseBinding
import com.whatsclone.app.ui.adapter.AutoResponseAdapter
import com.whatsclone.app.ui.viewmodel.AutoResponseViewModel
import com.whatsclone.app.ui.viewmodel.ContactViewModel
import kotlinx.coroutines.launch

class AutoResponseSettingsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAutoResponseSettingsBinding
    private val autoResponseViewModel: AutoResponseViewModel by viewModels()
    private val contactViewModel: ContactViewModel by viewModels()
    private lateinit var autoResponseAdapter: AutoResponseAdapter
    private var contactList: List<Contact> = emptyList()
    private var contactNames: List<String> = emptyList()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAutoResponseSettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupActionBar()
        setupRecyclerView()
        setupFab()
        observeAutoResponses()
    }
    
    private fun setupActionBar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        supportActionBar?.title = getString(R.string.auto_responses)
    }
    
    private fun setupRecyclerView() {
        autoResponseAdapter = AutoResponseAdapter(
            onEditClick = { autoResponse ->
                showAutoResponseDialog(autoResponse)
            },
            onDeleteClick = { autoResponse ->
                autoResponseViewModel.deleteAutoResponse(autoResponse)
            },
            getContactName = { contactId ->
                if (contactId == null) {
                    "Global (All Contacts)"
                } else {
                    contactList.find { it.id == contactId }?.name ?: "Unknown Contact"
                }
            }
        )
        
        binding.recyclerViewAutoResponses.apply {
            adapter = autoResponseAdapter
            layoutManager = LinearLayoutManager(this@AutoResponseSettingsActivity)
        }
    }
    
    private fun setupFab() {
        binding.fabAddAutoResponse.setOnClickListener {
            showAutoResponseDialog()
        }
    }
    
    private fun observeAutoResponses() {
        autoResponseViewModel.allAutoResponses.observe(this) { autoResponses ->
            autoResponseAdapter.submitList(autoResponses)
        }
    }
    
    private fun showAutoResponseDialog(autoResponse: AutoResponse? = null) {
        val dialogBinding = DialogAutoResponseBinding.inflate(layoutInflater)
        
        // Set up contact selection
        setupContactSelection(dialogBinding)
        
        // Pre-fill if editing
        autoResponse?.let {
            dialogBinding.editTextKeyword.setText(it.keyword)
            dialogBinding.editTextResponse.setText(it.response)
            dialogBinding.switchEnabled.isChecked = it.isEnabled
            
            // Set contact selection
            if (it.contactId != null) {
                // Find and select the contact
                lifecycleScope.launch {
                    val repository = getRepository()
                    val contact = repository.getContactById(it.contactId)
                    contact?.let { c ->
                        dialogBinding.spinnerContact.setSelection(getContactPosition(c.id))
                    }
                }
            }
        }
        
        AlertDialog.Builder(this)
            .setTitle(if (autoResponse == null) R.string.add_auto_response else R.string.edit_auto_response)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.save) { _, _ ->
                val keyword = dialogBinding.editTextKeyword.text.toString().trim()
                val response = dialogBinding.editTextResponse.text.toString().trim()
                val isEnabled = dialogBinding.switchEnabled.isChecked
                val selectedContactId = getSelectedContactId(dialogBinding)
                
                if (keyword.isNotEmpty() && response.isNotEmpty()) {
                    if (autoResponse == null) {
                        // Create new
                        val newAutoResponse = AutoResponse(
                            contactId = selectedContactId,
                            keyword = keyword,
                            response = response,
                            isEnabled = isEnabled
                        )
                        autoResponseViewModel.insertAutoResponse(newAutoResponse)
                    } else {
                        // Update existing
                        val updatedAutoResponse = autoResponse.copy(
                            contactId = selectedContactId,
                            keyword = keyword,
                            response = response,
                            isEnabled = isEnabled
                        )
                        autoResponseViewModel.updateAutoResponse(updatedAutoResponse)
                    }
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
    
    private fun setupContactSelection(dialogBinding: DialogAutoResponseBinding) {
        contactViewModel.allContacts.observe(this) { contacts ->
            contactList = contacts
            contactNames = listOf("Global (All Contacts)") + contacts.map { it.name }
            
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, contactNames)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            dialogBinding.spinnerContact.adapter = adapter
        }
    }
    
    private fun getSelectedContactId(dialogBinding: DialogAutoResponseBinding): Long? {
        val selectedPosition = dialogBinding.spinnerContact.selectedItemPosition
        return if (selectedPosition == 0) {
            null // Global response
        } else {
            contactList[selectedPosition - 1].id
        }
    }
    
    private fun getContactPosition(contactId: Long): Int {
        val contactIndex = contactList.indexOfFirst { it.id == contactId }
        return if (contactIndex >= 0) contactIndex + 1 else 0
    }
    
    private fun getRepository(): WhatsCloneRepository {
        val database = WhatsCloneDatabase.getDatabase(application)
        return WhatsCloneRepository(
            database.contactDao(),
            database.messageDao(),
            database.autoResponseDao()
        )
    }
    
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}