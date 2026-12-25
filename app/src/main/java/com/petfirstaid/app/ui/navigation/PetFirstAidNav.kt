package com.petfirstaid.app.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.petfirstaid.app.ui.screens.ChecklistScreen
import com.petfirstaid.app.ui.screens.FirstAidDetailScreen
import com.petfirstaid.app.ui.screens.FirstAidListScreen
import com.petfirstaid.app.ui.screens.HomeScreen
import com.petfirstaid.app.ui.screens.NearbyVetScreen
import com.petfirstaid.app.ui.screens.PetProfileScreen
import com.petfirstaid.app.ui.screens.SosScreen
import com.petfirstaid.app.ui.viewmodel.MainViewModel

sealed class Routes(val route: String, val label: String, val icon: ImageVector? = null) {
    data object Home : Routes("home", "Home", Icons.Rounded.Home)
    data object FirstAid : Routes("first_aid", "First Aid", Icons.Rounded.MedicalServices)
    data object NearbyVet : Routes("nearby_vet", "Nearby Vet", Icons.Rounded.LocalHospital)
    data object PetProfile : Routes("pet_profile", "Pet Profile", Icons.Rounded.Pets)
    data object Checklist : Routes("checklist", "Checklist", Icons.Rounded.Checklist)
    data object Sos : Routes("sos", "SOS")
    data object GuideDetail : Routes("first_aid/{guideId}", "Guide") {
        fun createRoute(guideId: String) = "first_aid/$guideId"
    }
}

private val bottomNavItems = listOf(
    Routes.Home,
    Routes.FirstAid,
    Routes.NearbyVet,
    Routes.PetProfile,
    Routes.Checklist
)

@Composable
fun PetFirstAidRoot(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val guides by viewModel.guides.collectAsStateWithLifecycle()
    val filteredGuides by viewModel.filteredGuides.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val pets by viewModel.pets.collectAsStateWithLifecycle()
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val primaryContact by viewModel.primaryContact.collectAsStateWithLifecycle()
    val checklistItems by viewModel.checklistItems.collectAsStateWithLifecycle()
    val ownerSettings by viewModel.userSettings.collectAsStateWithLifecycle()
    val vetFinderState by viewModel.vetFinderState.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeFeedback()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = bottomNavItems.any { item ->
        currentDestination?.route == item.route
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { destination ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == destination.route
                        } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTopLevel(destination.route) },
                            icon = {
                                destination.icon?.let { icon ->
                                    Icon(imageVector = icon, contentDescription = destination.label)
                                }
                            },
                            label = {
                                Text(
                                    text = destination.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.Home.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn() + slideInHorizontally { it / 16 } },
            exitTransition = { fadeOut() },
            popEnterTransition = { fadeIn() },
            popExitTransition = { fadeOut() + slideOutHorizontally { it / 16 } }
        ) {
            composable(Routes.Home.route) {
                HomeScreen(
                    isOnline = isOnline,
                    guides = guides,
                    primaryContact = primaryContact ?: contacts.firstOrNull(),
                    petCount = pets.size,
                    checklistDone = checklistItems.count { it.isCompleted },
                    checklistTotal = checklistItems.size,
                    onOpenSos = { navController.navigate(Routes.Sos.route) },
                    onOpenGuide = { id -> navController.navigate(Routes.GuideDetail.createRoute(id)) },
                    onOpenNearbyVet = { navigateTopLevel(Routes.NearbyVet.route) },
                    onOpenPetProfile = { navigateTopLevel(Routes.PetProfile.route) },
                    onOpenChecklist = { navigateTopLevel(Routes.Checklist.route) }
                )
            }

            composable(Routes.FirstAid.route) {
                FirstAidListScreen(
                    isOnline = isOnline,
                    searchQuery = searchQuery,
                    guides = filteredGuides,
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onOpenGuide = { id -> navController.navigate(Routes.GuideDetail.createRoute(id)) }
                )
            }

            composable(
                route = Routes.GuideDetail.route,
                arguments = listOf(navArgument("guideId") { type = NavType.StringType })
            ) { entry ->
                val guideId = entry.arguments?.getString("guideId").orEmpty()
                val guide by viewModel.observeGuide(guideId).collectAsStateWithLifecycle(initialValue = null)
                FirstAidDetailScreen(
                    guide = guide,
                    isOnline = isOnline,
                    primaryContact = primaryContact ?: contacts.firstOrNull { it.phoneNumber.isNotBlank() },
                    onBack = { navController.popBackStack() },
                    onOpenNearbyVet = { navigateTopLevel(Routes.NearbyVet.route) }
                )
            }

            composable(Routes.Sos.route) {
                SosScreen(
                    isOnline = isOnline,
                    primaryContact = primaryContact,
                    allContacts = contacts,
                    guides = guides,
                    pets = pets,
                    onBack = { navController.popBackStack() },
                    onOpenGuide = { id -> navController.navigate(Routes.GuideDetail.createRoute(id)) },
                    onOpenNearbyVet = { navigateTopLevel(Routes.NearbyVet.route) },
                    onOpenPetProfile = { navigateTopLevel(Routes.PetProfile.route) }
                )
            }

            composable(Routes.NearbyVet.route) {
                NearbyVetScreen(
                    isOnline = isOnline,
                    vetState = vetFinderState,
                    savedContacts = contacts,
                    onLocationPermissionDenied = viewModel::onLocationPermissionDenied,
                    onFindNearbyVets = { viewModel.locateAndSearchVets(context) },
                    onSaveClinicAsContact = viewModel::saveClinicAsContact,
                    onSaveManualContact = viewModel::saveContact,
                    onMarkPrimary = viewModel::setPrimaryContact,
                    onDeleteContact = viewModel::deleteContact
                )
            }

            composable(Routes.PetProfile.route) {
                PetProfileScreen(
                    pets = pets,
                    ownerSettings = ownerSettings,
                    onSavePet = viewModel::savePet,
                    onDeletePet = viewModel::deletePet,
                    onSaveOwnerInfo = viewModel::saveOwnerInfo
                )
            }

            composable(Routes.Checklist.route) {
                ChecklistScreen(
                    items = checklistItems,
                    onToggleItem = viewModel::toggleChecklistItem,
                    onAddCustomItem = viewModel::addChecklistItem,
                    onDeleteItem = viewModel::deleteChecklistItem,
                    onResetChecklist = viewModel::resetChecklist
                )
            }
        }
    }
}
