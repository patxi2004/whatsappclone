package com.whatsclone.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.whatsclone.app.data.database.WhatsCloneDatabase
import com.whatsclone.app.data.entity.Contact
import com.whatsclone.app.data.entity.Message
import com.whatsclone.app.data.repository.WhatsCloneRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: WhatsCloneRepository
    private val _currentContact = MutableLiveData<Contact>()
    val currentContact: LiveData<Contact> = _currentContact
    
    private var _messages: LiveData<List<Message>>? = null
    val messages: LiveData<List<Message>>?
        get() = _messages
    
    init {
        val database = WhatsCloneDatabase.getDatabase(application)
        repository = WhatsCloneRepository(
            database.contactDao(),
            database.messageDao(),
            database.autoResponseDao()
        )
    }
    
    fun setCurrentContact(contact: Contact) {
        _currentContact.value = contact
        _messages = repository.getMessagesForContact(contact.id)
    }
    
    fun sendMessage(messageContent: String) = viewModelScope.launch {
        val contact = _currentContact.value ?: return@launch
        
        // Insert user message
        val userMessage = Message(
            contactId = contact.id,
            content = messageContent,
            isFromUser = true,
            isAutoResponse = false
        )
        repository.insertMessage(userMessage)
        
        // Process auto-response
        val autoResponse = repository.processMessageAndGetAutoResponse(contact.id, messageContent)
        
        if (autoResponse != null) {
            // Simulate typing delay
            delay(1000 + (autoResponse.length * 50L)) // Realistic typing speed
            
            val responseMessage = Message(
                contactId = contact.id,
                content = autoResponse,
                isFromUser = false,
                isAutoResponse = true
            )
            repository.insertMessage(responseMessage)
        }
    }
    
    suspend fun getContactById(contactId: Long): Contact? {
        return repository.getContactById(contactId)
    }
}