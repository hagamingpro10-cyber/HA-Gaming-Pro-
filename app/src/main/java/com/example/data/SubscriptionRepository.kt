package com.example.data

import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.model.NotificationType
import com.example.model.PaymentProvider
import com.example.model.PaymentStatus
import com.example.model.SubscriptionPayment
import com.example.model.VipTier
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date

class SubscriptionRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun requireUid(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Connexion requise.")

    fun observeUserPayments(userId: String): Flow<List<SubscriptionPayment>> =
        db.collection("payments")
            .whereEqualTo("userId", userId)
            .limit(20)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    SubscriptionPayment::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    fun observeAllPaymentsAdmin(): Flow<List<SubscriptionPayment>> =
        db.collection("payments")
            .limit(150)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    SubscriptionPayment::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }

    suspend fun createSubscriptionOrder(
        tier: VipTier,
        provider: PaymentProvider,
        accountReference: String,
        proofNote: String = "",
        customAmountFcfa: Long? = null,
        customDurationDays: Long? = null,
        customPlanLabel: String? = null
    ): Result<String> {
        val docRef = db.collection("payments").document()
        return try {
            val uid = requireUid()
            val user = auth.currentUser!!
            require(tier != VipTier.FREE) { "Sélectionnez une formule VIP payante." }
            val cleanRef = accountReference.trim().take(120)
            require(cleanRef.length >= 3) { "Veuillez indiquer une référence ou un numéro valide." }

            val finalAmount = (customAmountFcfa ?: tier.priceFcfa).coerceIn(1L, 1_000_000L)
            val finalDays = (customDurationDays ?: tier.durationDays).coerceIn(1L, 3650L)
            val finalNote = buildString {
                if (!customPlanLabel.isNullOrBlank() && !customPlanLabel.equals(tier.label, ignoreCase = true)) {
                    append("[Formule: ${customPlanLabel.trim()}] ")
                }
                append(proofNote.trim())
            }.trim().take(300)

            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "userEmail" to (user.email ?: user.phoneNumber ?: "user@hagaming.pro").take(120),
                "userName" to (user.displayName ?: "Membre").take(60),
                "planTier" to tier.name,
                "amountFcfa" to finalAmount,
                "durationDays" to finalDays,
                "provider" to provider.name,
                "accountReference" to cleanRef,
                "status" to PaymentStatus.PENDING.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            finalNote.takeIf { it.isNotEmpty() }?.let {
                payload["proofNote"] = it
            }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminConfirmPayment(payment: SubscriptionPayment): Result<Unit> {
        val paymentPath = "payments/${payment.id}"
        return try {
            requireUid()
            val expiresMillis = System.currentTimeMillis() +
                payment.durationDays.coerceAtLeast(7L) * 24L * 60L * 60L * 1000L

            val batch = db.batch()
            batch.update(
                db.collection("payments").document(payment.id),
                mapOf(
                    "status" to PaymentStatus.CONFIRMED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("users").document(payment.userId),
                mapOf(
                    "vipTier" to payment.planTier,
                    "vipExpiresAt" to Timestamp(Date(expiresMillis)),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val notifRef = db.collection("notifications").document()
            batch.set(
                notifRef,
                mapOf(
                    "title" to "Abonnement ${payment.resolvedTier().label} activé !",
                    "body" to "Votre paiement de ${payment.amountFcfa} FCFA via ${payment.resolvedProvider().label} a été confirmé.",
                    "type" to NotificationType.VIP.name,
                    "targetUserId" to payment.userId,
                    "targetRoute" to "vip",
                    "targetId" to payment.id,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, paymentPath)
            Result.failure(e)
        }
    }

    suspend fun adminRejectPayment(paymentId: String): Result<Unit> {
        val path = "payments/$paymentId"
        return try {
            requireUid()
            db.collection("payments").document(paymentId).update(
                mapOf(
                    "status" to PaymentStatus.REJECTED.name,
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
}
