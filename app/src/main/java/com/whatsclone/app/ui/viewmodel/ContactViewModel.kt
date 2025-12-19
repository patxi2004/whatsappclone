package com.whatsclone.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.whatsclone.app.data.database.WhatsCloneDatabase
import com.whatsclone.app.data.entity.Contact
import com.whatsclone.app.data.repository.WhatsCloneRepository
import kotlinx.coroutines.launch

class ContactViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: WhatsCloneRepository
    val allContacts: LiveData<List<Contact>>
    
    init {
        val database = WhatsCloneDatabase.getDatabase(application)
        repository = WhatsCloneRepository(
            database.contactDao(),
            database.messageDao(),
            database.autoResponseDao()
        )
        allContacts = repository.getAllContacts()
    }
    
    fun insertContact(contact: Contact) = viewModelScope.launch {
        repository.insertContact(contact)
    }
    
    fun updateContact(contact: Contact) = viewModelScope.launch {
        repository.updateContact(contact)
    }
    
    fun deleteContact(contact: Contact) = viewModelScope.launch {
        repository.deleteContact(contact)
    }
    
    suspend fun getContactById(contactId: Long): Contact? {
        return repository.getContactById(contactId)
    }
    
    suspend fun getContactByPhoneNumber(phoneNumber: String): Contact? {
        return repository.getContactByPhoneNumber(phoneNumber)
    }
}