package com.example.contactsapp

import android.app.Application
import androidx.room.Room
import com.example.contactsapp.data.local.ContactDatabase
import com.example.contactsapp.data.ContactRepository

class ContactApplication : Application() {

    val database by lazy {
        Room.databaseBuilder(
            applicationContext,
            ContactDatabase::class.java,
            "contacts_database"
        ).build()
    }

    val repository by lazy {
        ContactRepository(database.contactDao())
    }
}