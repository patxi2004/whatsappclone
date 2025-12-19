package com.whatsclone.app.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.whatsclone.app.data.entity.Contact

@Dao
interface ContactDao {
    
    @Query("SELECT * FROM contacts ORDER BY lastMessageTime DESC")
    fun getAllContacts(): LiveData<List<Contact>>
    
    @Query("SELECT * FROM contacts WHERE id = :contactId")
    suspend fun getContactById(contactId: Long): Contact?
    
    @Query("SELECT * FROM contacts WHERE phoneNumber = :phoneNumber LIMIT 1")
    suspend fun getContactByPhoneNumber(phoneNumber: String): Contact?
    
    @Insert
    suspend fun insertContact(contact: Contact): Long
    
    @Update
    suspend fun updateContact(contact: Contact)
    
    @Delete
    suspend fun deleteContact(contact: Contact)
    
    @Query("UPDATE contacts SET lastMessageTime = :timestamp WHERE id = :contactId")
    suspend fun updateLastMessageTime(contactId: Long, timestamp: Long)
}