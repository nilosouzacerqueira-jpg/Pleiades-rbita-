package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ApplicationLog
import com.example.data.model.AuditLog
import com.example.data.model.CommunityPost
import com.example.data.model.CurriculumSkill
import com.example.data.model.Experience
import com.example.data.model.FavoriteItem
import com.example.data.model.Invitation
import com.example.data.model.ModerationReport
import com.example.data.model.Network
import com.example.data.model.NetworkSchool
import com.example.data.model.NotificationItem
import com.example.data.model.OrbitaRole
import com.example.data.model.PostComment
import com.example.data.model.Project
import com.example.data.model.ResourceMatchResult
import com.example.data.model.ResourceMatchStatus
import com.example.data.model.School
import com.example.data.model.SchoolMember
import com.example.data.model.SchoolResource
import com.example.data.model.SchoolUnit
import com.example.data.model.SubscriptionPlan
import com.example.data.model.ThematicCollection
import com.example.data.model.UserProfile
import com.example.data.remote.CatalogRepository
import com.example.data.remote.CollaborationRepository
import com.example.data.remote.InstitutionRepository
import com.example.data.remote.friendlyFirestoreMessage
import com.example.data.seed.PleiadesOfficialCatalog
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class OrbitaViewModel(
    private val catalogRepo: CatalogRepository,
    private val institutionRepo: InstitutionRepository,
    private val collabRepo: CollaborationRepository,
    val currentUserId: String,
    val currentUserEmail: String,
    val isPleiadesAdmin: Boolean
) : ViewModel() {

    private companion object {
        const val TAG = "OrbitaVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }

    private val _feedbackMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val feedbackMessages = _feedbackMessages.asSharedFlow()

    private val _selectedRole = MutableStateFlow(
        if (isPleiadesAdmin) OrbitaRole.ADMIN_PLEIADES else OrbitaRole.PROFESSOR
    )
    val selectedRole: StateFlow<OrbitaRole> = _selectedRole.asStateFlow()

    private val _selectedSchoolIdOverride = MutableStateFlow<String?>(null)
    private val _filterState = MutableStateFlow(ExperienceFilterState())
    val filterState: StateFlow<ExperienceFilterState> = _filterState.asStateFlow()

    private val _radarFilterMode = MutableStateFlow(RadarFilterMode.ALL)
    val radarFilterMode: StateFlow<RadarFilterMode> = _radarFilterMode.asStateFlow()

    private val _activePostIdForComments = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            institutionRepo.ensureProfileExists()
        }
    }

    val profileState: StateFlow<UiState<UserProfile?>> = institutionRepo.observeProfile(currentUserId)
        .toUiStateFlow("Erro ao carregar perfil")

    val schoolsState: StateFlow<UiState<List<School>>> = institutionRepo.observeMySchools(currentUserId)
        .toUiStateFlow("Erro ao carregar escolas")

    val membershipsState: StateFlow<UiState<List<SchoolMember>>> = institutionRepo.observeMyMemberships(currentUserId)
        .toUiStateFlow("Erro ao carregar vínculos institucionais")

    val activeSchool: StateFlow<School?> = combine(
        schoolsState,
        profileState,
        _selectedSchoolIdOverride
    ) { schoolsUi, profileUi, overrideId ->
        val schools = (schoolsUi as? UiState.Success)?.data.orEmpty()
        val preferredId = overrideId ?: (profileUi as? UiState.Success)?.data?.activeSchoolId
        schools.firstOrNull { it.id == preferredId } ?: schools.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    val schoolUnits: StateFlow<List<SchoolUnit>> = activeSchool
        .flatMapLatest { school ->
            if (school == null) flowOf(emptyList())
            else institutionRepo.observeSchoolUnits(school.id, currentUserId)
                .catch { e -> unwrapOrRethrow(e, "schoolUnits"); emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val schoolResourcesState: StateFlow<UiState<List<SchoolResource>>> = activeSchool
        .flatMapLatest { school ->
            if (school == null) flowOf(UiState.Success(emptyList()))
            else institutionRepo.observeSchoolResources(school.id, currentUserId)
                .toUiStateFlow("Erro ao carregar Radar de Recursos")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val experiencesState: StateFlow<UiState<List<Experience>>> = catalogRepo.observePublishedExperiences()
        .map { remote ->
            val merged = (remote + PleiadesOfficialCatalog.officialExperiences)
                .distinctBy { it.id.ifBlank { it.title } }
            UiState.Success(merged) as UiState<List<Experience>>
        }
        .catch { e ->
            val msg = unwrapOrRethrow(e, "experiences")
            emit(UiState.Error(msg))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val myAuthoredExperiences: StateFlow<List<Experience>> = catalogRepo.observeMyAuthoredExperiences(currentUserId)
        .catch { e -> unwrapOrRethrow(e, "myExperiences"); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val adminExperiencesQueue: StateFlow<List<Experience>> = if (isPleiadesAdmin) {
        catalogRepo.observeAllExperiencesForAdmin()
            .catch { e -> unwrapOrRethrow(e, "adminExperiences"); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())
    } else {
        MutableStateFlow(emptyList())
    }

    val curriculumSkills: StateFlow<List<CurriculumSkill>> = catalogRepo.observeValidatedSkills()
        .map { remote ->
            (remote + PleiadesOfficialCatalog.officialSkills).distinctBy { it.code }
        }
        .catch { e ->
            unwrapOrRethrow(e, "curriculumSkills")
            emit(PleiadesOfficialCatalog.officialSkills)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), PleiadesOfficialCatalog.officialSkills)

    val collections: StateFlow<List<ThematicCollection>> = combine(
        catalogRepo.observePublicCollections().catch { e -> unwrapOrRethrow(e, "publicCols"); emit(emptyList()) },
        catalogRepo.observeMyCollections(currentUserId).catch { e -> unwrapOrRethrow(e, "myCols"); emit(emptyList()) }
    ) { pub, mine ->
        (mine + pub + PleiadesOfficialCatalog.officialCollections).distinctBy { it.id.ifBlank { it.title } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), PleiadesOfficialCatalog.officialCollections)

    val favorites: StateFlow<List<FavoriteItem>> = catalogRepo.observeFavorites(currentUserId)
        .catch { e -> unwrapOrRethrow(e, "favorites"); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val applicationLogs: StateFlow<List<ApplicationLog>> = catalogRepo.observeApplicationLogs(currentUserId)
        .catch { e -> unwrapOrRethrow(e, "applicationLogs"); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val resourceMatches: StateFlow<List<ResourceMatchResult>> = combine(
        experiencesState,
        schoolResourcesState
    ) { expUi, resUi ->
        val experiences = (expUi as? UiState.Success)?.data ?: PleiadesOfficialCatalog.officialExperiences
        val resources = (resUi as? UiState.Success)?.data.orEmpty()
        experiences.map { exp ->
            PleiadesOfficialCatalog.matchExperienceWithSchoolResources(exp, resources)
        }.sortedBy { it.status.ordinal }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val filteredMatches: StateFlow<List<ResourceMatchResult>> = combine(
        resourceMatches,
        _filterState,
        _radarFilterMode
    ) { matches, filter, radarMode ->
        matches.filter { item ->
            val exp = item.experience
            val q = filter.query.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                exp.title.lowercase().contains(q) ||
                exp.description.lowercase().contains(q) ||
                exp.bnccCodes.any { it.lowercase().contains(q) } ||
                exp.bnccComputingCodes.any { it.lowercase().contains(q) } ||
                exp.requiredResources.any { it.lowercase().contains(q) } ||
                exp.subjects.any { it.lowercase().contains(q) }

            val matchesStage = filter.stageFilter == "Todas" || exp.stage == filter.stageFilter
            val matchesSubject = filter.subjectFilter == "Todas" ||
                exp.subjects.any { it.equals(filter.subjectFilter, ignoreCase = true) }
            val matchesAxis = filter.computingAxisFilter == "Todos" ||
                exp.computingAxes.any { it.equals(filter.computingAxisFilter, ignoreCase = true) }
            val matchesDuration = exp.durationMinutes <= filter.maxDurationMinutes
            val matchesSchoolRes = !filter.onlyWithSchoolResources ||
                item.status == ResourceMatchStatus.READY_WITH_SCHOOL_RESOURCES
            val matchesUnplugged = !filter.onlyUnplugged || exp.unplugged
            val matchesLowCost = !filter.onlyLowCost || exp.lowCost
            val matchesTech = !filter.onlyWithTechnology || exp.usesTechnology
            val matchesAccessibility = !filter.onlyAccessibilityFocus || exp.accessibilityAdaptations.isNotBlank()

            val matchesRadarMode = when (radarMode) {
                RadarFilterMode.ALL -> true
                RadarFilterMode.SCHOOL_RESOURCES -> item.status == ResourceMatchStatus.READY_WITH_SCHOOL_RESOURCES
                RadarFilterMode.ALTERNATIVES -> exp.alternativeResources.isNotEmpty()
                RadarFilterMode.UNPLUGGED -> exp.unplugged
                RadarFilterMode.LOW_COST -> exp.lowCost
                RadarFilterMode.TECHNOLOGY -> exp.usesTechnology
            }

            matchesQuery && matchesStage && matchesSubject && matchesAxis &&
                matchesDuration && matchesSchoolRes && matchesUnplugged &&
                matchesLowCost && matchesTech && matchesAccessibility && matchesRadarMode
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val projectsState: StateFlow<UiState<List<Project>>> = combine(
        collabRepo.observeMyProjects(currentUserId).catch { e -> unwrapOrRethrow(e, "myProjects"); emit(emptyList()) },
        collabRepo.observePublicProjects().catch { e -> unwrapOrRethrow(e, "publicProjects"); emit(emptyList()) }
    ) { mine, pub ->
        UiState.Success((mine + pub).distinctBy { it.id }) as UiState<List<Project>>
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val communityPostsState: StateFlow<UiState<List<CommunityPost>>> = collabRepo.observeCommunityPosts()
        .map { posts -> posts.sortedByDescending { it.createdAt?.seconds ?: 0L } }
        .toUiStateFlow("Erro ao carregar Comunidade")

    val activePostComments: StateFlow<List<PostComment>> = _activePostIdForComments
        .flatMapLatest { postId ->
            if (postId == null) flowOf(emptyList())
            else collabRepo.observeComments(postId)
                .catch { e -> unwrapOrRethrow(e, "comments"); emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val notifications: StateFlow<List<NotificationItem>> = collabRepo.observeNotifications(currentUserId)
        .map { list -> list.sortedByDescending { it.createdAt?.seconds ?: 0L } }
        .catch { e -> unwrapOrRethrow(e, "notifications"); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val myNetworks: StateFlow<List<Network>> = institutionRepo.observeMyNetworks(currentUserId)
        .catch { e -> unwrapOrRethrow(e, "networks"); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val networkSchools: StateFlow<List<NetworkSchool>> = institutionRepo.observeNetworkSchools(currentUserId)
        .catch { e -> unwrapOrRethrow(e, "networkSchools"); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val incomingInvitations: StateFlow<List<Invitation>> = if (currentUserEmail.isNotBlank()) {
        institutionRepo.observeInvitationsForEmail(currentUserEmail.lowercase())
            .catch { e -> unwrapOrRethrow(e, "incomingInvites"); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())
    } else {
        MutableStateFlow(emptyList())
    }

    val sentInvitations: StateFlow<List<Invitation>> = institutionRepo.observeSentInvitations(currentUserId)
        .catch { e -> unwrapOrRethrow(e, "sentInvites"); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val plans: StateFlow<List<SubscriptionPlan>> = institutionRepo.observePlans()
        .map { remote -> if (remote.isEmpty()) PleiadesOfficialCatalog.officialPlans else remote }
        .catch { e -> unwrapOrRethrow(e, "plans"); emit(PleiadesOfficialCatalog.officialPlans) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), PleiadesOfficialCatalog.officialPlans)

    val reports: StateFlow<List<ModerationReport>> = collabRepo.observeReports(isPleiadesAdmin, currentUserId)
        .catch { e -> unwrapOrRethrow(e, "reports"); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val auditLogs: StateFlow<List<AuditLog>> = if (isPleiadesAdmin) {
        institutionRepo.observeAuditLogsForAdmin()
            .map { logs -> logs.sortedByDescending { it.createdAt?.seconds ?: 0L } }
            .catch { e -> unwrapOrRethrow(e, "auditLogs"); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())
    } else {
        MutableStateFlow(emptyList())
    }

    // --- UI ACTIONS ---

    fun selectRole(role: OrbitaRole) {
        if (role == OrbitaRole.ADMIN_PLEIADES && !isPleiadesAdmin) {
            emitFeedback("O perfil Administração Pleiades exige credencial autorizada.")
            return
        }
        _selectedRole.value = role
    }

    fun selectActiveSchool(schoolId: String) {
        _selectedSchoolIdOverride.value = schoolId
    }

    fun updateFilter(transform: (ExperienceFilterState) -> ExperienceFilterState) {
        _filterState.value = transform(_filterState.value)
    }

    fun setRadarFilterMode(mode: RadarFilterMode) {
        _radarFilterMode.value = mode
    }

    fun openPostComments(postId: String?) {
        _activePostIdForComments.value = postId
    }

    fun toggleFavorite(experience: Experience, isFavorite: Boolean) {
        viewModelScope.launch {
            catalogRepo.toggleFavorite(experience, isFavorite).fold(
                onSuccess = {
                    emitFeedback(if (isFavorite) "Removida dos favoritos." else "Experiência salva nos favoritos.")
                },
                onFailure = { e -> emitFeedback(friendlyFirestoreMessage(e, "Erro ao atualizar favorito.")) }
            )
        }
    }

    fun recordApplication(
        experience: Experience,
        classGroupLabel: String,
        appliedDateLabel: String,
        adaptationNotes: String,
        reflectionNotes: String,
        evidencesSummary: String,
        shareWithCommunity: Boolean
    ) {
        viewModelScope.launch {
            val school = activeSchool.value
            catalogRepo.recordApplicationLog(
                experience = experience,
                classGroupLabel = classGroupLabel,
                appliedDateLabel = appliedDateLabel,
                adaptationNotes = adaptationNotes,
                reflectionNotes = reflectionNotes,
                evidencesSummary = evidencesSummary,
                sharedWithCommunity = shareWithCommunity,
                schoolId = school?.id,
                schoolName = school?.name
            ).fold(
                onSuccess = {
                    if (shareWithCommunity) {
                        collabRepo.createCommunityPost(
                            postType = "experiencia_aplicada",
                            title = "Relato: ${experience.title.take(100)}",
                            content = buildString {
                                if (adaptationNotes.isNotBlank()) append("Adaptação: $adaptationNotes\n")
                                if (evidencesSummary.isNotBlank()) append("Evidências: $evidencesSummary")
                            }.ifBlank { "Experiência aplicada com a turma $classGroupLabel." },
                            authorRoleLabel = _selectedRole.value.shortLabel,
                            schoolName = school?.name,
                            relatedExperienceId = experience.id,
                            relatedExperienceTitle = experience.title,
                            tags = (experience.subjects + experience.modality).take(6)
                        )
                    }
                    emitFeedback("Registro pedagógico salvo no seu espaço privado.")
                },
                onFailure = { e -> emitFeedback(friendlyFirestoreMessage(e, "Erro ao salvar registro.")) }
            )
        }
    }

    fun submitExperienceProposal(experience: Experience, submitForReview: Boolean) {
        viewModelScope.launch {
            catalogRepo.submitExperienceDraft(experience, submitForReview).fold(
                onSuccess = {
                    emitFeedback(
                        if (submitForReview) "Experiência enviada para curadoria Pleiades."
                        else "Rascunho salvo com sucesso."
                    )
                },
                onFailure = { e -> emitFeedback(friendlyFirestoreMessage(e, "Erro ao salvar experiência.")) }
            )
        }
    }

    fun reviewExperienceAsAdmin(experienceId: String, newStatus: String, notes: String) {
        viewModelScope.launch {
            catalogRepo.reviewExperienceAsAdmin(experienceId, newStatus, notes).fold(
                onSuccess = { emitFeedback("Status editorial atualizado para '$newStatus'.") },
                onFailure = { e -> emitFeedback(friendlyFirestoreMessage(e, "Erro na curadoria.")) }
            )
        }
    }

    fun seedOfficialCatalogAsAdmin() {
        viewModelScope.launch {
            catalogRepo.seedOfficialCatalogIfAdmin().fold(
                onSuccess = { count -> emitFeedback("$count registros oficiais BNCC/Experiências sincronizados no Firestore.") },
                onFailure = { e -> emitFeedback(friendlyFirestoreMessage(e, "Erro ao sincronizar base oficial.")) }
            )
        }
    }

    fun createSchool(name: String, city: String, state: String, inepCode: String?) {
        viewModelScope.launch {
            institutionRepo.createSchool(name, city, state, inepCode).fold(
                onSuccess = { newId ->
                    _selectedSchoolIdOverride.value = newId
                    collabRepo.createOwnNotification(
                        "institucional",
                        "Escola cadastrada no Radar",
                        "A escola '$name' foi criada com Unidade Sede. Agora cadastre seus recursos reais."
                    )
                    emitFeedback("Escola cadastrada e conectada ao Radar de Recursos.")
                },
                onFailure = { e -> emitFeedback(friendlyFirestoreMessage(e, "Erro ao cadastrar escola.")) }
            )
        }
    }

    fun createUnit(unitName: String, address: String?, city: String) {
        val school = activeSchool.value ?: run {
            emitFeedback("Selecione ou cadastre uma escola primeiro.")
            return
        }
        viewModelScope.launch {
            institutionRepo.createSchoolUnit(school, unitName, address, city).fold(
                onSuccess = { emitFeedback("Unidade '$unitName' adicionada.") },
                onFailure = { e -> emitFeedback(friendlyFirestoreMessage(e, "Erro ao criar unidade.")) }
            )
        }
    }

    fun addSchoolResource(
        unit: SchoolUnit?,
        name: String,
        category: String,
        description: String,
        quantity: Int,
        availability: String,
        conservation: String,
        notes: String?,
        responsibleName: String
    ) {
        val school = activeSchool.value ?: run {
            emitFeedback("Cadastre ou selecione uma escola para inventariar recursos.")
            return
        }
        viewModelScope.launch {
            institutionRepo.addSchoolResource(
                school = school,
                unitId = unit?.id,
                unitName = unit?.name,
                name = name,
                category = category,
                description = description,
                quantity = quantity,
                availability = availability,
                conservation = conservation,
                notes = notes,
                responsibleName = responsibleName
            ).fold(
                onSuccess = { emitFeedback("Recurso '$name' adicionado ao Radar.") },
                onFailure = { e -> emitFeedback(friendlyFirestoreMessage(e, "Erro ao cadastrar recurso.")) }
            )
        }
    }

    fun updateResourceStatus(resourceId: String, availability: String, conservation: String, quantity: Int) {
        viewModelScope.launch {
            institutionRepo.updateSchoolResourceStatus(resourceId, availability, conservation, quantity).fold(
                onSuccess = { emitFeedback("Status do recurso atualizado.") },
                onFailure = { e -> emitFeedback(friendlyFirestoreMessage(e, "Erro ao atualizar recurso.")) }
            )
        }
    }

    fun deleteResource(resourceId: String) {
        viewModelScope.launch {
            institutionRepo.deleteSchoolResource(resourceId).fold(
                onSuccess = { emitFeedback("Recurso removido do inventário.") },
                onFailure = { e -> emitFeedback(friendlyFirestoreMessage(e, "Erro ao remover recurso.")) }
            )
        }
    }

    fun inviteMember(email: String, role: String) {
        val school = activeSchool.value ?: run {
            emitFeedback("Selecione uma escola ativa.")
            return
        }
        viewModelScope.launch {
            institutionRepo.createInvitation(school, email, role).fold(
                onSuccess = { code -> emitFeedback("Convite gerado (código $code) para $email.") },
                onFailure = { e -> emitFeedback(friendlyFirestoreMessage(e, "Erro ao enviar convite.")) }
            )
        }
    }

    fun acceptInvitation(invitation: Invitation) {
        viewModelScope.launch {
            institutionRepo.acceptInvitation(invitation).fold(
                onSuccess = {
                    _selectedSchoolIdOverride.value = invitation.schoolId
                    emitFeedback("Vínculo aceito em ${invitation.schoolName}.")
                },
                onFailure = { e -> emitFeedback(friendlyFirestoreMessage(e, "Erro ao aceitar convite.")) }
            )
        }
    }

    fun createNetwork(name: String, networkType: String, region: String?) {
        viewModelScope.launch {
            institutionRepo.createNetwork(name, networkType, region, activeSchool.value).fold(
                onSuccess = { emitFeedback("Rede '$name' cadastrada com sucesso.") },
                onFailure = { e -> emitFeedback(friendlyFirestoreMessage(e, "Erro ao cadastrar rede.")) }
            )
        }
    }

    fun createThematicCollection(title: String, theme: String, description: String, experienceIds: List<String>, visibility: String) {
        viewModelScope.launch {
            catalogRepo.createThematicCollection(title, theme, description, experienceIds, visibility, activeSchool.value?.id).fold(
                onSuccess = { emitFeedback("Coleção temática '$title' criada.") },
                onFailure = { e -> emitFeedback(friendlyFirestoreMessage(e, "Erro ao criar coleção.")) }
            )
        }
    }

    fun createProject(
        title: String,
        description: String,
        challenge: String,
        objectives: List<String>,
        stages: List<String>,
        subjects: List<String>,
        gradeLevel: String,
        experienceIds: List<String>,
        resourceNames: List<String>,
        deadline: String,
        visibility: String
    ) {
        viewModelScope.launch {
            val school = activeSchool.value
            collabRepo.createProject(
                title = title,
                description = description,
                challenge = challenge,
                objectives = objectives,
                stages = stages,
                subjects = subjects,
                gradeLevel = gradeLevel,
                experienceIds = experienceIds,
                resourceNames = resourceNames,
                deadline = deadline,
                visibility = visibility,
                schoolId = school?.id,
                schoolName = school?.name
            ).fold(
                onSuccess = { emitFeedback("Projeto interdisciplinar '$title' criado.") },
                onFailure = { e -> emitFeedback(friendlyFirestoreMessage(e, "Erro ao criar projeto.")) }
            )
        }
    }

    fun updateProjectProgress(projectId: String, newStatus: String, evidencesSummary: String) {
        viewModelScope.launch {
            collabRepo.updateProjectProgress(projectId, newStatus, evidencesSummary).fold(
                onSuccess = { emitFeedback("Andamento do projeto atualizado.") },
                onFailure = { e -> emitFeedback(friendlyFirestoreMessage(e, "Erro ao atualizar projeto.")) }
            )
        }
    }

    fun duplicateProjectAsTemplate(project: Project) {
        createProject(
            title = "${project.title} (Modelo)",
            description = project.description,
            challenge = project.challenge,
            objectives = project.objectives,
            stages = project.stages,
            subjects = project.subjects,
            gradeLevel = project.gradeLevel,
            experienceIds = project.experienceIds,
            resourceNames = project.resourceNames,
            deadline = project.deadline,
            visibility = "privado"
        )
    }

    fun createCommunityPost(
        postType: String,
        title: String,
        content: String,
        relatedExperience: Experience?,
        tags: List<String>
    ) {
        viewModelScope.launch {
            collabRepo.createCommunityPost(
                postType = postType,
                title = title,
                content = content,
                authorRoleLabel = _selectedRole.value.shortLabel,
                schoolName = activeSchool.value?.name,
                relatedExperienceId = relatedExperience?.id,
                relatedExperienceTitle = relatedExperience?.title,
                tags = tags
            ).fold(
                onSuccess = { emitFeedback("Publicação enviada para a Comunidade Pleiades.") },
                onFailure = { e -> emitFeedback(friendlyFirestoreMessage(e, "Erro ao publicar.")) }
            )
        }
    }

    fun reactToPost(post: CommunityPost) {
        viewModelScope.launch {
            collabRepo.reactToPost(post).onFailure { e ->
                emitFeedback(friendlyFirestoreMessage(e, "Erro ao registrar reação."))
            }
        }
    }

    fun addComment(post: CommunityPost, content: String) {
        viewModelScope.launch {
            collabRepo.addComment(post, content, _selectedRole.value.shortLabel).fold(
                onSuccess = { emitFeedback("Comentário publicado.") },
                onFailure = { e -> emitFeedback(friendlyFirestoreMessage(e, "Erro ao comentar.")) }
            )
        }
    }

    fun submitReport(targetType: String, targetId: String, reason: String, details: String) {
        viewModelScope.launch {
            collabRepo.submitReport(targetType, targetId, reason, details).fold(
                onSuccess = { emitFeedback("Denúncia registrada para moderação Pleiades.") },
                onFailure = { e -> emitFeedback(friendlyFirestoreMessage(e, "Erro ao enviar denúncia.")) }
            )
        }
    }

    fun resolveReport(reportId: String, newStatus: String) {
        viewModelScope.launch {
            collabRepo.resolveReportAsAdmin(reportId, newStatus).fold(
                onSuccess = { emitFeedback("Denúncia marcada como '$newStatus'.") },
                onFailure = { e -> emitFeedback(friendlyFirestoreMessage(e, "Erro ao moderar denúncia.")) }
            )
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            collabRepo.markNotificationRead(notificationId)
        }
    }

    fun updateProfileAndPreferences(
        displayName: String,
        areaOfPractice: String,
        city: String?,
        state: String?,
        notifyInvites: Boolean,
        notifyComments: Boolean,
        notifyProjects: Boolean,
        notifyCuratorship: Boolean
    ) {
        val current = (profileState.value as? UiState.Success)?.data
        viewModelScope.launch {
            institutionRepo.updateProfile(
                displayName = displayName,
                areaOfPractice = areaOfPractice,
                teachingStages = current?.teachingStages ?: listOf("Ensino Fundamental"),
                subjectsOfInterest = current?.subjectsOfInterest ?: listOf("Ciências", "Computação"),
                city = city,
                state = state,
                activeRole = _selectedRole.value.key,
                activeSchoolId = activeSchool.value?.id,
                activeNetworkId = current?.activeNetworkId,
                notifyInvites = notifyInvites,
                notifyComments = notifyComments,
                notifyProjects = notifyProjects,
                notifyCuratorship = notifyCuratorship
            ).fold(
                onSuccess = { emitFeedback("Perfil e preferências atualizados.") },
                onFailure = { e -> emitFeedback(friendlyFirestoreMessage(e, "Erro ao atualizar perfil.")) }
            )
        }
    }

    fun buildLgpdDataSummary(): String {
        val profile = (profileState.value as? UiState.Success)?.data
        val schools = (schoolsState.value as? UiState.Success)?.data.orEmpty()
        val logs = applicationLogs.value
        val favs = favorites.value
        return buildString {
            appendLine("=== EXPORTAÇÃO DE DADOS (LGPD) — PLEIADES ÓRBITA ===")
            appendLine("UID: $currentUserId")
            appendLine("Nome: ${profile?.displayName ?: "-"}")
            appendLine("E-mail: $currentUserEmail")
            appendLine("Área de atuação: ${profile?.areaOfPractice ?: "-"}")
            appendLine("Escolas vinculadas: ${schools.joinToString { it.name }.ifBlank { "Nenhuma" }}")
            appendLine("Experiências favoritadas: ${favs.size}")
            appendLine("Registros privados de aplicação: ${logs.size}")
            appendLine("Nota: O Pleiades Órbita não armazena dados pessoais de estudantes.")
        }
    }

    fun deleteAccountProfile(onComplete: () -> Unit) {
        viewModelScope.launch {
            institutionRepo.deleteOwnProfileData().fold(
                onSuccess = {
                    emitFeedback("Dados de perfil removidos conforme LGPD.")
                    onComplete()
                },
                onFailure = { e -> emitFeedback(friendlyFirestoreMessage(e, "Erro ao excluir dados.")) }
            )
        }
    }

    private fun emitFeedback(message: String) {
        _feedbackMessages.tryEmit(message)
    }

    private fun <T> Flow<T>.toUiStateFlow(fallbackError: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val msg = unwrapOrRethrow(error, fallbackError)
                emit(UiState.Error(msg))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private fun unwrapOrRethrow(error: Throwable, contextLabel: String): String {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Stream error in $contextLabel", rootError)
        return friendlyFirestoreMessage(rootError, contextLabel)
    }
}
