package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.ApplicationLog
import com.example.data.model.CurriculumSkill
import com.example.data.model.Experience
import com.example.data.model.FavoriteItem
import com.example.data.model.ThematicCollection
import com.example.data.seed.PleiadesOfficialCatalog
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CatalogRepository(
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

    fun observePublishedExperiences(): Flow<List<Experience>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("experiences")
                .whereEqualTo("editorialStatus", "publicada")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Experience::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "experiences")
                    throw error
                }
        )
    }

    fun observeMyAuthoredExperiences(userId: String): Flow<List<Experience>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("experiences")
                .whereEqualTo("authorId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Experience::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "experiences")
                    throw error
                }
        )
    }

    fun observeAllExperiencesForAdmin(): Flow<List<Experience>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("experiences")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Experience::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "experiences")
                    throw error
                }
        )
    }

    fun observeValidatedSkills(): Flow<List<CurriculumSkill>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("curriculumSkills")
                .whereEqualTo("validationStatus", "validada")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CurriculumSkill::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "curriculumSkills")
                    throw error
                }
        )
    }

    fun observePublicCollections(): Flow<List<ThematicCollection>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("collections")
                .whereEqualTo("visibility", "publica")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ThematicCollection::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "collections")
                    throw error
                }
        )
    }

    fun observeMyCollections(userId: String): Flow<List<ThematicCollection>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("collections")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ThematicCollection::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "collections")
                    throw error
                }
        )
    }

    fun observeFavorites(userId: String): Flow<List<FavoriteItem>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$userId/favorites"
        emitAll(
            db.collection("users").document(userId).collection("favorites")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FavoriteItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, path)
                    throw error
                }
        )
    }

    fun observeApplicationLogs(userId: String): Flow<List<ApplicationLog>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$userId/applications"
        emitAll(
            db.collection("users").document(userId).collection("applications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ApplicationLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, path)
                    throw error
                }
        )
    }

    suspend fun toggleFavorite(experience: Experience, isCurrentlyFavorite: Boolean): Result<Unit> {
        var path = "users/unauthenticated/favorites/${experience.id}"
        return try {
            val uid = requireUserId()
            require(experience.id.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("favorites").document(experience.id)
            path = docRef.path
            if (isCurrentlyFavorite) {
                docRef.delete().await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "experienceId" to experience.id,
                        "experienceTitle" to experience.title.take(180),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun recordApplicationLog(
        experience: Experience,
        classGroupLabel: String,
        appliedDateLabel: String,
        adaptationNotes: String,
        reflectionNotes: String,
        evidencesSummary: String,
        sharedWithCommunity: Boolean,
        schoolId: String?,
        schoolName: String?
    ): Result<Unit> {
        var path = "users/unauthenticated/applications"
        return try {
            val uid = requireUserId()
            require(classGroupLabel.trim().isNotEmpty()) { "Informe a identificação da turma (sem dados pessoais de alunos)." }
            val docRef = db.collection("users").document(uid).collection("applications").document()
            path = docRef.path
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("experienceId", experience.id)
                put("experienceTitle", experience.title.take(180))
                put("classGroupLabel", classGroupLabel.trim().take(80))
                put("appliedDateLabel", appliedDateLabel.trim().take(40))
                put("adaptationNotes", adaptationNotes.trim().take(1500))
                put("reflectionNotes", reflectionNotes.trim().take(1500))
                put("evidencesSummary", evidencesSummary.trim().take(1500))
                put("sharedWithCommunity", sharedWithCommunity)
                schoolId?.takeIf { it.isNotBlank() }?.let { put("schoolId", it.take(128)) }
                schoolName?.takeIf { it.isNotBlank() }?.let { put("schoolName", it.take(160)) }
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitExperienceDraft(
        experience: Experience,
        submitForReview: Boolean
    ): Result<String> {
        var path = "experiences"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
            val authorName = (user?.displayName ?: user?.email ?: "Educador").take(120)
            require(experience.title.trim().length >= 3) { "O título deve ter pelo menos 3 caracteres." }
            require(experience.description.trim().length >= 10) { "A descrição deve ter pelo menos 10 caracteres." }
            require(experience.mobilizingQuestion.trim().length >= 5) { "Informe uma pergunta mobilizadora." }
            require(experience.challenge.trim().length >= 5) { "Informe o desafio pedagógico." }

            val docRef = if (experience.id.isNotBlank() && experience.editorialStatus in listOf("rascunho", "correcao_solicitada")) {
                db.collection("experiences").document(experience.id)
            } else {
                db.collection("experiences").document()
            }
            path = docRef.path
            val targetStatus = if (submitForReview) "em_revisao" else "rascunho"

            if (experience.id.isBlank()) {
                val payload = mapOf(
                    "title" to experience.title.trim().take(180),
                    "description" to experience.description.trim().take(1500),
                    "mobilizingQuestion" to experience.mobilizingQuestion.trim().take(400),
                    "challenge" to experience.challenge.trim().take(600),
                    "gradeLevel" to experience.gradeLevel.ifBlank { "Ensino Fundamental" }.take(80),
                    "stage" to experience.stage.ifBlank { "Ensino Fundamental I" }.take(80),
                    "subjects" to experience.subjects.take(10),
                    "interdisciplinaryLinks" to experience.interdisciplinaryLinks.take(10),
                    "bnccCodes" to experience.bnccCodes.take(12),
                    "bnccComputingCodes" to experience.bnccComputingCodes.take(12),
                    "computingAxes" to experience.computingAxes.take(5),
                    "objectives" to experience.objectives.take(10),
                    "durationMinutes" to experience.durationMinutes.coerceIn(5, 1200),
                    "requiredResources" to experience.requiredResources.take(20),
                    "alternativeResources" to experience.alternativeResources.take(20),
                    "modality" to experience.modality.ifBlank { "Presencial" }.take(60),
                    "lowCost" to experience.lowCost,
                    "unplugged" to experience.unplugged,
                    "usesTechnology" to experience.usesTechnology,
                    "preparation" to experience.preparation.take(1500),
                    "stepByStep" to experience.stepByStep.take(20),
                    "mediationQuestions" to experience.mediationQuestions.take(15),
                    "accessibilityAdaptations" to experience.accessibilityAdaptations.take(1200),
                    "learningEvidences" to experience.learningEvidences.take(1200),
                    "assessment" to experience.assessment.take(1200),
                    "variations" to experience.variations.take(1200),
                    "references" to experience.references.take(1200),
                    "authorId" to uid,
                    "authorName" to authorName,
                    "editorialStatus" to targetStatus,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to experience.title.trim().take(180),
                        "description" to experience.description.trim().take(1500),
                        "mobilizingQuestion" to experience.mobilizingQuestion.trim().take(400),
                        "challenge" to experience.challenge.trim().take(600),
                        "gradeLevel" to experience.gradeLevel.take(80),
                        "stage" to experience.stage.take(80),
                        "subjects" to experience.subjects.take(10),
                        "interdisciplinaryLinks" to experience.interdisciplinaryLinks.take(10),
                        "bnccCodes" to experience.bnccCodes.take(12),
                        "bnccComputingCodes" to experience.bnccComputingCodes.take(12),
                        "computingAxes" to experience.computingAxes.take(5),
                        "objectives" to experience.objectives.take(10),
                        "durationMinutes" to experience.durationMinutes.coerceIn(5, 1200),
                        "requiredResources" to experience.requiredResources.take(20),
                        "alternativeResources" to experience.alternativeResources.take(20),
                        "modality" to experience.modality.take(60),
                        "lowCost" to experience.lowCost,
                        "unplugged" to experience.unplugged,
                        "usesTechnology" to experience.usesTechnology,
                        "preparation" to experience.preparation.take(1500),
                        "stepByStep" to experience.stepByStep.take(20),
                        "mediationQuestions" to experience.mediationQuestions.take(15),
                        "accessibilityAdaptations" to experience.accessibilityAdaptations.take(1200),
                        "learningEvidences" to experience.learningEvidences.take(1200),
                        "assessment" to experience.assessment.take(1200),
                        "variations" to experience.variations.take(1200),
                        "references" to experience.references.take(1200),
                        "editorialStatus" to targetStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun reviewExperienceAsAdmin(
        experienceId: String,
        newStatus: String,
        reviewNotes: String
    ): Result<Unit> {
        val path = "experiences/$experienceId"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
            val reviewerName = (user?.displayName ?: "Curadoria Pleiades").take(120)
            db.document(path).update(
                mapOf(
                    "editorialStatus" to newStatus,
                    "reviewerId" to uid,
                    "reviewerName" to reviewerName,
                    "reviewNotes" to reviewNotes.trim().take(1000),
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

    suspend fun createThematicCollection(
        title: String,
        theme: String,
        description: String,
        experienceIds: List<String>,
        visibility: String,
        schoolId: String?
    ): Result<Unit> {
        var path = "collections"
        return try {
            val uid = requireUserId()
            val creatorName = (auth.currentUser?.displayName ?: "Coordenação").take(120)
            require(title.trim().length >= 3) { "Informe o título da coleção." }
            val docRef = db.collection("collections").document()
            path = docRef.path
            val payload = buildMap<String, Any> {
                put("title", title.trim().take(140))
                put("theme", theme.trim().take(80))
                put("description", description.trim().take(800))
                put("experienceIds", experienceIds.take(40))
                put("visibility", visibility)
                put("memberUids", listOf(uid))
                schoolId?.takeIf { it.isNotBlank() }?.let { put("schoolId", it.take(128)) }
                put("createdBy", uid)
                put("creatorName", creatorName)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun seedOfficialCatalogIfAdmin(): Result<Int> {
        return try {
            val user = auth.currentUser ?: throw IllegalStateException("Sessão obrigatória.")
            if (!AuthManager.isVerifiedPleiadesAdmin(user)) {
                return Result.failure(IllegalStateException("Somente administradores Pleiades podem sincronizar a base oficial."))
            }
            var count = 0
            val batch = db.batch()
            for (skill in PleiadesOfficialCatalog.officialSkills) {
                val ref = db.collection("curriculumSkills").document(skill.id)
                batch.set(
                    ref,
                    mapOf(
                        "code" to skill.code,
                        "officialText" to skill.officialText,
                        "stage" to skill.stage,
                        "gradeRange" to skill.gradeRange,
                        "area" to skill.area,
                        "subject" to skill.subject,
                        "computingAxis" to skill.computingAxis,
                        "knowledgeObject" to skill.knowledgeObject,
                        "sourceDocument" to skill.sourceDocument,
                        "sourceSection" to skill.sourceSection,
                        "validationStatus" to skill.validationStatus,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            for (exp in PleiadesOfficialCatalog.officialExperiences) {
                val ref = db.collection("experiences").document(exp.id)
                batch.set(
                    ref,
                    mapOf(
                        "title" to exp.title,
                        "description" to exp.description,
                        "mobilizingQuestion" to exp.mobilizingQuestion,
                        "challenge" to exp.challenge,
                        "gradeLevel" to exp.gradeLevel,
                        "stage" to exp.stage,
                        "subjects" to exp.subjects,
                        "interdisciplinaryLinks" to exp.interdisciplinaryLinks,
                        "bnccCodes" to exp.bnccCodes,
                        "bnccComputingCodes" to exp.bnccComputingCodes,
                        "computingAxes" to exp.computingAxes,
                        "objectives" to exp.objectives,
                        "durationMinutes" to exp.durationMinutes,
                        "requiredResources" to exp.requiredResources,
                        "alternativeResources" to exp.alternativeResources,
                        "modality" to exp.modality,
                        "lowCost" to exp.lowCost,
                        "unplugged" to exp.unplugged,
                        "usesTechnology" to exp.usesTechnology,
                        "preparation" to exp.preparation,
                        "stepByStep" to exp.stepByStep,
                        "mediationQuestions" to exp.mediationQuestions,
                        "accessibilityAdaptations" to exp.accessibilityAdaptations,
                        "learningEvidences" to exp.learningEvidences,
                        "assessment" to exp.assessment,
                        "variations" to exp.variations,
                        "references" to exp.references,
                        "authorId" to user.uid,
                        "authorName" to exp.authorName,
                        "editorialStatus" to "publicada",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            for (plan in PleiadesOfficialCatalog.officialPlans) {
                val ref = db.collection("plans").document(plan.id)
                batch.set(
                    ref,
                    mapOf(
                        "code" to plan.code,
                        "name" to plan.name,
                        "priceLabel" to plan.priceLabel,
                        "billingPeriod" to plan.billingPeriod,
                        "maxUsers" to plan.maxUsers,
                        "maxUnits" to plan.maxUnits,
                        "features" to plan.features,
                        "status" to plan.status,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }
            batch.commit().await()
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "officialCatalogSeed")
            Result.failure(e)
        }
    }

    private fun logStreamErrorIfActive(error: Throwable, uid: String, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val ex = firestoreError ?: (error as? Exception) ?: return
        if (auth.currentUser?.uid == uid) {
            handleFirestoreError(ex, OperationType.LIST, path)
        }
    }
}
