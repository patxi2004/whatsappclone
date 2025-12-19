package com.whatsclone.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.whatsclone.app.data.database.WhatsCloneDatabase
import com.whatsclone.app.data.entity.AutoResponse
import com.whatsclone.app.data.repository.WhatsCloneRepository
import kotlinx.coroutines.launch

class AutoResponseViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: WhatsCloneRepository
    val allAutoResponses: LiveData<List<AutoResponse>>
    
    init {
        val database = WhatsCloneDatabase.getDatabase(application)
        repository = WhatsCloneRepository(
            database.contactDao(),
            database.messageDao(),
            database.autoResponseDao()
        )
        allAutoResponses = repository.getAllAutoResponses()
    }
    
    fun getAutoResponsesForContact(contactId: Long): LiveData<List<AutoResponse>> {
        return repository.getAllAutoResponsesForContact(contactId)
    }
    
    fun insertAutoResponse(autoResponse: AutoResponse) = viewModelScope.launch {
        repository.insertAutoResponse(autoResponse)
    }
    
    fun updateAutoResponse(autoResponse: AutoResponse) = viewModelScope.launch {
        repository.updateAutoResponse(autoResponse)
    }
    
    fun deleteAutoResponse(autoResponse: AutoResponse) = viewModelScope.launch {
        repository.deleteAutoResponse(autoResponse)
    }
}