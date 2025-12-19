package com.whatsclone.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = Contact::class,
            parentColumns = ["id"],
            childColumns = ["contactId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Message(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val contactId: Long,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFromUser: Boolean, // true if sent by user, false if received/auto-response
    val isAutoResponse: Boolean = false
)