package com.whatsclone.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

@Entity(
    tableName = "auto_responses",
    foreignKeys = [
        ForeignKey(
            entity = Contact::class,
            parentColumns = ["id"],
            childColumns = ["contactId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class AutoResponse(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val contactId: Long? = null, // null means global response for all contacts
    val keyword: String,
    val response: String,
    val isEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)