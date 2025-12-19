package com.whatsclone.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val phoneNumber: String,
    val profilePicture: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val lastMessageTime: Long = 0
) : Parcelable