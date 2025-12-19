package com.whatsclone.app.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.whatsclone.app.data.dao.ContactDao
import com.whatsclone.app.data.dao.MessageDao
import com.whatsclone.app.data.dao.AutoResponseDao
import com.whatsclone.app.data.entity.Contact
import com.whatsclone.app.data.entity.Message
import com.whatsclone.app.data.entity.AutoResponse

@Database(
    entities = [Contact::class, Message::class, AutoResponse::class],
    version = 1,
    exportSchema = false
)
abstract class WhatsCloneDatabase : RoomDatabase() {
    
    abstract fun contactDao(): ContactDao
    abstract fun messageDao(): MessageDao
    abstract fun autoResponseDao(): AutoResponseDao
    
    companion object {
        @Volatile
        private var INSTANCE: WhatsCloneDatabase? = null
        
        fun getDatabase(context: Context): WhatsCloneDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WhatsCloneDatabase::class.java,
                    "whatsclone_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}