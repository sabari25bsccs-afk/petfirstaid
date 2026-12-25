package com.petfirstaid.app.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.petfirstaid.app.data.local.EmergencyContactEntity
import com.petfirstaid.app.data.model.NearbyVetClinic
import com.petfirstaid.app.ui.components.CallConfirmationDialog
import com.petfirstaid.app.ui.components.ConfirmActionDialog
import com.petfirstaid.app.ui.components.ConnectivityStatusPill
import com.petfirstaid.app.ui.components.LocationRationaleDialog
import com.petfirstaid.app.ui.theme.EmergencyRed
import com.petfirstaid.app.ui.theme.SafeGreen
import com.petfirstaid.app.ui.theme.WarningAmber
import com.petfirstaid.app.ui.theme.WarningAmberContainer
import com.petfirstaid.app.ui.viewmodel.VetFinderUiState
import com.petfirstaid.app.util.DeviceActions
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

private data class DialTarget(val name: String, val phone: String)

@Composable
fun NearbyVetScreen(
    isOnline: Boolean,
    vetState: VetFinderUiState,
    savedContacts: List<EmergencyContactEntity>,
    onLocationPermissionDenied: () -> Unit,
    onFindNearbyVets: () -> Unit,
    onSaveClinicAsContact: (NearbyVetClinic, Boolean) -> Unit,
    onSaveManualContact: (EmergencyContactEntity) -> Unit,
    onMarkPrimary: (Long) -> Unit,
    onDeleteContact: (EmergencyContactEntity) -> Unit
) {
    val context = LocalContext.current

    var showLocationRationale by remember { mutableStateOf(false) }
    var dialTarget by remember { mutableStateOf<DialTarget?>(null) }
    var showContactEditor by remember { mutableStateOf(false) }
    var editingContact by remember { mutableStateOf<EmergencyContactEntity?>(null) }
    var contactToDelete by remember { mutableStateOf<EmergencyContactEntity?>(null) }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val fineGranted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted || coarseGranted) {
            onFindNearbyVets()
        } else {
            onLocationPermissionDenied()
        }
    }

    fun triggerFindVets() {
        if (DeviceActions.hasLocationPermission(context)) {
            onFindNearbyVets()
        } else {
            showLocationRationale = true
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Nearby Veterinary Finder",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isOnline) "Live map & saved offline contacts" else "Offline — showing saved emergency contacts",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ConnectivityStatusPill(isOnline = isOnline)
            }
        }

        // Action Buttons Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { triggerFindVets() },
                    enabled = !vetState.isSearching,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (vetState.isSearching) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (vetState.isSearching) "Searching..." else "Find Nearby Vets")
                }

                OutlinedButton(
                    onClick = {
                        editingContact = null
                        showContactEditor = true
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Vet")
                }
            }
        }

        // Error or Denied Permission Banner
        if (vetState.errorMessage != null) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = WarningAmberContainer,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOff,
                                contentDescription = null,
                                tint = WarningAmber
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = vetState.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = WarningAmber,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (vetState.locationPermissionDenied) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { DeviceActions.openAppSettings(context) },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Open App Settings")
                            }
                        }
                    }
                }
            }
        }

        // Interactive OpenStreetMap View (shown when coordinates exist)
        if (vetState.userLat != null && vetState.userLng != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                ) {
                    Column {
                        NearbyVetOsmMap(
                            userLat = vetState.userLat,
                            userLng = vetState.userLng,
                            clinics = vetState.clinics,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isOnline) "OpenStreetMap • ${vetState.clinics.size} clinic(s) plotted" else "Offline map cache",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(
                                onClick = {
                                    DeviceActions.openGoogleMapsNavigation(
                                        context = context,
                                        label = "Veterinary clinic",
                                        latitude = vetState.userLat,
                                        longitude = vetState.userLng
                                    )
                                }
                            ) {
                                Text("Open Maps App")
                            }
                        }
                    }
                }
            }
        }

        // Live Nearby Clinics Section
        if (vetState.clinics.isNotEmpty()) {
            item {
                Text(
                    text = "Live Nearby Clinics (${vetState.clinics.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(vetState.clinics, key = { it.id }) { clinic ->
                LiveClinicCard(
                    clinic = clinic,
                    onCall = { phone -> dialTarget = DialTarget(clinic.name, phone) },
                    onNavigate = {
                        DeviceActions.openGoogleMapsNavigation(
                            context = context,
                            label = clinic.name,
                            latitude = clinic.latitude,
                            longitude = clinic.longitude,
                            address = clinic.address
                        )
                    },
                    onSaveOffline = { onSaveClinicAsContact(clinic, savedContacts.isEmpty()) }
                )
            }
        }

        // Saved Offline Emergency Vet Contacts
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Saved Emergency Contacts (Offline)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${savedContacts.size} saved",
                    style = MaterialTheme.typography.labelMedium,
                    color = SafeGreen
                )
            }
        }

        if (savedContacts.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No offline vet contacts saved yet",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Save your regular vet and nearest 24-hour emergency clinic so you can call even without internet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                editingContact = null
                                showContactEditor = true
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Add Emergency Vet Contact")
                        }
                    }
                }
            }
        } else {
            items(savedContacts, key = { it.id }) { contact ->
                SavedContactCard(
                    contact = contact,
                    onCall = {
                        if (contact.phoneNumber.isNotBlank()) {
                            dialTarget = DialTarget(contact.clinicName, contact.phoneNumber)
                        }
                    },
                    onNavigate = {
                        DeviceActions.openGoogleMapsNavigation(
                            context = context,
                            label = contact.clinicName,
                            latitude = contact.latitude,
                            longitude = contact.longitude,
                            address = contact.address
                        )
                    },
                    onMarkPrimary = { onMarkPrimary(contact.id) },
                    onEdit = {
                        editingContact = contact
                        showContactEditor = true
                    },
                    onDelete = { contactToDelete = contact }
                )
            }
        }
    }

    if (showLocationRationale) {
        LocationRationaleDialog(
            onDismiss = { showLocationRationale = false },
            onContinue = {
                showLocationRationale = false
                locationLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        )
    }

    dialTarget?.let { target ->
        CallConfirmationDialog(
            clinicName = target.name,
            phoneNumber = target.phone,
            onDismiss = { dialTarget = null },
            onConfirmDialer = {
                val phone = target.phone
                dialTarget = null
                DeviceActions.openPhoneDialer(context, phone, preferDirectCall = false)
            }
        )
    }

    if (showContactEditor) {
        EmergencyContactEditorDialog(
            initial = editingContact,
            defaultPrimary = savedContacts.isEmpty(),
            onDismiss = { showContactEditor = false },
            onSave = { entity ->
                showContactEditor = false
                onSaveManualContact(entity)
            }
        )
    }

    contactToDelete?.let { contact ->
        ConfirmActionDialog(
            title = "Delete Vet Contact?",
            message = "Remove ${contact.clinicName} from your saved offline contacts?",
            confirmLabel = "Delete",
            destructive = true,
            onDismiss = { contactToDelete = null },
            onConfirm = {
                onDeleteContact(contact)
                contactToDelete = null
            }
        )
    }
}

@Composable
private fun NearbyVetOsmMap(
    userLat: Double,
    userLng: Double,
    clinics: List<NearbyVetClinic>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(13.0)
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { view ->
            view.overlays.clear()
            val userPoint = GeoPoint(userLat, userLng)
            val userMarker = Marker(view).apply {
                position = userPoint
                title = "Your Location"
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
            view.overlays.add(userMarker)

            clinics.forEach { clinic ->
                val marker = Marker(view).apply {
                    position = GeoPoint(clinic.latitude, clinic.longitude)
                    title = clinic.name
                    snippet = buildString {
                        append(clinic.address)
                        if (!clinic.phoneNumber.isNullOrBlank()) append("\nTel: ${clinic.phoneNumber}")
                    }
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                view.overlays.add(marker)
            }
            view.controller.setCenter(userPoint)
            view.invalidate()
        }
    )
}

@Composable
private fun LiveClinicCard(
    clinic: NearbyVetClinic,
    onCall: (String) -> Unit,
    onNavigate: () -> Unit,
    onSaveOffline: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = clinic.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = clinic.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = DeviceActions.formatDistance(clinic.distanceKm),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            if (!clinic.phoneNumber.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Phone: ${clinic.phoneNumber}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (!clinic.openingHours.isNullOrBlank()) {
                Text(
                    text = "Hours: ${clinic.openingHours}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!clinic.phoneNumber.isNullOrBlank()) {
                    Button(
                        onClick = { onCall(clinic.phoneNumber) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Call")
                    }
                }
                OutlinedButton(
                    onClick = onNavigate,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Navigate")
                }
                OutlinedButton(
                    onClick = onSaveOffline,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Save")
                }
            }
        }
    }
}

@Composable
private fun SavedContactCard(
    contact: EmergencyContactEntity,
    onCall: () -> Unit,
    onNavigate: () -> Unit,
    onMarkPrimary: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (contact.isPrimary) 1.5.dp else 1.dp,
            color = if (contact.isPrimary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = contact.clinicName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (contact.isPrimary) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "PRIMARY SOS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    if (contact.phoneNumber.isNotBlank()) {
                        Text(
                            text = contact.phoneNumber,
                            style = MaterialTheme.typography.bodyMedium,
                            color = EmergencyRed,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (contact.address.isNotBlank()) {
                        Text(
                            text = contact.address,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (contact.notes.isNotBlank()) {
                        Text(
                            text = contact.notes,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onMarkPrimary) {
                    Icon(
                        imageVector = if (contact.isPrimary) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = "Set primary vet",
                        tint = if (contact.isPrimary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onCall,
                    enabled = contact.phoneNumber.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Call")
                }
                if (contact.address.isNotBlank() || (contact.latitude != null && contact.longitude != null)) {
                    OutlinedButton(
                        onClick = onNavigate,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Navigate")
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit contact", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Rounded.Delete,
                        contentDescription = "Delete contact",
                        tint = EmergencyRed,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmergencyContactEditorDialog(
    initial: EmergencyContactEntity?,
    defaultPrimary: Boolean,
    onDismiss: () -> Unit,
    onSave: (EmergencyContactEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.clinicName.orEmpty()) }
    var phone by remember { mutableStateOf(initial?.phoneNumber.orEmpty()) }
    var address by remember { mutableStateOf(initial?.address.orEmpty()) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    var is24Hours by remember { mutableStateOf(initial?.is24Hours ?: false) }
    var isPrimary by remember { mutableStateOf(initial?.isPrimary ?: defaultPrimary) }
    var nameError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Add Emergency Vet" else "Edit Emergency Vet",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = false
                    },
                    label = { Text("Clinic Name *") },
                    isError = nameError,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Address") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (parking, ER gate, hours)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isPrimary, onCheckedChange = { isPrimary = it })
                    Text("Set as primary SOS vet", style = MaterialTheme.typography.bodySmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = is24Hours, onCheckedChange = { is24Hours = it })
                    Text("Open 24 hours", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        nameError = true
                    } else {
                        onSave(
                            EmergencyContactEntity(
                                id = initial?.id ?: 0L,
                                clinicName = name.trim(),
                                phoneNumber = phone.trim(),
                                address = address.trim(),
                                notes = notes.trim(),
                                isPrimary = isPrimary,
                                is24Hours = is24Hours,
                                latitude = initial?.latitude,
                                longitude = initial?.longitude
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
