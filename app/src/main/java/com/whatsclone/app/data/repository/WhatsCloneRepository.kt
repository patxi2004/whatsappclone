package com.whatsclone.app.data.repository

import androidx.lifecycle.LiveData
import com.whatsclone.app.data.dao.ContactDao
import com.whatsclone.app.data.dao.MessageDao
import com.whatsclone.app.data.dao.AutoResponseDao
import com.whatsclone.app.data.entity.Contact
import com.whatsclone.app.data.entity.Message
import com.whatsclone.app.data.entity.AutoResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WhatsCloneRepository(
    private val contactDao: ContactDao,
    private val messageDao: MessageDao,
    private val autoResponseDao: AutoResponseDao
) {
    
    // Contact operations
    fun getAllContacts(): LiveData<List<Contact>> = contactDao.getAllContacts()
    
    suspend fun getContactById(contactId: Long): Contact? = contactDao.getContactById(contactId)
    
    suspend fun getContactByPhoneNumber(phoneNumber: String): Contact? =
        contactDao.getContactByPhoneNumber(phoneNumber)
    
    suspend fun insertContact(contact: Contact): Long = contactDao.insertContact(contact)
    
    suspend fun updateContact(contact: Contact) = contactDao.updateContact(contact)
    
    suspend fun deleteContact(contact: Contact) = contactDao.deleteContact(contact)
    
    // Message operations
    fun getMessagesForContact(contactId: Long): LiveData<List<Message>> =
        messageDao.getMessagesForContact(contactId)
    
    suspend fun insertMessage(message: Message): Long {
        val messageId = messageDao.insertMessage(message)
        contactDao.updateLastMessageTime(message.contactId, message.timestamp)
        return messageId
    }
    
    suspend fun deleteAllMessagesForContact(contactId: Long) =
        messageDao.deleteAllMessagesForContact(contactId)
    
    // Auto-response operations
    suspend fun getAutoResponsesForContact(contactId: Long): List<AutoResponse> =
        autoResponseDao.getAutoResponsesForContact(contactId)
    
    suspend fun getGlobalAutoResponses(): List<AutoResponse> =
        autoResponseDao.getGlobalAutoResponses()
    
    fun getAllAutoResponsesForContact(contactId: Long): LiveData<List<AutoResponse>> =
        autoResponseDao.getAllAutoResponsesForContact(contactId)
    
    fun getAllAutoResponses(): LiveData<List<AutoResponse>> = autoResponseDao.getAllAutoResponses()
    
    suspend fun insertAutoResponse(autoResponse: AutoResponse): Long =
        autoResponseDao.insertAutoResponse(autoResponse)
    
    suspend fun updateAutoResponse(autoResponse: AutoResponse) =
        autoResponseDao.updateAutoResponse(autoResponse)
    
    suspend fun deleteAutoResponse(autoResponse: AutoResponse) =
        autoResponseDao.deleteAutoResponse(autoResponse)
    
    // Auto-response logic
    suspend fun processMessageAndGetAutoResponse(contactId: Long, messageContent: String): String? {
        return withContext(Dispatchers.IO) {
            val contactResponses = getAutoResponsesForContact(contactId)
            val globalResponses = getGlobalAutoResponses()
            
            // First check contact-specific responses
            contactResponses.forEach { response ->
                if (messageContent.contains(response.keyword, ignoreCase = true)) {
                    return@withContext response.response
                }
            }
            
            // Then check global responses
            globalResponses.forEach { response ->
                if (messageContent.contains(response.keyword, ignoreCase = true)) {
                    return@withContext response.response
                }
            }
            
            null
        }
    }
}