package com.whatsclone.app.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.whatsclone.app.data.entity.Message

@Dao
interface MessageDao {
    
    @Query("SELECT * FROM messages WHERE contactId = :contactId ORDER BY timestamp ASC")
    fun getMessagesForContact(contactId: Long): LiveData<List<Message>>
    
    @Query("SELECT * FROM messages WHERE contactId = :contactId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastMessageForContact(contactId: Long): Message?
    
    @Insert
    suspend fun insertMessage(message: Message): Long
    
    @Update
    suspend fun updateMessage(message: Message)
    
    @Delete
    suspend fun deleteMessage(message: Message)
    
    @Query("DELETE FROM messages WHERE contactId = :contactId")
    suspend fun deleteAllMessagesForContact(contactId: Long)
}