package com.petfirstaid.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.petfirstaid.app.data.local.EmergencyContactEntity
import com.petfirstaid.app.data.local.FirstAidGuideEntity
import com.petfirstaid.app.data.local.PetProfileEntity
import com.petfirstaid.app.ui.components.CallConfirmationDialog
import com.petfirstaid.app.ui.components.ConnectivityStatusPill
import com.petfirstaid.app.ui.theme.EmergencyRed
import com.petfirstaid.app.ui.theme.EmergencyRedContainer
import com.petfirstaid.app.ui.theme.SafeGreenContainer
import com.petfirstaid.app.util.DeviceActions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SosScreen(
    isOnline: Boolean,
    primaryContact: EmergencyContactEntity?,
    allContacts: List<EmergencyContactEntity>,
    guides: List<FirstAidGuideEntity>,
    pets: List<PetProfileEntity>,
    onBack: () -> Unit,
    onOpenGuide: (String) -> Unit,
    onOpenNearbyVet: () -> Unit,
    onOpenPetProfile: () -> Unit
) {
    val context = LocalContext.current
    val effectiveContact = primaryContact ?: allContacts.firstOrNull { it.phoneNumber.isNotBlank() }

    var pendingCallContact by remember { mutableStateOf<EmergencyContactEntity?>(null) }
    var directCallDeniedNote by remember { mutableStateOf(false) }

    val callPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val target = pendingCallContact
        pendingCallContact = null
        if (target != null) {
            if (granted) {
                directCallDeniedNote = false
                DeviceActions.openPhoneDialer(context, target.phoneNumber, preferDirectCall = true)
            } else {
                directCallDeniedNote = true
                // Safely fall back to ACTION_DIAL so emergency call still works!
                DeviceActions.openPhoneDialer(context, target.phoneNumber, preferDirectCall = false)
            }
        }
    }

    var showCallDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Emergency SOS", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    ConnectivityStatusPill(
                        isOnline = isOnline,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Large SOS Button
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(168.dp)
                            .clip(CircleShape)
                            .background(EmergencyRedContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(138.dp)
                                .clip(CircleShape)
                                .background(EmergencyRed)
                                .clickable {
                                    if (effectiveContact != null && effectiveContact.phoneNumber.isNotBlank()) {
                                        showCallDialog = true
                                    } else {
                                        onOpenNearbyVet()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Rounded.PhoneInTalk,
                                    contentDescription = "Emergency SOS call",
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "SOS",
                                    color = Color.White,
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = if (effectiveContact != null) "TAP TO CALL" else "ADD VET",
                                    color = Color.White.copy(alpha = 0.92f),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Confirmation is always asked before opening the phone dialer.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    if (directCallDeniedNote) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Direct call permission was declined — opened the phone dialer safely instead.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Saved Emergency Vet Contact Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Saved Emergency Vet Contact",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        if (effectiveContact != null) {
                            Text(
                                text = effectiveContact.clinicName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = effectiveContact.phoneNumber.ifBlank { "No phone number saved" },
                                style = MaterialTheme.typography.bodyLarge,
                                color = EmergencyRed,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (effectiveContact.address.isNotBlank()) {
                                Text(
                                    text = effectiveContact.address,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { showCallDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    enabled = effectiveContact.phoneNumber.isNotBlank()
                                ) {
                                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Call Vet")
                                }
                                OutlinedButton(
                                    onClick = onOpenNearbyVet,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Rounded.LocalHospital, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Manage Vets")
                                }
                            }
                        } else {
                            Text(
                                text = "No emergency vet contact saved yet. Add your clinic in Nearby Vet so one-tap SOS works offline.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = onOpenNearbyVet,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Add Emergency Vet Contact")
                            }
                        }
                    }
                }
            }

            // Offline Pet Summary Card (handy to read aloud to vet!)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SafeGreenContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Pets, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Pet Info to Tell the Vet",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = if (pets.isEmpty()) "Add" else "Edit",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable(onClick = onOpenPetProfile)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        if (pets.isEmpty()) {
                            Text(
                                text = "No pets saved yet. Save allergies and medications in Pet Profile for instant emergency reference.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        } else {
                            pets.forEach { pet ->
                                Text(
                                    text = "• ${pet.name} (${pet.species}, ${pet.breed.ifBlank { "breed not set" }}, ${pet.age.ifBlank { "age not set" }})" +
                                        if (pet.allergies.isNotBlank()) " — Allergies: ${pet.allergies}" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Universal Offline Emergency Instructions
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Offline Emergency Steps",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        val universalSteps = listOf(
                            "1. Stay calm and check scene safety before approaching your pet.",
                            "2. Speak softly and protect yourself from defensive biting when pets are in pain.",
                            "3. Check breathing, gum color, responsiveness, and active bleeding.",
                            "4. Do NOT give human painkillers, home antidotes, or force liquids.",
                            "5. Keep your pet warm, quiet, and still while arranging transport to a vet.",
                            "6. Call ahead to the clinic with your pet's species, symptoms, and ETA."
                        )
                        universalSteps.forEach { line ->
                            Text(
                                text = line,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Emergency Guide Shortcuts
            item {
                Text(
                    text = "Emergency Guide Shortcuts",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(guides, key = { it.id }) { guide ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenGuide(guide.id) },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = guide.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = guide.shortSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                    }
                }
            }
        }
    }

    if (showCallDialog && effectiveContact != null) {
        CallConfirmationDialog(
            clinicName = effectiveContact.clinicName,
            phoneNumber = effectiveContact.phoneNumber,
            onDismiss = { showCallDialog = false },
            onConfirmDialer = {
                showCallDialog = false
                DeviceActions.openPhoneDialer(context, effectiveContact.phoneNumber, preferDirectCall = false)
            },
            onConfirmDirectCall = {
                showCallDialog = false
                val hasCallPerm = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CALL_PHONE
                ) == PackageManager.PERMISSION_GRANTED
                if (hasCallPerm) {
                    DeviceActions.openPhoneDialer(context, effectiveContact.phoneNumber, preferDirectCall = true)
                } else {
                    pendingCallContact = effectiveContact
                    callPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
                }
            }
        )
    }
}
