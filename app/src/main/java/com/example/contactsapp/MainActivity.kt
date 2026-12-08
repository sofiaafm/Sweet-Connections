
package com.example.contactsapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import com.example.contacts.data.local.entity.Contact
import com.example.contactsapp.ui.theme.*
import com.example.contactsapp.viewmodel.ContactViewModel
import com.example.contactsapp.viewmodel.ContactViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as ContactApplication

        val viewModel = ViewModelProvider(
            this,
            ContactViewModelFactory(app.repository)
        )[ContactViewModel::class.java]

        setContent {
            ContactsAppTheme {
                ContactsScreen(viewModel)
            }
        }
    }
}

// Dessert emoji collection
private val dessertEmojis = listOf(
    "🥐", "🧇", "🥞", "🥧", "🍦",
    "🍧", "🍨", "🍩", "🍪", "🍰",
    "🧁", "🍫", "🍬", "🍭", "🍡",
    "🧋", "🍒", "🍓", "🫐"
)

// Pastel avatar colors
private val dessertAvatarColors = listOf(
    BlushPink,
    Cream,
    DustyPink,
    Purple80,
    Pink80,
    PurpleGrey80
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(viewModel: ContactViewModel) {

    val contacts by viewModel.allContacts.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var contactToDelete by remember { mutableStateOf<Contact?>(null) }
    var contactToEdit by remember { mutableStateOf<Contact?>(null) }

    var name by remember { mutableStateOf("") }
    var surname by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    var searchQuery by remember { mutableStateOf("") }

    val filteredContacts = remember(contacts, searchQuery) {
        if (searchQuery.isBlank()) {
            contacts
        } else {
            contacts.filter { contact ->
                contact.name.contains(searchQuery.trim(), ignoreCase = true) ||
                        contact.surname.contains(searchQuery.trim(), ignoreCase = true) ||
                        contact.phone.contains(searchQuery.trim())
            }
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        containerColor = Burgundy,

        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "♡  CONTACTS  ♡",
                        fontWeight = FontWeight.Bold,
                        color = Cream
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Burgundy
                )
            )
        },

        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    name = ""
                    surname = ""
                    phone = ""
                    email = ""
                    showDialog = true
                },
                containerColor = DustyPink,
                contentColor = Burgundy,
                shape = CircleShape
            ) {
                Text(
                    text = "＋",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 18.dp)
        ) {

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Sweet Connections 🍓",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Cream
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "A little sweetness in every connection ✧",
                style = MaterialTheme.typography.bodyMedium,
                color = BlushPink
            )

            Spacer(modifier = Modifier.height(22.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search by name or phone") },
                placeholder = { Text("Find someone... ♡") },
                leadingIcon = {
                    Text("⌕", style = MaterialTheme.typography.headlineSmall)
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BlushPink,
                    unfocusedContainerColor = BlushPink,
                    focusedBorderColor = DustyPink,
                    unfocusedBorderColor = Berry,
                    focusedTextColor = Burgundy,
                    unfocusedTextColor = Burgundy,
                    focusedLabelColor = Berry,
                    unfocusedLabelColor = Berry,
                    focusedPlaceholderColor = Berry,
                    unfocusedPlaceholderColor = Berry,
                    cursorColor = Burgundy
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "♡  Your people 🧁",
                    color = Cream,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "${filteredContacts.size} contacts",
                    color = BlushPink,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (contacts.isEmpty()) {
                Text(
                    text = "No contacts yet. Add your first contact! ♡",
                    color = Cream
                )
            } else if (filteredContacts.isEmpty()) {
                Text(
                    text = "No contacts found. ♡",
                    color = Cream
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    items(filteredContacts, key = { it.id }) { contact ->

                        val emojiIndex = Math.floorMod(
                            contact.id.hashCode(),
                            dessertEmojis.size
                        )

                        val colorIndex = Math.floorMod(
                            contact.id.hashCode(),
                            dessertAvatarColors.size
                        )

                        val contactEmoji = dessertEmojis[emojiIndex]
                        val avatarColor = dessertAvatarColors[colorIndex]

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 7.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = BlushPink
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 4.dp
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .background(
                                            avatarColor,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = contactEmoji,
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "${contact.name} ${contact.surname}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Burgundy
                                    )

                                    Spacer(modifier = Modifier.height(5.dp))

                                    Text(
                                        text = "♡  ${contact.phone}",
                                        color = Berry,
                                        style = MaterialTheme.typography.bodyMedium
                                    )

                                    Text(
                                        text = "✉  ${contact.email}",
                                        color = Berry,
                                        style = MaterialTheme.typography.bodySmall
                                    )

                                    Spacer(modifier = Modifier.height(5.dp))

                                    Row {
                                        TextButton(
                                            onClick = {
                                                name = contact.name
                                                surname = contact.surname
                                                phone = contact.phone
                                                email = contact.email
                                                contactToEdit = contact
                                            },
                                            colors = ButtonDefaults.textButtonColors(
                                                contentColor = Berry
                                            )
                                        ) {
                                            Text("Edit ♡")
                                        }

                                        TextButton(
                                            onClick = {
                                                contactToDelete = contact
                                            },
                                            colors = ButtonDefaults.textButtonColors(
                                                contentColor = MaterialTheme.colorScheme.error
                                            )
                                        ) {
                                            Text("Delete")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Contact Dialog
    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
            },
            containerColor = BlushPink,
            titleContentColor = Burgundy,
            textContentColor = Burgundy,
            title = {
                Text("Add Contact ♡")
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Name") }
                    )

                    OutlinedTextField(
                        value = surname,
                        onValueChange = { surname = it },
                        label = { Text("Surname") }
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone") }
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") }
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (
                            name.isNotBlank() &&
                            surname.isNotBlank() &&
                            phone.isNotBlank() &&
                            email.isNotBlank()
                        ) {
                            viewModel.insertContact(
                                Contact(
                                    name = name,
                                    surname = surname,
                                    phone = phone,
                                    email = email
                                )
                            )

                            name = ""
                            surname = ""
                            phone = ""
                            email = ""
                            showDialog = false
                        }
                    }
                ) {
                    Text("Save ♡", color = Burgundy)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDialog = false
                    }
                ) {
                    Text("Cancel", color = Berry)
                }
            }
        )
    }

    // Edit Contact Dialog
    contactToEdit?.let { contact ->

        AlertDialog(
            onDismissRequest = {
                contactToEdit = null
            },
            containerColor = BlushPink,
            titleContentColor = Burgundy,
            textContentColor = Burgundy,
            title = {
                Text("Edit Contact ♡")
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Name") }
                    )

                    OutlinedTextField(
                        value = surname,
                        onValueChange = { surname = it },
                        label = { Text("Surname") }
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone") }
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") }
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (
                            name.isNotBlank() &&
                            surname.isNotBlank() &&
                            phone.isNotBlank() &&
                            email.isNotBlank()
                        ) {
                            viewModel.updateContact(
                                contact.copy(
                                    name = name,
                                    surname = surname,
                                    phone = phone,
                                    email = email
                                )
                            )

                            contactToEdit = null

                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    "Contact updated successfully! ♡"
                                )
                            }
                        }
                    }
                ) {
                    Text("Save Changes", color = Burgundy)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        contactToEdit = null
                    }
                ) {
                    Text("Cancel", color = Berry)
                }
            }
        )
    }

    // Delete Confirmation Dialog
    contactToDelete?.let { contact ->

        AlertDialog(
            onDismissRequest = {
                contactToDelete = null
            },
            containerColor = BlushPink,
            titleContentColor = Burgundy,
            textContentColor = Burgundy,
            title = {
                Text("Delete Contact? ♡")
            },
            text = {
                Text(
                    "Are you sure you want to delete " +
                            "${contact.name} ${contact.surname}?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val deletedName =
                            "${contact.name} ${contact.surname}"

                        viewModel.deleteContact(contact)
                        contactToDelete = null

                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(
                                "$deletedName deleted successfully! ♡"
                            )
                        }
                    }
                ) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        contactToDelete = null
                    }
                ) {
                    Text("Cancel", color = Berry)
                }
            }
        )
    }
}
