package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.model.Experience
import com.example.data.remote.AuthManager
import com.example.data.remote.CatalogRepository
import com.example.data.remote.CollaborationRepository
import com.example.data.remote.InstitutionRepository
import com.example.ui.components.OrbitaTopHeader
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.ExperienceDetailScreen
import com.example.ui.screens.ExploreExperiencesScreen
import com.example.ui.screens.NotificationsDialog
import com.example.ui.screens.ProfileAndLgpdDialog
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.ResourceRadarScreen
import com.example.ui.screens.RoleHubScreen
import com.example.ui.screens.VisitorPortalAndAuthScreen
import com.example.ui.theme.PleiadesBlack
import com.example.ui.theme.PleiadesGraphite
import com.example.ui.theme.PleiadesOrange
import com.example.ui.theme.PleiadesOrangeHover
import com.example.ui.theme.PleiadesOrbitaTheme
import com.example.ui.theme.PleiadesWhite
import com.example.ui.viewmodel.OrbitaViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

enum class OrbitaDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    EXPLORAR("explorar", "Explorar", Icons.Filled.Explore),
    RADAR("radar", "Radar", Icons.Filled.Radar),
    PROJETOS("projetos", "Projetos", Icons.Filled.AccountTree),
    COMUNIDADE("comunidade", "Comunidade", Icons.Filled.Groups),
    PERFIS("perfis", "Perfis", Icons.Filled.Badge)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PleiadesOrbitaTheme {
                PleiadesOrbitaAppRoot()
            }
        }
    }
}

@Composable
private fun PleiadesOrbitaAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val currentUser by AuthManager.authStateFlow().collectAsStateWithLifecycle(
        initialValue = Firebase.auth.currentUser
    )

    LaunchedEffect(Unit) {
        AuthManager.attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope
        )
    }

    val signedInUser = currentUser
    if (signedInUser == null) {
        VisitorPortalAndAuthScreen(onAuthSuccess = {})
    } else {
        key(signedInUser.uid) {
            AuthenticatedOrbitaShell(
                user = signedInUser,
                onSignOut = {
                    AuthManager.signOut(credentialManager = credentialManager, scope = scope)
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedOrbitaShell(
    user: FirebaseUser,
    onSignOut: () -> Unit
) {
    val isAdmin = remember(user.uid, user.email, user.isEmailVerified) {
        AuthManager.isVerifiedPleiadesAdmin(user)
    }
    val vm: OrbitaViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                OrbitaViewModel(
                    catalogRepo = CatalogRepository(app),
                    institutionRepo = InstitutionRepository(app),
                    collabRepo = CollaborationRepository(app),
                    currentUserId = user.uid,
                    currentUserEmail = user.email.orEmpty(),
                    isPleiadesAdmin = isAdmin
                )
            }
        }
    )

    val selectedRole by vm.selectedRole.collectAsStateWithLifecycle()
    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val schoolsState by vm.schoolsState.collectAsStateWithLifecycle()
    val membershipsState by vm.membershipsState.collectAsStateWithLifecycle()
    val activeSchool by vm.activeSchool.collectAsStateWithLifecycle()
    val schoolUnits by vm.schoolUnits.collectAsStateWithLifecycle()
    val schoolResourcesState by vm.schoolResourcesState.collectAsStateWithLifecycle()
    val experiencesState by vm.experiencesState.collectAsStateWithLifecycle()
    val myAuthoredExperiences by vm.myAuthoredExperiences.collectAsStateWithLifecycle()
    val adminExperiencesQueue by vm.adminExperiencesQueue.collectAsStateWithLifecycle()
    val curriculumSkills by vm.curriculumSkills.collectAsStateWithLifecycle()
    val collections by vm.collections.collectAsStateWithLifecycle()
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val applicationLogs by vm.applicationLogs.collectAsStateWithLifecycle()
    val resourceMatches by vm.resourceMatches.collectAsStateWithLifecycle()
    val filteredMatches by vm.filteredMatches.collectAsStateWithLifecycle()
    val filterState by vm.filterState.collectAsStateWithLifecycle()
    val radarFilterMode by vm.radarFilterMode.collectAsStateWithLifecycle()
    val projectsState by vm.projectsState.collectAsStateWithLifecycle()
    val communityPostsState by vm.communityPostsState.collectAsStateWithLifecycle()
    val activePostComments by vm.activePostComments.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()
    val myNetworks by vm.myNetworks.collectAsStateWithLifecycle()
    val networkSchools by vm.networkSchools.collectAsStateWithLifecycle()
    val incomingInvitations by vm.incomingInvitations.collectAsStateWithLifecycle()
    val sentInvitations by vm.sentInvitations.collectAsStateWithLifecycle()
    val plans by vm.plans.collectAsStateWithLifecycle()
    val reports by vm.reports.collectAsStateWithLifecycle()
    val auditLogs by vm.auditLogs.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(vm) {
        vm.feedbackMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    var currentDestination by remember { mutableStateOf(OrbitaDestination.EXPLORAR) }
    var selectedExperienceId by remember { mutableStateOf<String?>(null) }
    var preselectedExpForProject by remember { mutableStateOf<Experience?>(null) }
    var preselectedExpForCommunity by remember { mutableStateOf<Experience?>(null) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showInstitutionalPortalPreview by remember { mutableStateOf(false) }

    val schools = (schoolsState as? UiState.Success)?.data.orEmpty()
    val memberships = (membershipsState as? UiState.Success)?.data.orEmpty()
    val schoolResources = (schoolResourcesState as? UiState.Success)?.data.orEmpty()
    val availableExperiences = (experiencesState as? UiState.Success)?.data.orEmpty()
    val currentProfile = (profileState as? UiState.Success)?.data
    val unreadNotifications = notifications.count { !it.read }

    val inspectedMatch = remember(selectedExperienceId, resourceMatches) {
        selectedExperienceId?.let { id -> resourceMatches.firstOrNull { it.experience.id == id } }
    }

    if (showInstitutionalPortalPreview) {
        BackHandler { showInstitutionalPortalPreview = false }
        VisitorPortalAndAuthScreen(
            onAuthSuccess = {},
            isAuthenticatedPreview = true,
            onClosePreview = { showInstitutionalPortalPreview = false }
        )
        return
    }

    if (inspectedMatch != null) {
        BackHandler { selectedExperienceId = null }
        val isFav = favorites.any { it.experienceId == inspectedMatch.experience.id }
        ExperienceDetailScreen(
            match = inspectedMatch,
            skills = curriculumSkills,
            isFavorite = isFav,
            onBack = { selectedExperienceId = null },
            onToggleFavorite = { vm.toggleFavorite(inspectedMatch.experience, isFav) },
            onRecordApplication = { group, dateLabel, adapt, reflect, evidences, share ->
                vm.recordApplication(
                    experience = inspectedMatch.experience,
                    classGroupLabel = group,
                    appliedDateLabel = dateLabel,
                    adaptationNotes = adapt,
                    reflectionNotes = reflect,
                    evidencesSummary = evidences,
                    shareWithCommunity = share
                )
            },
            onCreateProjectFromExperience = { exp ->
                selectedExperienceId = null
                preselectedExpForProject = exp
                currentDestination = OrbitaDestination.PROJETOS
            },
            onShareToCommunity = { exp ->
                selectedExperienceId = null
                preselectedExpForCommunity = exp
                currentDestination = OrbitaDestination.COMUNIDADE
            }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                NavigationRail(
                    containerColor = PleiadesBlack,
                    contentColor = PleiadesWhite,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    OrbitaDestination.entries.forEach { dest ->
                        NavigationRailItem(
                            selected = currentDestination == dest,
                            onClick = { currentDestination = dest },
                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                            label = { Text(dest.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = PleiadesBlack,
                                selectedTextColor = PleiadesOrangeHover,
                                indicatorColor = PleiadesOrange,
                                unselectedIconColor = PleiadesWhite,
                                unselectedTextColor = PleiadesWhite
                            ),
                            modifier = Modifier.testTag("nav_rail_${dest.route}")
                        )
                    }
                }
            }

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    OrbitaTopHeader(
                        activeRole = selectedRole,
                        activeSchool = activeSchool,
                        unreadNotifications = unreadNotifications,
                        onRoleOrSchoolClick = { currentDestination = OrbitaDestination.PERFIS },
                        onNotificationsClick = { showNotificationsDialog = true },
                        onSettingsClick = { showProfileDialog = true }
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = PleiadesBlack,
                            contentColor = PleiadesWhite
                        ) {
                            OrbitaDestination.entries.forEach { dest ->
                                NavigationBarItem(
                                    selected = currentDestination == dest,
                                    onClick = { currentDestination = dest },
                                    icon = { Icon(dest.icon, contentDescription = dest.label) },
                                    label = { Text(dest.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PleiadesBlack,
                                        selectedTextColor = PleiadesOrangeHover,
                                        indicatorColor = PleiadesOrange,
                                        unselectedIconColor = PleiadesWhite,
                                        unselectedTextColor = PleiadesWhite
                                    ),
                                    modifier = Modifier.testTag("nav_bar_${dest.route}")
                                )
                            }
                        }
                    }
                },
                containerColor = MaterialTheme.colorScheme.background
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                ) {
                    when (currentDestination) {
                        OrbitaDestination.EXPLORAR -> ExploreExperiencesScreen(
                            experiencesState = experiencesState,
                            filteredMatches = filteredMatches,
                            skills = curriculumSkills,
                            favorites = favorites,
                            filterState = filterState,
                            onUpdateFilter = vm::updateFilter,
                            onSelectExperience = { match -> selectedExperienceId = match.experience.id },
                            onToggleFavorite = vm::toggleFavorite,
                            onSubmitNewExperience = vm::submitExperienceProposal
                        )

                        OrbitaDestination.RADAR -> ResourceRadarScreen(
                            schools = schools,
                            activeSchool = activeSchool,
                            units = schoolUnits,
                            resourcesState = schoolResourcesState,
                            matchedExperiences = resourceMatches,
                            radarFilterMode = radarFilterMode,
                            onSelectRadarMode = vm::setRadarFilterMode,
                            onSelectSchool = vm::selectActiveSchool,
                            onCreateSchool = vm::createSchool,
                            onAddResource = vm::addSchoolResource,
                            onUpdateResourceStatus = vm::updateResourceStatus,
                            onDeleteResource = vm::deleteResource,
                            onSelectExperience = { match -> selectedExperienceId = match.experience.id }
                        )

                        OrbitaDestination.PROJETOS -> ProjectsScreen(
                            projectsState = projectsState,
                            availableExperiences = availableExperiences,
                            schoolResources = schoolResources,
                            preselectedExperience = preselectedExpForProject,
                            onClearPreselectedExperience = { preselectedExpForProject = null },
                            onCreateProject = vm::createProject,
                            onUpdateProjectProgress = vm::updateProjectProgress,
                            onDuplicateProject = vm::duplicateProjectAsTemplate
                        )

                        OrbitaDestination.COMUNIDADE -> CommunityScreen(
                            postsState = communityPostsState,
                            comments = activePostComments,
                            availableExperiences = availableExperiences,
                            preselectedExperience = preselectedExpForCommunity,
                            onClearPreselectedExperience = { preselectedExpForCommunity = null },
                            onCreatePost = vm::createCommunityPost,
                            onReactToPost = vm::reactToPost,
                            onOpenComments = vm::openPostComments,
                            onAddComment = vm::addComment,
                            onReportPost = { postId, reason, details ->
                                vm.submitReport("post", postId, reason, details)
                            }
                        )

                        OrbitaDestination.PERFIS -> RoleHubScreen(
                            selectedRole = selectedRole,
                            isPleiadesAdmin = isAdmin,
                            schools = schools,
                            activeSchool = activeSchool,
                            memberships = memberships,
                            units = schoolUnits,
                            resources = schoolResources,
                            matches = resourceMatches,
                            favorites = favorites,
                            applicationLogs = applicationLogs,
                            myAuthoredExperiences = myAuthoredExperiences,
                            collections = collections,
                            projects = (projectsState as? UiState.Success)?.data.orEmpty(),
                            incomingInvitations = incomingInvitations,
                            sentInvitations = sentInvitations,
                            myNetworks = myNetworks,
                            networkSchools = networkSchools,
                            adminExperiencesQueue = adminExperiencesQueue,
                            reports = reports,
                            plans = plans,
                            auditLogs = auditLogs,
                            onSelectRole = vm::selectRole,
                            onSelectSchool = vm::selectActiveSchool,
                            onSelectExperience = { match -> selectedExperienceId = match.experience.id },
                            onCreateSchool = vm::createSchool,
                            onCreateUnit = vm::createUnit,
                            onInviteMember = vm::inviteMember,
                            onAcceptInvitation = vm::acceptInvitation,
                            onCreateNetwork = vm::createNetwork,
                            onCreateCollection = vm::createThematicCollection,
                            onSeedOfficialCatalog = vm::seedOfficialCatalogAsAdmin,
                            onReviewExperience = vm::reviewExperienceAsAdmin,
                            onResolveReport = vm::resolveReport
                        )
                    }
                }
            }
        }
    }

    if (showNotificationsDialog) {
        NotificationsDialog(
            notifications = notifications,
            profile = currentProfile,
            onMarkRead = vm::markNotificationRead,
            onSavePreferences = vm::updateProfileAndPreferences,
            onDismiss = { showNotificationsDialog = false }
        )
    }

    if (showProfileDialog) {
        ProfileAndLgpdDialog(
            profile = currentProfile,
            userEmail = user.email.orEmpty(),
            isPleiadesAdmin = isAdmin,
            onSaveProfile = vm::updateProfileAndPreferences,
            onOpenInstitutionalPortal = { showInstitutionalPortalPreview = true },
            onBuildLgpdSummary = vm::buildLgpdDataSummary,
            onDeleteProfileData = { vm.deleteAccountProfile(onComplete = onSignOut) },
            onSignOut = onSignOut,
            onDismiss = { showProfileDialog = false }
        )
    }
}
