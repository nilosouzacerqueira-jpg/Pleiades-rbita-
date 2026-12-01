package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.CommunityPost
import com.example.data.model.ModerationReport
import com.example.data.model.NotificationItem
import com.example.data.model.PostComment
import com.example.data.model.Project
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

class CollaborationRepository(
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

    fun observeMyProjects(userId: String): Flow<List<Project>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        emitAll(
            db.collection("projects")
                .whereArrayContains("participantUids", userId)
                .snapshots()
                .map { it.toObjects(Project::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "projects")
                    throw error
                }
        )
    }

    fun observePublicProjects(): Flow<List<Project>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("projects")
                .whereEqualTo("visibility", "publico")
                .snapshots()
                .map { it.toObjects(Project::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "projects")
                    throw error
                }
        )
    }

    fun observeCommunityPosts(): Flow<List<CommunityPost>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("communityPosts")
                .whereEqualTo("status", "ativo")
                .snapshots()
                .map { it.toObjects(CommunityPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "communityPosts")
                    throw error
                }
        )
    }

    fun observeComments(postId: String): Flow<List<PostComment>> = flow {
        val uid = requireUserId()
        val path = "communityPosts/$postId/comments"
        emitAll(
            db.collection("communityPosts").document(postId).collection("comments")
                .whereEqualTo("status", "ativo")
                .snapshots()
                .map { it.toObjects(PostComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, path)
                    throw error
                }
        )
    }

    fun observeReports(isAdmin: Boolean, userId: String): Flow<List<ModerationReport>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val query = if (isAdmin) {
            db.collection("reports")
        } else {
            db.collection("reports").whereEqualTo("reporterId", userId)
        }
        emitAll(
            query.snapshots()
                .map { it.toObjects(ModerationReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "reports")
                    throw error
                }
        )
    }

    fun observeNotifications(userId: String): Flow<List<NotificationItem>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$userId/notifications"
        emitAll(
            db.collection("users").document(userId).collection("notifications")
                .snapshots()
                .map { it.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, path)
                    throw error
                }
        )
    }

    suspend fun createProject(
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
        visibility: String,
        schoolId: String?,
        schoolName: String?
    ): Result<String> {
        var path = "projects"
        return try {
            val uid = requireUserId()
            val ownerName = (auth.currentUser?.displayName ?: "Educador").take(120)
            require(title.trim().length >= 3) { "Título do projeto deve ter pelo menos 3 caracteres." }
            require(description.trim().length >= 5) { "Descrição do projeto obrigatória." }
            val ref = db.collection("projects").document()
            path = ref.path
            val payload = buildMap<String, Any> {
                put("title", title.trim().take(160))
                put("description", description.trim().take(1500))
                put("challenge", challenge.ifBlank { "Desafio interdisciplinar" }.trim().take(600))
                put("objectives", objectives.take(10))
                put("stages", stages.ifEmpty { listOf("1. Diagnóstico de recursos", "2. Desenvolvimento", "3. Socialização") }.take(15))
                put("subjects", subjects.take(10))
                put("gradeLevel", gradeLevel.ifBlank { "Ensino Fundamental" }.take(80))
                put("experienceIds", experienceIds.take(15))
                put("resourceNames", resourceNames.take(20))
                put("deadline", deadline.trim().take(60))
                put("status", "planejamento")
                put("visibility", visibility)
                put("evidencesSummary", "")
                put("ownerId", uid)
                put("ownerName", ownerName)
                schoolId?.takeIf { it.isNotBlank() }?.let { put("schoolId", it.take(128)) }
                schoolName?.takeIf { it.isNotBlank() }?.let { put("schoolName", it.take(160)) }
                put("participantUids", listOf(uid))
                put("createdBy", uid)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProjectProgress(
        projectId: String,
        newStatus: String,
        evidencesSummary: String
    ): Result<Unit> {
        val path = "projects/$projectId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "status" to newStatus,
                    "evidencesSummary" to evidencesSummary.trim().take(1500),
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

    suspend fun createCommunityPost(
        postType: String,
        title: String,
        content: String,
        authorRoleLabel: String,
        schoolName: String?,
        relatedExperienceId: String?,
        relatedExperienceTitle: String?,
        tags: List<String>
    ): Result<String> {
        var path = "communityPosts"
        return try {
            val uid = requireUserId()
            val authorName = (auth.currentUser?.displayName ?: "Educador(a)").take(120)
            require(title.trim().length >= 3) { "Título da publicação deve ter pelo menos 3 caracteres." }
            require(content.trim().length >= 5) { "Escreva o conteúdo da publicação." }
            val ref = db.collection("communityPosts").document()
            path = ref.path
            val payload = buildMap<String, Any> {
                put("authorId", uid)
                put("authorName", authorName)
                put("authorRole", authorRoleLabel.take(60))
                schoolName?.takeIf { it.isNotBlank() }?.let { put("schoolName", it.take(160)) }
                put("postType", postType)
                put("title", title.trim().take(160))
                put("content", content.trim().take(2500))
                relatedExperienceId?.takeIf { it.isNotBlank() }?.let { put("relatedExperienceId", it.take(128)) }
                relatedExperienceTitle?.takeIf { it.isNotBlank() }?.let { put("relatedExperienceTitle", it.take(180)) }
                put("tags", tags.take(8))
                put("reactionCount", 0)
                put("commentCount", 0)
                put("status", "ativo")
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun reactToPost(post: CommunityPost): Result<Unit> {
        val path = "communityPosts/${post.id}"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "reactionCount" to (post.reactionCount + 1),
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

    suspend fun addComment(post: CommunityPost, content: String, authorRoleLabel: String): Result<Unit> {
        val path = "communityPosts/${post.id}/comments"
        return try {
            val uid = requireUserId()
            val authorName = (auth.currentUser?.displayName ?: "Educador(a)").take(120)
            require(content.trim().isNotEmpty()) { "Comentário não pode ficar vazio." }
            val commentRef = db.collection("communityPosts").document(post.id).collection("comments").document()
            commentRef.set(
                mapOf(
                    "postId" to post.id,
                    "authorId" to uid,
                    "authorName" to authorName,
                    "authorRole" to authorRoleLabel.take(60),
                    "content" to content.trim().take(1000),
                    "status" to "ativo",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("communityPosts").document(post.id).update(
                mapOf(
                    "commentCount" to (post.commentCount + 1),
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

    suspend fun submitReport(targetType: String, targetId: String, reason: String, details: String): Result<Unit> {
        var path = "reports"
        return try {
            val uid = requireUserId()
            require(reason.trim().length >= 3) { "Informe o motivo da denúncia." }
            val ref = db.collection("reports").document()
            path = ref.path
            ref.set(
                mapOf(
                    "targetType" to targetType,
                    "targetId" to targetId.take(128),
                    "reason" to reason.trim().take(120),
                    "details" to details.trim().take(800),
                    "reporterId" to uid,
                    "status" to "pendente",
                    "createdAt" to FieldValue.serverTimestamp(),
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

    suspend fun resolveReportAsAdmin(reportId: String, newStatus: String): Result<Unit> {
        val path = "reports/$reportId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "status" to newStatus,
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

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        var path = "notifications/$notificationId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("notifications").document(notificationId)
            path = ref.path
            ref.update(mapOf("read" to true)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createOwnNotification(category: String, title: String, body: String): Result<Unit> {
        var path = "notifications"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("notifications").document()
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "category" to category.take(60),
                    "title" to title.take(160),
                    "body" to body.take(600),
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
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
