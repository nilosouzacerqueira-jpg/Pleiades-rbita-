package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

enum class OrbitaRole(val key: String, val label: String, val shortLabel: String) {
    PROFESSOR("professor", "Professor(a)", "Professor"),
    COORDENADOR("coordenador", "Coordenador(a) Pedagógico(a)", "Coordenação"),
    GESTOR_ESCOLAR("gestor_escolar", "Gestor(a) Escolar", "Gestão Escolar"),
    GESTOR_REDE("gestor_rede", "Gestor(a) de Rede", "Rede"),
    ADMIN_PLEIADES("admin_pleiades", "Administração Pleiades", "Admin Pleiades");

    companion object {
        fun fromKey(raw: String?): OrbitaRole =
            entries.firstOrNull { it.key == raw } ?: PROFESSOR
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val areaOfPractice: String = "",
    val teachingStages: List<String> = emptyList(),
    val subjectsOfInterest: List<String> = emptyList(),
    val city: String? = null,
    val state: String? = null,
    val activeRole: String = OrbitaRole.PROFESSOR.key,
    val activeSchoolId: String? = null,
    val activeNetworkId: String? = null,
    val status: String = "ativo",
    val notifyInvites: Boolean = true,
    val notifyComments: Boolean = true,
    val notifyProjects: Boolean = true,
    val notifyCuratorship: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("uid", uid)
        put("displayName", displayName.trim().take(120))
        put("email", email.trim().take(200))
        photoUrl?.takeIf { it.isNotBlank() }?.let { put("photoUrl", it.take(500)) }
        put("areaOfPractice", areaOfPractice.trim().take(120))
        put("teachingStages", teachingStages.take(10))
        put("subjectsOfInterest", subjectsOfInterest.take(15))
        city?.takeIf { it.isNotBlank() }?.let { put("city", it.trim().take(100)) }
        state?.takeIf { it.isNotBlank() }?.let { put("state", it.trim().take(40)) }
        put("activeRole", if (activeRole in listOf("professor", "coordenador", "gestor_escolar", "gestor_rede")) activeRole else "professor")
        activeSchoolId?.takeIf { it.isNotBlank() }?.let { put("activeSchoolId", it.take(128)) }
        activeNetworkId?.takeIf { it.isNotBlank() }?.let { put("activeNetworkId", it.take(128)) }
        put("status", status)
        put("notifyInvites", notifyInvites)
        put("notifyComments", notifyComments)
        put("notifyProjects", notifyProjects)
        put("notifyCuratorship", notifyCuratorship)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class School(
    @DocumentId val id: String = "",
    val name: String = "",
    val inepCode: String? = null,
    val city: String = "",
    val state: String = "",
    val networkId: String? = null,
    val planTier: String = "orbita_escola",
    val ownerId: String = "",
    val staffUids: List<String> = emptyList(),
    val managerUids: List<String> = emptyList(),
    val unitsCount: Int = 1,
    val status: String = "ativo",
    val createdBy: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SchoolUnit(
    @DocumentId val id: String = "",
    val schoolId: String = "",
    val schoolName: String = "",
    val name: String = "",
    val address: String? = null,
    val city: String = "",
    val ownerId: String = "",
    val staffUids: List<String> = emptyList(),
    val status: String = "ativo",
    val createdBy: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SchoolMember(
    @DocumentId val id: String = "",
    val schoolId: String = "",
    val schoolName: String = "",
    val unitId: String? = null,
    val userId: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val role: String = "professor",
    val managerUids: List<String> = emptyList(),
    val status: String = "ativo",
    val createdBy: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SchoolResource(
    @DocumentId val id: String = "",
    val schoolId: String = "",
    val schoolName: String = "",
    val unitId: String? = null,
    val unitName: String? = null,
    val name: String = "",
    val category: String = "",
    val description: String = "",
    val quantity: Int = 1,
    val availability: String = "disponivel",
    val conservation: String = "bom",
    val notes: String? = null,
    val responsibleName: String = "",
    val ownerId: String = "",
    val staffUids: List<String> = emptyList(),
    val createdBy: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Network(
    @DocumentId val id: String = "",
    val name: String = "",
    val networkType: String = "municipal",
    val region: String? = null,
    val ownerId: String = "",
    val managerUids: List<String> = emptyList(),
    val schoolCount: Int = 0,
    val status: String = "ativo",
    val createdBy: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NetworkSchool(
    @DocumentId val id: String = "",
    val networkId: String = "",
    val schoolId: String = "",
    val schoolName: String = "",
    val unitCount: Int = 1,
    val resourceCount: Int = 0,
    val appliedCount: Int = 0,
    val projectCount: Int = 0,
    val managerUids: List<String> = emptyList(),
    val status: String = "ativo",
    val createdBy: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Experience(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val mobilizingQuestion: String = "",
    val challenge: String = "",
    val gradeLevel: String = "",
    val stage: String = "",
    val subjects: List<String> = emptyList(),
    val interdisciplinaryLinks: List<String> = emptyList(),
    val bnccCodes: List<String> = emptyList(),
    val bnccComputingCodes: List<String> = emptyList(),
    val computingAxes: List<String> = emptyList(),
    val objectives: List<String> = emptyList(),
    val durationMinutes: Int = 50,
    val requiredResources: List<String> = emptyList(),
    val alternativeResources: List<String> = emptyList(),
    val modality: String = "Presencial",
    val lowCost: Boolean = false,
    val unplugged: Boolean = false,
    val usesTechnology: Boolean = false,
    val preparation: String = "",
    val stepByStep: List<String> = emptyList(),
    val mediationQuestions: List<String> = emptyList(),
    val accessibilityAdaptations: String = "",
    val learningEvidences: String = "",
    val assessment: String = "",
    val variations: String = "",
    val references: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val reviewerId: String? = null,
    val reviewerName: String? = null,
    val reviewNotes: String? = null,
    val editorialStatus: String = "rascunho",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CurriculumSkill(
    @DocumentId val id: String = "",
    val code: String = "",
    val officialText: String = "",
    val stage: String = "",
    val gradeRange: String = "",
    val area: String = "",
    val subject: String = "",
    val computingAxis: String = "",
    val knowledgeObject: String = "",
    val sourceDocument: String = "",
    val sourceSection: String = "",
    val validationStatus: String = "validada",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ThematicCollection(
    @DocumentId val id: String = "",
    val title: String = "",
    val theme: String = "",
    val description: String = "",
    val experienceIds: List<String> = emptyList(),
    val visibility: String = "publica",
    val memberUids: List<String> = emptyList(),
    val schoolId: String? = null,
    val networkId: String? = null,
    val createdBy: String = "",
    val creatorName: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val experienceId: String = "",
    val experienceTitle: String = "",
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ApplicationLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val experienceId: String = "",
    val experienceTitle: String = "",
    val classGroupLabel: String = "",
    val appliedDateLabel: String = "",
    val adaptationNotes: String = "",
    val reflectionNotes: String = "",
    val evidencesSummary: String = "",
    val sharedWithCommunity: Boolean = false,
    val schoolId: String? = null,
    val schoolName: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Project(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val challenge: String = "",
    val objectives: List<String> = emptyList(),
    val stages: List<String> = emptyList(),
    val subjects: List<String> = emptyList(),
    val gradeLevel: String = "",
    val experienceIds: List<String> = emptyList(),
    val resourceNames: List<String> = emptyList(),
    val deadline: String = "",
    val status: String = "planejamento",
    val visibility: String = "privado",
    val evidencesSummary: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val schoolId: String? = null,
    val schoolName: String? = null,
    val networkId: String? = null,
    val participantUids: List<String> = emptyList(),
    val createdBy: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorRole: String = "",
    val schoolName: String? = null,
    val postType: String = "relato_pratica",
    val title: String = "",
    val content: String = "",
    val relatedExperienceId: String? = null,
    val relatedExperienceTitle: String? = null,
    val tags: List<String> = emptyList(),
    val reactionCount: Int = 0,
    val commentCount: Int = 0,
    val status: String = "ativo",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PostComment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorRole: String = "",
    val content: String = "",
    val status: String = "ativo",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ModerationReport(
    @DocumentId val id: String = "",
    val targetType: String = "post",
    val targetId: String = "",
    val reason: String = "",
    val details: String = "",
    val reporterId: String = "",
    val status: String = "pendente",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = "novidades",
    val title: String = "",
    val body: String = "",
    val read: Boolean = false,
    val targetRoute: String? = null,
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Invitation(
    @DocumentId val id: String = "",
    val schoolId: String = "",
    val schoolName: String = "",
    val networkId: String? = null,
    val unitId: String? = null,
    val invitedEmail: String = "",
    val role: String = "professor",
    val inviteCode: String = "",
    val createdBy: String = "",
    val status: String = "pendente",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SubscriptionPlan(
    @DocumentId val id: String = "",
    val code: String = "",
    val name: String = "",
    val priceLabel: String = "",
    val billingPeriod: String = "",
    val maxUsers: Int = 1,
    val maxUnits: Int = 1,
    val features: List<String> = emptyList(),
    val status: String = "ativo",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val actorId: String = "",
    val actorEmail: String = "",
    val action: String = "",
    val targetType: String = "",
    val targetId: String = "",
    val summary: String = "",
    val createdAt: Timestamp? = null
)

// Domain model para o Motor de Correspondência do Radar de Recursos
enum class ResourceMatchStatus(val label: String) {
    READY_WITH_SCHOOL_RESOURCES("Pronta com recursos da escola"),
    READY_WITH_ALTERNATIVES("Viável com alternativa / desplugada"),
    MISSING_RESOURCES("Requer recursos não cadastrados")
}

data class ResourceMatchResult(
    val experience: Experience,
    val status: ResourceMatchStatus,
    val matchedSchoolResources: List<SchoolResource>,
    val missingRequiredLabels: List<String>
)
