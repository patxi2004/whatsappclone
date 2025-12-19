package com.whatsclone.app.ui

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.whatsclone.app.R
import com.whatsclone.app.databinding.ActivityMainBinding
import com.whatsclone.app.ui.adapter.ContactAdapter
import com.whatsclone.app.ui.chat.ChatActivity
import com.whatsclone.app.ui.contact.ContactEditActivity
import com.whatsclone.app.ui.settings.AutoResponseSettingsActivity
import com.whatsclone.app.ui.viewmodel.ContactViewModel

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private val contactViewModel: ContactViewModel by viewModels()
    private lateinit var contactAdapter: ContactAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setSupportActionBar(binding.toolbar)
        
        setupRecyclerView()
        observeContacts()
        
        binding.fabAddContact.setOnClickListener {
            val intent = Intent(this, ContactEditActivity::class.java)
            startActivity(intent)
        }
    }
    
    private fun setupRecyclerView() {
        contactAdapter = ContactAdapter(
            onContactClick = { contact ->
                val intent = Intent(this, ChatActivity::class.java)
                intent.putExtra(ChatActivity.EXTRA_CONTACT_ID, contact.id)
                startActivity(intent)
            },
            onContactLongClick = { contact ->
                showContactOptionsMenu(contact)
            }
        )
        
        binding.recyclerViewContacts.apply {
            adapter = contactAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
    }
    
    private fun observeContacts() {
        contactViewModel.allContacts.observe(this) { contacts ->
            contactAdapter.submitList(contacts)
        }
    }
    
    private fun showContactOptionsMenu(contact: com.whatsclone.app.data.entity.Contact) {
        val options = arrayOf(
            getString(R.string.edit_contact_info),
            getString(R.string.delete_contact)
        )
        
        AlertDialog.Builder(this)
            .setTitle(contact.name)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        // Edit contact info
                        val intent = Intent(this, ContactEditActivity::class.java)
                        intent.putExtra(ContactEditActivity.EXTRA_CONTACT_ID, contact.id)
                        startActivity(intent)
                    }
                    1 -> {
                        // Delete contact
                        showDeleteConfirmationDialog(contact)
                    }
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }
    
    private fun showDeleteConfirmationDialog(contact: com.whatsclone.app.data.entity.Contact) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.delete_contact))
            .setMessage(getString(R.string.delete_contact_confirmation, contact.name))
            .setPositiveButton(getString(R.string.delete_contact)) { _, _ ->
                contactViewModel.deleteContact(contact)
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }
    
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_auto_responses -> {
                startActivity(Intent(this, AutoResponseSettingsActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}