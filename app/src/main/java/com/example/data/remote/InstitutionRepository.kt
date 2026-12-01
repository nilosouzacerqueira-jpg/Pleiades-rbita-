package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.AuditLog
import com.example.data.model.Invitation
import com.example.data.model.Network
import com.example.data.model.NetworkSchool
import com.example.data.model.School
import com.example.data.model.SchoolMember
import com.example.data.model.SchoolResource
import com.example.data.model.SchoolUnit
import com.example.data.model.SubscriptionPlan
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class InstitutionRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Sessão Google obrigatória.")

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "profiles/$userId"
        emitAll(
            db.collection("profiles").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, path)
                    throw error
                }
        )
    }

    suspend fun ensureProfileExists(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Não autenticado"))
        val path = "profiles/$uid"
        return try {
            val docRef = db.collection("profiles").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val user = auth.currentUser!!
                val profile = UserProfile(
                    uid = uid,
                    displayName = (user.displayName ?: "Educador(a) Pleiades").take(120),
                    email = (user.email ?: "educador@pleiades.local").take(200),
                    photoUrl = user.photoUrl?.toString(),
                    areaOfPractice = "Educação Básica",
                    teachingStages = listOf("Ensino Fundamental I", "Ensino Fundamental II"),
                    subjectsOfInterest = listOf("Ciências", "Computação", "Matemática"),
                    activeRole = "professor",
                    status = "ativo"
                )
                docRef.set(profile.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        displayName: String,
        areaOfPractice: String,
        teachingStages: List<String>,
        subjectsOfInterest: List<String>,
        city: String?,
        state: String?,
        activeRole: String,
        activeSchoolId: String?,
        activeNetworkId: String?,
        notifyInvites: Boolean,
        notifyComments: Boolean,
        notifyProjects: Boolean,
        notifyCuratorship: Boolean
    ): Result<Unit> {
        var path = "profiles/unknown"
        return try {
            val uid = requireUserId()
            require(displayName.trim().length >= 2) { "O nome deve ter pelo menos 2 caracteres." }
            val safeRole = if (activeRole in listOf("professor", "coordenador", "gestor_escolar", "gestor_rede")) {
                activeRole
            } else "professor"
            path = "profiles/$uid"
            val updates = buildMap<String, Any> {
                put("displayName", displayName.trim().take(120))
                put("areaOfPractice", areaOfPractice.trim().take(120))
                put("teachingStages", teachingStages.take(10))
                put("subjectsOfInterest", subjectsOfInterest.take(15))
                city?.trim()?.takeIf { it.isNotBlank() }?.let { put("city", it.take(100)) }
                state?.trim()?.takeIf { it.isNotBlank() }?.let { put("state", it.take(40)) }
                put("activeRole", safeRole)
                activeSchoolId?.takeIf { it.isNotBlank() }?.let { put("activeSchoolId", it.take(128)) }
                activeNetworkId?.takeIf { it.isNotBlank() }?.let { put("activeNetworkId", it.take(128)) }
                put("notifyInvites", notifyInvites)
                put("notifyComments", notifyComments)
                put("notifyProjects", notifyProjects)
                put("notifyCuratorship", notifyCuratorship)
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("profiles").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeMySchools(userId: String): Flow<List<School>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("schools")
                .whereArrayContains("staffUids", userId)
                .snapshots()
                .map { it.toObjects(School::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "schools")
                    throw error
                }
        )
    }

    fun observeSchoolUnits(schoolId: String, userId: String): Flow<List<SchoolUnit>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("schoolUnits")
                .whereEqualTo("schoolId", schoolId)
                .whereArrayContains("staffUids", userId)
                .snapshots()
                .map { it.toObjects(SchoolUnit::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "schoolUnits")
                    throw error
                }
        )
    }

    fun observeMyMemberships(userId: String): Flow<List<SchoolMember>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("schoolMembers")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { it.toObjects(SchoolMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "schoolMembers")
                    throw error
                }
        )
    }

    fun observeSchoolResources(schoolId: String, userId: String): Flow<List<SchoolResource>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("schoolResources")
                .whereEqualTo("schoolId", schoolId)
                .whereArrayContains("staffUids", userId)
                .snapshots()
                .map { it.toObjects(SchoolResource::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "schoolResources")
                    throw error
                }
        )
    }

    fun observeMyNetworks(userId: String): Flow<List<Network>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("networks")
                .whereArrayContains("managerUids", userId)
                .snapshots()
                .map { it.toObjects(Network::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "networks")
                    throw error
                }
        )
    }

    fun observeNetworkSchools(userId: String): Flow<List<NetworkSchool>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("networkSchools")
                .whereArrayContains("managerUids", userId)
                .snapshots()
                .map { it.toObjects(NetworkSchool::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "networkSchools")
                    throw error
                }
        )
    }

    fun observeInvitationsForEmail(email: String): Flow<List<Invitation>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("invitations")
                .whereEqualTo("invitedEmail", email)
                .snapshots()
                .map { it.toObjects(Invitation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "invitations")
                    throw error
                }
        )
    }

    fun observeSentInvitations(userId: String): Flow<List<Invitation>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("invitations")
                .whereEqualTo("createdBy", userId)
                .snapshots()
                .map { it.toObjects(Invitation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "invitations")
                    throw error
                }
        )
    }

    fun observePlans(): Flow<List<SubscriptionPlan>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("plans")
                .whereEqualTo("status", "ativo")
                .snapshots()
                .map { it.toObjects(SubscriptionPlan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "plans")
                    throw error
                }
        )
    }

    fun observeAuditLogsForAdmin(): Flow<List<AuditLog>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("auditLogs")
                .snapshots()
                .map { it.toObjects(AuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "auditLogs")
                    throw error
                }
        )
    }

    suspend fun createSchool(
        name: String,
        city: String,
        state: String,
        inepCode: String?,
        planTier: String = "orbita_escola"
    ): Result<String> {
        var path = "schools"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
            val userName = (user?.displayName ?: "Gestor(a)").take(120)
            val userEmail = (user?.email ?: "gestor@pleiades.local").take(200)
            require(name.trim().length >= 2) { "Nome da escola obrigatório." }
            require(city.trim().length >= 2) { "Município obrigatório." }
            require(state.trim().length >= 2) { "UF obrigatória." }

            val schoolRef = db.collection("schools").document()
            val unitRef = db.collection("schoolUnits").document()
            val memberRef = db.collection("schoolMembers").document("${schoolRef.id}_$uid")
            val auditRef = db.collection("auditLogs").document()
            path = schoolRef.path

            val schoolPayload = buildMap<String, Any> {
                put("name", name.trim().take(160))
                inepCode?.trim()?.takeIf { it.isNotBlank() }?.let { put("inepCode", it.take(32)) }
                put("city", city.trim().take(100))
                put("state", state.trim().take(40))
                put("planTier", planTier)
                put("ownerId", uid)
                put("staffUids", listOf(uid))
                put("managerUids", listOf(uid))
                put("unitsCount", 1)
                put("status", "ativo")
                put("createdBy", uid)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            schoolRef.set(schoolPayload).await()

            unitRef.set(
                mapOf(
                    "schoolId" to schoolRef.id,
                    "schoolName" to name.trim().take(160),
                    "name" to "Unidade Sede",
                    "city" to city.trim().take(100),
                    "ownerId" to uid,
                    "staffUids" to listOf(uid),
                    "status" to "ativo",
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            memberRef.set(
                mapOf(
                    "schoolId" to schoolRef.id,
                    "schoolName" to name.trim().take(160),
                    "unitId" to unitRef.id,
                    "userId" to uid,
                    "userName" to userName,
                    "userEmail" to userEmail,
                    "role" to "gestor_escolar",
                    "managerUids" to listOf(uid),
                    "status" to "ativo",
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            db.collection("profiles").document(uid).update(
                mapOf(
                    "activeSchoolId" to schoolRef.id,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            auditRef.set(
                mapOf(
                    "actorId" to uid,
                    "actorEmail" to userEmail,
                    "action" to "CREATE_SCHOOL",
                    "targetType" to "school",
                    "targetId" to schoolRef.id,
                    "summary" to "Escola '${name.trim().take(80)}' cadastrada com Unidade Sede.",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(schoolRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun createSchoolUnit(
        school: School,
        unitName: String,
        address: String?,
        city: String
    ): Result<Unit> {
        var path = "schoolUnits"
        return try {
            val uid = requireUserId()
            require(unitName.trim().length >= 2) { "Nome da unidade obrigatório." }
            val ref = db.collection("schoolUnits").document()
            path = ref.path
            val payload = buildMap<String, Any> {
                put("schoolId", school.id)
                put("schoolName", school.name.take(160))
                put("name", unitName.trim().take(140))
                address?.trim()?.takeIf { it.isNotBlank() }?.let { put("address", it.take(240)) }
                put("city", city.ifBlank { school.city }.trim().take(100))
                put("ownerId", school.ownerId.ifBlank { uid })
                put("staffUids", (school.staffUids + uid).distinct().take(50))
                put("status", "ativo")
                put("createdBy", uid)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            ref.set(payload).await()
            db.collection("schools").document(school.id).update(
                mapOf(
                    "unitsCount" to (school.unitsCount + 1),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addSchoolResource(
        school: School,
        unitId: String?,
        unitName: String?,
        name: String,
        category: String,
        description: String,
        quantity: Int,
        availability: String,
        conservation: String,
        notes: String?,
        responsibleName: String
    ): Result<Unit> {
        var path = "schoolResources"
        return try {
            val uid = requireUserId()
            require(name.trim().length >= 2) { "Informe o nome do recurso." }
            require(quantity >= 0) { "Quantidade não pode ser negativa." }
            val ref = db.collection("schoolResources").document()
            path = ref.path
            val payload = buildMap<String, Any> {
                put("schoolId", school.id)
                put("schoolName", school.name.take(160))
                unitId?.takeIf { it.isNotBlank() }?.let { put("unitId", it.take(128)) }
                unitName?.takeIf { it.isNotBlank() }?.let { put("unitName", it.take(140)) }
                put("name", name.trim().take(140))
                put("category", category.trim().take(80))
                put("description", description.trim().take(600))
                put("quantity", quantity.coerceIn(0, 100000))
                put("availability", availability)
                put("conservation", conservation)
                notes?.trim()?.takeIf { it.isNotBlank() }?.let { put("notes", it.take(500)) }
                put("responsibleName", responsibleName.ifBlank { auth.currentUser?.displayName ?: "Equipe Escolar" }.take(120))
                put("ownerId", school.ownerId.ifBlank { uid })
                put("staffUids", (school.staffUids + uid).distinct().take(50))
                put("createdBy", uid)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSchoolResourceStatus(
        resourceId: String,
        availability: String,
        conservation: String,
        quantity: Int
    ): Result<Unit> {
        val path = "schoolResources/$resourceId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "availability" to availability,
                    "conservation" to conservation,
                    "quantity" to quantity.coerceIn(0, 100000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSchoolResource(resourceId: String): Result<Unit> {
        val path = "schoolResources/$resourceId"
        return try {
            requireUserId()
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun createInvitation(
        school: School,
        invitedEmail: String,
        role: String
    ): Result<String> {
        var path = "invitations"
        return try {
            val uid = requireUserId()
            require(invitedEmail.contains("@")) { "Informe um e-mail válido." }
            val code = "ORB-" + UUID.randomUUID().toString().take(6).uppercase()
            val ref = db.collection("invitations").document()
            path = ref.path
            ref.set(
                mapOf(
                    "schoolId" to school.id,
                    "schoolName" to school.name.take(160),
                    "invitedEmail" to invitedEmail.trim().lowercase().take(200),
                    "role" to role,
                    "inviteCode" to code,
                    "createdBy" to uid,
                    "status" to "pendente",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun acceptInvitation(invitation: Invitation): Result<Unit> {
        val path = "invitations/${invitation.id}"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser!!
            db.document(path).update(
                mapOf(
                    "status" to "aceito",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val memberRef = db.collection("schoolMembers").document("${invitation.schoolId}_$uid")
            memberRef.set(
                mapOf(
                    "schoolId" to invitation.schoolId,
                    "schoolName" to invitation.schoolName.take(160),
                    "userId" to uid,
                    "userName" to (user.displayName ?: "Educador").take(120),
                    "userEmail" to (user.email ?: invitation.invitedEmail).take(200),
                    "role" to invitation.role,
                    "managerUids" to listOf(invitation.createdBy),
                    "status" to "ativo",
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createNetwork(
        name: String,
        networkType: String,
        region: String?,
        linkedSchool: School?
    ): Result<String> {
        var path = "networks"
        return try {
            val uid = requireUserId()
            require(name.trim().length >= 2) { "Nome da rede obrigatório." }
            val ref = db.collection("networks").document()
            path = ref.path
            val payload = buildMap<String, Any> {
                put("name", name.trim().take(160))
                put("networkType", networkType)
                region?.trim()?.takeIf { it.isNotBlank() }?.let { put("region", it.take(120)) }
                put("ownerId", uid)
                put("managerUids", listOf(uid))
                put("schoolCount", if (linkedSchool != null) 1 else 0)
                put("status", "ativo")
                put("createdBy", uid)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            ref.set(payload).await()

            if (linkedSchool != null) {
                db.collection("networkSchools").document("${ref.id}_${linkedSchool.id}").set(
                    mapOf(
                        "networkId" to ref.id,
                        "schoolId" to linkedSchool.id,
                        "schoolName" to linkedSchool.name.take(160),
                        "unitCount" to linkedSchool.unitsCount,
                        "resourceCount" to 0,
                        "appliedCount" to 0,
                        "projectCount" to 0,
                        "managerUids" to listOf(uid),
                        "status" to "ativo",
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteOwnProfileData(): Result<Unit> {
        var path = "profiles"
        return try {
            val uid = requireUserId()
            path = "profiles/$uid"
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun logStreamErrorIfActive(error: Throwable, uid: String, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val ex = firestoreError ?: (error as? Exception) ?: return
        if (auth.currentUser?.uid == uid) {
            handleFirestoreError(ex, OperationType.LIST, path)
        }
    }
}
