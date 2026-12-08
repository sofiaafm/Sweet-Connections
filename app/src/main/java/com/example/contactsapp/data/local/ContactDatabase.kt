package com.example.contactsapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.contactsapp.data.local.dao.ContactDao
import com.example.contacts.data.local.entity.Contact

@Database(
    entities = [Contact::class],
    version = 1,
    exportSchema = false
)
abstract class ContactDatabase : RoomDatabase() {

    abstract fun contactDao(): ContactDao
}