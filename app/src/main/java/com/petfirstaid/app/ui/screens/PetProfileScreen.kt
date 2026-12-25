package com.petfirstaid.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.petfirstaid.app.data.local.PetProfileEntity
import com.petfirstaid.app.data.local.UserSettingsEntity
import com.petfirstaid.app.ui.components.ConfirmActionDialog
import com.petfirstaid.app.ui.theme.EmergencyRed
import com.petfirstaid.app.ui.theme.EmergencyRedContainer

@Composable
fun PetProfileScreen(
    pets: List<PetProfileEntity>,
    ownerSettings: UserSettingsEntity,
    onSavePet: (PetProfileEntity) -> Unit,
    onDeletePet: (PetProfileEntity) -> Unit,
    onSaveOwnerInfo: (String, String, String, String) -> Unit
) {
    var showPetEditor by remember { mutableStateOf(false) }
    var editingPet by remember { mutableStateOf<PetProfileEntity?>(null) }
    var petToDelete by remember { mutableStateOf<PetProfileEntity?>(null) }
    var showOwnerEditor by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pet Profiles",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Saved offline in Room Database",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        editingPet = null
                        showPetEditor = true
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Pet")
                }
            }
        }

        // Pet List
        if (pets.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Pets,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No pet profiles yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Add your dog or cat's breed, age, allergies, medical conditions, and emergency notes so vets get critical details fast.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                editingPet = null
                                showPetEditor = true
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Create First Pet Profile")
                        }
                    }
                }
            }
        } else {
            items(pets, key = { it.id }) { pet ->
                PetProfileCard(
                    pet = pet,
                    onEdit = {
                        editingPet = pet
                        showPetEditor = true
                    },
                    onDelete = { petToDelete = pet }
                )
            }
        }

        // Saved Owner Emergency Information (Room user_settings table)
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Owner Emergency Info",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(onClick = { showOwnerEditor = true }) {
                            Text(if (ownerSettings.ownerName.isBlank()) "Add" else "Edit")
                        }
                    }

                    if (ownerSettings.ownerName.isBlank() && ownerSettings.ownerPhone.isBlank()) {
                        Text(
                            text = "Save your name, phone number, and home address offline for emergency veterinary intake.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        if (ownerSettings.ownerName.isNotBlank()) {
                            Text("Name: ${ownerSettings.ownerName}", style = MaterialTheme.typography.bodyMedium)
                        }
                        if (ownerSettings.ownerPhone.isNotBlank()) {
                            Text("Phone: ${ownerSettings.ownerPhone}", style = MaterialTheme.typography.bodyMedium)
                        }
                        if (ownerSettings.homeAddress.isNotBlank()) {
                            Text("Address: ${ownerSettings.homeAddress}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (ownerSettings.emergencyNote.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Note: ${ownerSettings.emergencyNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showPetEditor) {
        PetEditorDialog(
            initial = editingPet,
            onDismiss = { showPetEditor = false },
            onSave = { entity ->
                showPetEditor = false
                onSavePet(entity)
            }
        )
    }

    if (showOwnerEditor) {
        OwnerInfoEditorDialog(
            initial = ownerSettings,
            onDismiss = { showOwnerEditor = false },
            onSave = { name, phone, address, note ->
                showOwnerEditor = false
                onSaveOwnerInfo(name, phone, address, note)
            }
        )
    }

    petToDelete?.let { pet ->
        ConfirmActionDialog(
            title = "Delete ${pet.name}?",
            message = "This will permanently remove ${pet.name}'s profile and emergency medical notes from your device.",
            confirmLabel = "Delete",
            destructive = true,
            onDismiss = { petToDelete = null },
            onConfirm = {
                onDeletePet(pet)
                petToDelete = null
            }
        )
    }
}

@Composable
private fun PetProfileCard(
    pet: PetProfileEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pets,
                        contentDescription = pet.species,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pet.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = listOf(pet.species, pet.breed, pet.age)
                            .filter { it.isNotBlank() }
                            .joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit ${pet.name}")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete ${pet.name}", tint = EmergencyRed)
                }
            }

            if (pet.allergies.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = EmergencyRedContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Allergies: ${pet.allergies}",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmergencyRed,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            if (pet.medicalConditions.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Medical conditions: ${pet.medicalConditions}",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (pet.emergencyNotes.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Emergency notes: ${pet.emergencyNotes}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PetEditorDialog(
    initial: PetProfileEntity?,
    onDismiss: () -> Unit,
    onSave: (PetProfileEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var species by remember { mutableStateOf(initial?.species ?: "Dog") }
    var age by remember { mutableStateOf(initial?.age.orEmpty()) }
    var breed by remember { mutableStateOf(initial?.breed.orEmpty()) }
    var allergies by remember { mutableStateOf(initial?.allergies.orEmpty()) }
    var conditions by remember { mutableStateOf(initial?.medicalConditions.orEmpty()) }
    var notes by remember { mutableStateOf(initial?.emergencyNotes.orEmpty()) }
    var nameError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Add Pet Profile" else "Edit Pet Profile",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = false
                    },
                    label = { Text("Pet Name *") },
                    isError = nameError,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = species == "Dog",
                        onClick = { species = "Dog" },
                        label = { Text("Dog") }
                    )
                    FilterChip(
                        selected = species == "Cat",
                        onClick = { species = "Cat" },
                        label = { Text("Cat") }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it },
                        label = { Text("Age") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = breed,
                        onValueChange = { breed = it },
                        label = { Text("Breed") },
                        singleLine = true,
                        modifier = Modifier.weight(1.4f)
                    )
                }
                OutlinedTextField(
                    value = allergies,
                    onValueChange = { allergies = it },
                    label = { Text("Allergies (meds, foods, stings)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = conditions,
                    onValueChange = { conditions = it },
                    label = { Text("Existing Medical Conditions") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Emergency Notes (weight, meds, microchip)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        nameError = true
                    } else {
                        onSave(
                            PetProfileEntity(
                                id = initial?.id ?: 0L,
                                name = name.trim(),
                                species = species,
                                age = age.trim(),
                                breed = breed.trim(),
                                allergies = allergies.trim(),
                                medicalConditions = conditions.trim(),
                                emergencyNotes = notes.trim()
                            )
                        )
                    }
                }
            ) {
                Text("Save Offline")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun OwnerInfoEditorDialog(
    initial: UserSettingsEntity,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(initial.ownerName) }
    var phone by remember { mutableStateOf(initial.ownerPhone) }
    var address by remember { mutableStateOf(initial.homeAddress) }
    var note by remember { mutableStateOf(initial.emergencyNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Owner Emergency Info", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Owner Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Emergency Phone") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Home Address") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Backup Contact / Notes") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, phone, address, note) }) {
                Text("Save Offline")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
