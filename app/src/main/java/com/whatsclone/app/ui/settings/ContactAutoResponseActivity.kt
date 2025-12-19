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
import com.whatsclone.app.databinding.ActivityContactAutoResponseBinding
import com.whatsclone.app.databinding.DialogContactAutoResponseBinding
import com.whatsclone.app.ui.adapter.AutoResponseAdapter
import com.whatsclone.app.ui.viewmodel.AutoResponseViewModel
import com.whatsclone.app.ui.viewmodel.ContactViewModel
import kotlinx.coroutines.launch

class ContactAutoResponseActivity : AppCompatActivity() {
    
    companion object {
        const val EXTRA_CONTACT_ID = "extra_contact_id"
    }
    
    private lateinit var binding: ActivityContactAutoResponseBinding
    private val autoResponseViewModel: AutoResponseViewModel by viewModels()
    private val contactViewModel: ContactViewModel by viewModels()
    private lateinit var autoResponseAdapter: AutoResponseAdapter
    private var currentContact: Contact? = null
    private var contactId: Long = -1
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityContactAutoResponseBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        contactId = intent.getLongExtra(EXTRA_CONTACT_ID, -1)
        if (contactId == -1L) {
            finish()
            return
        }
        
        setupActionBar()
        setupRecyclerView()
        setupFab()
        loadContact()
        observeAutoResponses()
    }
    
    private fun setupActionBar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        supportActionBar?.title = getString(R.string.contact_auto_responses)
    }
    
    private fun setupRecyclerView() {
        autoResponseAdapter = AutoResponseAdapter(
            onEditClick = { autoResponse ->
                showAutoResponseDialog(autoResponse)
            },
            onDeleteClick = { autoResponse ->
                autoResponseViewModel.deleteAutoResponse(autoResponse)
            },
            getContactName = { _ ->
                currentContact?.name ?: "This Contact"
            }
        )
        
        binding.recyclerViewAutoResponses.apply {
            adapter = autoResponseAdapter
            layoutManager = LinearLayoutManager(this@ContactAutoResponseActivity)
        }
    }
    
    private fun setupFab() {
        binding.fabAddAutoResponse.setOnClickListener {
            showAutoResponseDialog()
        }
    }
    
    private fun loadContact() {
        lifecycleScope.launch {
            val repository = getRepository()
            currentContact = repository.getContactById(contactId)
            currentContact?.let {
                supportActionBar?.subtitle = "Auto-responses for ${it.name}"
            }
        }
    }
    
    private fun observeAutoResponses() {
        autoResponseViewModel.getAutoResponsesForContact(contactId).observe(this) { autoResponses ->
            // Filter to show both contact-specific and global responses
            val contactSpecific = autoResponses.filter { it.contactId == contactId }
            val global = autoResponses.filter { it.contactId == null }
            
            autoResponseAdapter.submitList(contactSpecific + global)
        }
    }
    
    private fun showAutoResponseDialog(autoResponse: AutoResponse? = null) {
        val dialogBinding = DialogContactAutoResponseBinding.inflate(layoutInflater)
        
        // Pre-fill if editing
        autoResponse?.let {
            dialogBinding.editTextKeyword.setText(it.keyword)
            dialogBinding.editTextResponse.setText(it.response)
            dialogBinding.switchEnabled.isChecked = it.isEnabled
            dialogBinding.switchContactSpecific.isChecked = it.contactId != null
        }
        
        AlertDialog.Builder(this)
            .setTitle(if (autoResponse == null) R.string.add_auto_response else R.string.edit_auto_response)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.save) { _, _ ->
                val keyword = dialogBinding.editTextKeyword.text.toString().trim()
                val response = dialogBinding.editTextResponse.text.toString().trim()
                val isEnabled = dialogBinding.switchEnabled.isChecked
                val isContactSpecific = dialogBinding.switchContactSpecific.isChecked
                val selectedContactId = if (isContactSpecific) contactId else null
                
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
