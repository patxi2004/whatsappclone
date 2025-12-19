package com.whatsclone.app.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.whatsclone.app.data.entity.AutoResponse

@Dao
interface AutoResponseDao {
    
    @Query("SELECT * FROM auto_responses WHERE contactId = :contactId AND isEnabled = 1")
    suspend fun getAutoResponsesForContact(contactId: Long): List<AutoResponse>
    
    @Query("SELECT * FROM auto_responses WHERE contactId IS NULL AND isEnabled = 1")
    suspend fun getGlobalAutoResponses(): List<AutoResponse>
    
    @Query("SELECT * FROM auto_responses WHERE contactId = :contactId OR contactId IS NULL ORDER BY contactId DESC")
    fun getAllAutoResponsesForContact(contactId: Long): LiveData<List<AutoResponse>>
    
    @Query("SELECT * FROM auto_responses ORDER BY contactId, keyword")
    fun getAllAutoResponses(): LiveData<List<AutoResponse>>
    
    @Insert
    suspend fun insertAutoResponse(autoResponse: AutoResponse): Long
    
    @Update
    suspend fun updateAutoResponse(autoResponse: AutoResponse)
    
    @Delete
    suspend fun deleteAutoResponse(autoResponse: AutoResponse)
    
    @Query("DELETE FROM auto_responses WHERE contactId = :contactId")
    suspend fun deleteAutoResponsesForContact(contactId: Long)
}