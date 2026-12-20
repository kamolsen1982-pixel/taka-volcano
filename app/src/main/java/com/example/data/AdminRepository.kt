package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.Timestamp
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AdminRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    private fun requireAdminUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Admin authentication required.")

    // ---------- Real-time Admin Streams ----------

    fun observeAllUsers(): Flow<List<UserProfile>> =
        db.collection("users").snapshots()
            .map { it.toObjects(UserProfile::class.java, est).sortedByDescending { u -> u.createdAt ?: Timestamp(0, 0) } }
            .catch { handleError(it, OperationType.LIST, "users"); throw it }

    fun observeAllWallets(): Flow<List<Wallet>> =
        db.collection("wallets").snapshots()
            .map { it.toObjects(Wallet::class.java, est) }
            .catch { handleError(it, OperationType.LIST, "wallets"); throw it }

    fun observeAllTasks(): Flow<List<EarningTask>> =
        db.collection("tasks").snapshots()
            .map { it.toObjects(EarningTask::class.java, est).sortedByDescending { t -> t.createdAt ?: Timestamp(0, 0) } }
            .catch { handleError(it, OperationType.LIST, "tasks"); throw it }

    fun observeAllSubmissions(): Flow<List<TaskSubmission>> =
        db.collection("task_submissions").snapshots()
            .map { it.toObjects(TaskSubmission::class.java, est).sortedByDescending { s -> s.createdAt ?: Timestamp(0, 0) } }
            .catch { handleError(it, OperationType.LIST, "task_submissions"); throw it }

    fun observeAllSmsRecords(): Flow<List<SmsRecord>> =
        db.collection("sms_records").snapshots()
            .map { it.toObjects(SmsRecord::class.java, est).sortedByDescending { s -> s.createdAt ?: Timestamp(0, 0) } }
            .catch { handleError(it, OperationType.LIST, "sms_records"); throw it }

    fun observeAllWithdrawals(): Flow<List<WithdrawalRequest>> =
        db.collection("withdrawals").snapshots()
            .map { it.toObjects(WithdrawalRequest::class.java, est).sortedByDescending { w -> w.createdAt ?: Timestamp(0, 0) } }
            .catch { handleError(it, OperationType.LIST, "withdrawals"); throw it }

    fun observeAllReferrals(): Flow<List<ReferralRecord>> =
        db.collection("referrals").snapshots()
            .map { it.toObjects(ReferralRecord::class.java, est).sortedByDescending { r -> r.createdAt ?: Timestamp(0, 0) } }
            .catch { handleError(it, OperationType.LIST, "referrals"); throw it }

    fun observeAllAnnouncements(): Flow<List<Announcement>> =
        db.collection("announcements").snapshots()
            .map { it.toObjects(Announcement::class.java, est).sortedByDescending { a -> a.updatedAt ?: a.createdAt ?: Timestamp(0, 0) } }
            .catch { handleError(it, OperationType.LIST, "announcements"); throw it }

    fun observeAdminLogs(): Flow<List<AdminLog>> =
        db.collection("admin_logs").snapshots()
            .map { it.toObjects(AdminLog::class.java, est).sortedByDescending { l -> l.createdAt ?: Timestamp(0, 0) } }
            .catch { handleError(it, OperationType.LIST, "admin_logs"); throw it }

    fun observeWhatsAppRequests(): Flow<List<WhatsAppConnectionRequest>> =
        db.collection("whatsapp_connection_requests").snapshots()
            .map { it.toObjects(WhatsAppConnectionRequest::class.java, est).sortedByDescending { r -> r.created_at ?: Timestamp(0, 0) } }
            .catch { handleError(it, OperationType.LIST, "whatsapp_connection_requests"); throw it }

    // ---------- WhatsApp Connection Management (Privacy-Safe, No Fake Pairing Codes) ----------

    suspend fun updateWhatsAppRequestStatus(
        request: WhatsAppConnectionRequest,
        newStatus: String,
        adminNote: String
    ): Result<Unit> = runAdminOp(OperationType.UPDATE, "whatsapp_connection_requests/${request.id}") { adminUid ->
        val safeStatus = newStatus.lowercase()
        require(safeStatus in listOf("pending_approval", "waiting_for_connection", "failed", "rejected", "disabled")) {
            "Admin cannot manually mark a WhatsApp session Active or generate pairing codes."
        }
        val reqDocId = request.id.ifBlank { request.request_id }
        val verifiedStatus = when (safeStatus) {
            "waiting_for_connection" -> "waiting_for_connection"
            "failed" -> "failed"
            "rejected" -> "rejected"
            "disabled" -> "disabled"
            else -> "unverified"
        }
        val userSummaryStatus = when (safeStatus) {
            "waiting_for_connection", "pending_approval" -> "pending_auth"
            else -> "disconnected"
        }
        val reqRef = db.collection("whatsapp_connection_requests").document(reqDocId)
        val userRef = db.collection("users").document(request.user_id)
        val notifId = "wa_status_${reqDocId}_${safeStatus}_${System.currentTimeMillis()}"
        val notifRef = db.collection("notifications").document(notifId)
        val cleanNote = adminNote.trim().take(500)

        val statusLabel = when (safeStatus) {
            "waiting_for_connection" -> "Waiting for Connection"
            "pending_approval" -> "Pending Approval"
            "failed" -> "Failed"
            "rejected" -> "Rejected"
            else -> "Disabled"
        }
        val notifBody = when (safeStatus) {
            "waiting_for_connection" ->
                "Your request for ${request.whatsapp_number} was approved by Admin and is Waiting for Connection. Official pairing code will appear privately once delivered by the WhatsApp linking backend."
            "rejected" ->
                "Your WhatsApp request for ${request.whatsapp_number} was Rejected. $cleanNote".trim()
            "failed" ->
                "Your WhatsApp connection for ${request.whatsapp_number} was marked Failed. $cleanNote".trim()
            "disabled" ->
                "Your WhatsApp connection request for ${request.whatsapp_number} was Disabled by Admin. $cleanNote".trim()
            else ->
                "Your WhatsApp connection request for ${request.whatsapp_number} is now Pending Approval."
        }.take(500)

        db.runTransaction { tx ->
            val reqSnap = tx.get(reqRef)
            if (!reqSnap.exists()) {
                throw IllegalStateException("WhatsApp connection request not found.")
            }
            val userSnap = tx.get(userRef)

            tx.update(
                reqRef,
                mapOf(
                    "request_status" to safeStatus,
                    "verified_connection_status" to verifiedStatus,
                    "admin_note" to cleanNote,
                    "updated_at" to FieldValue.serverTimestamp()
                )
            )
            if (userSnap.exists()) {
                tx.update(
                    userRef,
                    mapOf(
                        "whatsappStatus" to userSummaryStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            tx.set(
                notifRef,
                mapOf(
                    "userId" to request.user_id,
                    "title" to "WhatsApp Status: $statusLabel",
                    "message" to notifBody,
                    "type" to "whatsapp_$safeStatus",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
        }.await()

        logAction(
            adminUid,
            "whatsapp_$safeStatus",
            "whatsapp_connection_requests/$reqDocId",
            "Number=${request.whatsapp_number}, Status=$safeStatus"
        )
    }

    // ---------- User Management ----------

    suspend fun setUserStatus(targetUid: String, status: String): Result<Unit> =
        runAdminOp(OperationType.UPDATE, "users/$targetUid") { adminUid ->
            require(status in listOf("active", "suspended"))
            db.collection("users").document(targetUid).update(
                mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            logAction(adminUid, "user_status_$status", "users/$targetUid", "Changed user status to $status")
        }

    // ---------- Task Management ----------

    suspend fun createTask(
        title: String,
        description: String,
        category: String,
        rewardAmount: Double,
        instructions: String
    ): Result<Unit> = runAdminOp(OperationType.CREATE, "tasks") { adminUid ->
        val docRef = db.collection("tasks").document()
        docRef.set(
            mapOf(
                "title" to title.trim().take(120),
                "description" to description.trim().take(1000),
                "category" to category.lowercase(),
                "rewardAmount" to rewardAmount.coerceAtLeast(0.0),
                "instructions" to instructions.trim().take(1500),
                "active" to true,
                "createdBy" to adminUid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        logAction(adminUid, "create_task", docRef.path, "Created task '${title.trim()}' (৳$rewardAmount)")
    }

    suspend fun updateTask(
        taskId: String,
        title: String,
        description: String,
        category: String,
        rewardAmount: Double,
        instructions: String,
        active: Boolean
    ): Result<Unit> = runAdminOp(OperationType.UPDATE, "tasks/$taskId") { adminUid ->
        db.collection("tasks").document(taskId).update(
            mapOf(
                "title" to title.trim().take(120),
                "description" to description.trim().take(1000),
                "category" to category.lowercase(),
                "rewardAmount" to rewardAmount.coerceAtLeast(0.0),
                "instructions" to instructions.trim().take(1500),
                "active" to active,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        logAction(adminUid, "update_task", "tasks/$taskId", "Updated task '${title.trim()}' active=$active")
    }

    suspend fun deleteTask(taskId: String): Result<Unit> =
        runAdminOp(OperationType.DELETE, "tasks/$taskId") { adminUid ->
            db.collection("tasks").document(taskId).delete().await()
            logAction(adminUid, "delete_task", "tasks/$taskId", "Deleted task $taskId")
        }

    // ---------- Task Submission Review ----------

    suspend fun reviewTaskSubmission(
        submission: TaskSubmission,
        newStatus: String,
        rewardAmount: Double,
        adminNote: String
    ): Result<Unit> = runAdminOp(OperationType.UPDATE, "task_submissions/${submission.id}") { adminUid ->
        val safeStatus = newStatus.lowercase()
        require(safeStatus in listOf("approved", "failed", "rejected"))
        val finalReward = if (safeStatus == "approved") rewardAmount.coerceAtLeast(0.0) else 0.0

        val subRef = db.collection("task_submissions").document(submission.id)
        val walletRef = db.collection("wallets").document(submission.userId)
        val txRef = db.collection("transactions").document("task_${submission.id}")
        val notifRef = db.collection("notifications").document("task_${submission.id}")

        db.runTransaction { tx ->
            val subSnap = tx.get(subRef)
            if (subSnap.getString("status") != "pending") {
                throw IllegalStateException("Submission already processed.")
            }
            val walletSnap = if (safeStatus == "approved") tx.get(walletRef) else null

            tx.update(
                subRef,
                mapOf(
                    "status" to safeStatus,
                    "deliveryVerified" to (safeStatus == "approved"),
                    "rewardAmount" to finalReward,
                    "adminNote" to adminNote.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (safeStatus == "approved" && finalReward > 0.0 && walletSnap != null && walletSnap.exists()) {
                val curMain = walletSnap.getDouble("mainBalance") ?: 0.0
                val curTask = walletSnap.getDouble("taskEarnings") ?: 0.0
                tx.update(
                    walletRef,
                    mapOf(
                        "mainBalance" to curMain + finalReward,
                        "taskEarnings" to curTask + finalReward,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    txRef,
                    mapOf(
                        "userId" to submission.userId,
                        "type" to "task_reward",
                        "amount" to finalReward,
                        "title" to "Task Approved: ${submission.taskTitle.take(60)}",
                        "status" to "completed",
                        "referenceId" to submission.id,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val notifTitle = when (safeStatus) {
                "approved" -> "Task Approved"
                "failed" -> "Task Failed"
                else -> "Task Rejected"
            }
            val notifMsg = when (safeStatus) {
                "approved" -> "৳${finalReward.toInt()} credited for '${submission.taskTitle}'."
                "failed" -> "'${submission.taskTitle}' marked failed. Reward: ৳0."
                else -> "'${submission.taskTitle}' was rejected. ${adminNote.trim()}"
            }
            tx.set(
                notifRef,
                mapOf(
                    "userId" to submission.userId,
                    "title" to notifTitle,
                    "message" to notifMsg.take(500),
                    "type" to "task_$safeStatus",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
        }.await()

        logAction(
            adminUid,
            "task_$safeStatus",
            "task_submissions/${submission.id}",
            "Status=$safeStatus, Reward=৳$finalReward"
        )
    }

    // ---------- SMS Record Review (৳2/SMS, Duplicate Protected) ----------

    suspend fun reviewSmsRecord(
        record: SmsRecord,
        newStatus: String,
        verifiedDeliveredCount: Long,
        adminNote: String
    ): Result<Unit> = runAdminOp(OperationType.UPDATE, "sms_records/${record.id}") { adminUid ->
        val safeStatus = newStatus.lowercase()
        require(safeStatus in listOf("approved", "failed", "rejected"))
        val safeDelivered = if (safeStatus == "approved") {
            verifiedDeliveredCount.coerceIn(0L, record.recipientCount)
        } else 0L
        val reward = if (safeStatus == "approved") safeDelivered * record.ratePerSms else 0.0

        val recRef = db.collection("sms_records").document(record.id)
        val walletRef = db.collection("wallets").document(record.userId)
        val txRef = db.collection("transactions").document("sms_${record.id}")
        val notifRef = db.collection("notifications").document("sms_${record.id}")

        db.runTransaction { tx ->
            val recSnap = tx.get(recRef)
            if (recSnap.getString("status") != "pending") {
                throw IllegalStateException("SMS record already processed.")
            }
            val walletSnap = if (safeStatus == "approved" && reward > 0.0) tx.get(walletRef) else null

            tx.update(
                recRef,
                mapOf(
                    "status" to safeStatus,
                    "deliveredCount" to safeDelivered,
                    "deliveryVerified" to (safeStatus == "approved"),
                    "duplicateChecked" to true,
                    "rewardAmount" to reward,
                    "adminNote" to adminNote.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (safeStatus == "approved" && reward > 0.0 && walletSnap != null && walletSnap.exists()) {
                val curMain = walletSnap.getDouble("mainBalance") ?: 0.0
                val curSms = walletSnap.getDouble("smsEarnings") ?: 0.0
                tx.update(
                    walletRef,
                    mapOf(
                        "mainBalance" to curMain + reward,
                        "smsEarnings" to curSms + reward,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    txRef,
                    mapOf(
                        "userId" to record.userId,
                        "type" to "sms_reward",
                        "amount" to reward,
                        "title" to "SMS Reward ($safeDelivered delivered)",
                        "status" to "completed",
                        "referenceId" to record.id,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            tx.set(
                notifRef,
                mapOf(
                    "userId" to record.userId,
                    "title" to if (safeStatus == "approved") "SMS Reward Approved" else "SMS Record ${safeStatus.replaceFirstChar { it.uppercase() }}",
                    "message" to if (safeStatus == "approved") {
                        "$safeDelivered verified SMS delivered. ৳${reward.toInt()} added to your wallet."
                    } else {
                        "Campaign '${record.campaignName}' received ৳0. ${adminNote.trim()}"
                    }.take(500),
                    "type" to "sms_$safeStatus",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
        }.await()

        logAction(
            adminUid,
            "sms_$safeStatus",
            "sms_records/${record.id}",
            "Delivered=$safeDelivered, Reward=৳$reward"
        )
    }

    // ---------- Withdrawal Processing + Automatic ৳50 Referral Bonus ----------

    suspend fun processWithdrawal(
        withdrawal: WithdrawalRequest,
        newStatus: String,
        paymentReference: String,
        adminNote: String
    ): Result<Unit> = runAdminOp(OperationType.UPDATE, "withdrawals/${withdrawal.id}") { adminUid ->
        val safeStatus = newStatus.lowercase()
        require(safeStatus in listOf("approved", "rejected", "paid"))

        val wRef = db.collection("withdrawals").document(withdrawal.id)
        val userRef = db.collection("users").document(withdrawal.userId)
        val walletRef = db.collection("wallets").document(withdrawal.userId)
        val referralRef = db.collection("referrals").document(withdrawal.userId)
        val configRef = db.collection("app_config").document("settings")

        db.runTransaction { tx ->
            val wSnap = tx.get(wRef)
            val currentStatus = wSnap.getString("status") ?: ""
            if (currentStatus == "paid" || currentStatus == "rejected") {
                throw IllegalStateException("This withdrawal is already finalized as $currentStatus.")
            }

            val userSnap = if (safeStatus == "paid") tx.get(userRef) else null
            val walletSnap = if (safeStatus == "paid") tx.get(walletRef) else null
            val refSnap = if (safeStatus == "paid") tx.get(referralRef) else null
            val configSnap = if (safeStatus == "paid") tx.get(configRef) else null

            val referrerId = refSnap?.takeIf { it.exists() && it.getBoolean("bonusCredited") == false }
                ?.getString("referrerId")
                ?.takeIf { it.isNotBlank() && it != withdrawal.userId }
            val referrerWalletRef = referrerId?.let { db.collection("wallets").document(it) }
            val referrerWalletSnap = referrerWalletRef?.let { tx.get(it) }

            tx.update(
                wRef,
                mapOf(
                    "status" to safeStatus,
                    "paymentReference" to paymentReference.trim().take(120),
                    "adminNote" to adminNote.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (safeStatus == "paid" && walletSnap != null && walletSnap.exists()) {
                val curBalance = walletSnap.getDouble("mainBalance") ?: 0.0
                val curWithdrawn = walletSnap.getDouble("totalWithdrawn") ?: 0.0
                if (curBalance < withdrawal.amount) {
                    throw IllegalStateException("User wallet balance (৳${curBalance.toInt()}) is below withdrawal amount (৳${withdrawal.amount.toInt()}).")
                }

                tx.update(
                    walletRef,
                    mapOf(
                        "mainBalance" to (curBalance - withdrawal.amount).coerceAtLeast(0.0),
                        "totalWithdrawn" to curWithdrawn + withdrawal.amount,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                tx.set(
                    db.collection("transactions").document("wd_${withdrawal.id}"),
                    mapOf(
                        "userId" to withdrawal.userId,
                        "type" to "withdrawal",
                        "amount" to withdrawal.amount,
                        "title" to "Withdrawal Paid (${withdrawal.method.uppercase()})",
                        "status" to "completed",
                        "referenceId" to paymentReference.ifBlank { withdrawal.id }.take(120),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                // Mark user's first withdrawal paid
                val wasFirstPaid = userSnap?.getBoolean("firstWithdrawalPaid") == true
                if (!wasFirstPaid && userSnap != null && userSnap.exists()) {
                    tx.update(
                        userRef,
                        mapOf(
                            "firstWithdrawalPaid" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                // Trigger automatic ৳50 referral bonus ONCE on first paid withdrawal
                if (!wasFirstPaid && referrerId != null && referrerWalletRef != null && referrerWalletSnap != null && referrerWalletSnap.exists()) {
                    val referralBonus = configSnap?.takeIf { it.exists() }?.getDouble("referralBonus") ?: 50.0
                    val rMain = referrerWalletSnap.getDouble("mainBalance") ?: 0.0
                    val rRef = referrerWalletSnap.getDouble("referralEarnings") ?: 0.0

                    tx.update(
                        referralRef,
                        mapOf(
                            "status" to "eligible",
                            "bonusAmount" to referralBonus,
                            "bonusCredited" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.update(
                        referrerWalletRef,
                        mapOf(
                            "mainBalance" to rMain + referralBonus,
                            "referralEarnings" to rRef + referralBonus,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.set(
                        db.collection("transactions").document("ref_${withdrawal.userId}"),
                        mapOf(
                            "userId" to referrerId,
                            "type" to "referral_bonus",
                            "amount" to referralBonus,
                            "title" to "Referral Bonus (${withdrawal.userName.ifBlank { "Friend" }})",
                            "status" to "completed",
                            "referenceId" to withdrawal.userId,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.set(
                        db.collection("referral_rewards").document("ref_${withdrawal.userId}"),
                        mapOf(
                            "referrerId" to referrerId,
                            "referredUid" to withdrawal.userId,
                            "referredName" to withdrawal.userName.ifBlank { "Friend" }.take(80),
                            "bonusAmount" to referralBonus,
                            "withdrawalId" to withdrawal.id,
                            "status" to "credited",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.set(
                        db.collection("notifications").document("ref_${withdrawal.userId}"),
                        mapOf(
                            "userId" to referrerId,
                            "title" to "Referral Bonus Received",
                            "message" to "Your referred friend completed their first withdrawal. ৳${referralBonus.toInt()} added to your wallet!",
                            "type" to "referral_bonus",
                            "read" to false,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            // Notify requesting user
            val notifTitle = when (safeStatus) {
                "paid" -> "Payment Completed"
                "approved" -> "Withdrawal Approved"
                else -> "Withdrawal Rejected"
            }
            val notifMsg = when (safeStatus) {
                "paid" -> "৳${withdrawal.amount.toInt()} paid via ${withdrawal.method.uppercase()} (Ref: ${paymentReference.ifBlank { "Confirmed" }})."
                "approved" -> "Your ৳${withdrawal.amount.toInt()} withdrawal request has been approved for payout."
                else -> "Your ৳${withdrawal.amount.toInt()} withdrawal was rejected. ${adminNote.trim()}"
            }
            tx.set(
                db.collection("notifications").document("wd_${withdrawal.id}_$safeStatus"),
                mapOf(
                    "userId" to withdrawal.userId,
                    "title" to notifTitle,
                    "message" to notifMsg.take(500),
                    "type" to "withdrawal_$safeStatus",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
        }.await()

        logAction(
            adminUid,
            "withdrawal_$safeStatus",
            "withdrawals/${withdrawal.id}",
            "Amount=৳${withdrawal.amount.toInt()}, Ref=$paymentReference"
        )
    }

    // ---------- Announcements ----------

    suspend fun saveAnnouncement(
        id: String?,
        title: String,
        message: String,
        active: Boolean
    ): Result<Unit> = runAdminOp(OperationType.WRITE, "announcements") { adminUid ->
        val ref = if (id.isNullOrBlank()) db.collection("announcements").document()
        else db.collection("announcements").document(id)
        if (id.isNullOrBlank()) {
            ref.set(
                mapOf(
                    "title" to title.trim().take(100),
                    "message" to message.trim().take(500),
                    "active" to active,
                    "createdBy" to adminUid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logAction(adminUid, "create_announcement", ref.path, "Published announcement active=$active")
        } else {
            ref.update(
                mapOf(
                    "title" to title.trim().take(100),
                    "message" to message.trim().take(500),
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logAction(adminUid, "update_announcement", ref.path, "Updated announcement active=$active")
        }
    }

    suspend fun toggleAnnouncement(id: String, active: Boolean): Result<Unit> =
        runAdminOp(OperationType.UPDATE, "announcements/$id") { adminUid ->
            db.collection("announcements").document(id).update(
                mapOf("active" to active, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            logAction(adminUid, "toggle_announcement", "announcements/$id", "active=$active")
        }

    // ---------- Direct Admin Notification to Specific User ----------

    suspend fun sendUserNotification(
        targetUid: String,
        targetName: String,
        title: String,
        message: String
    ): Result<Unit> = runAdminOp(OperationType.CREATE, "notifications") { adminUid ->
        val cleanUid = targetUid.trim()
        val cleanTitle = title.trim().ifBlank { "Admin Notice" }.take(120)
        val cleanMessage = message.trim().take(500)
        require(cleanUid.isNotBlank()) { "Select a recipient user." }
        require(cleanMessage.length >= 2) { "Enter a notification message." }

        val ref = db.collection("notifications").document()
        ref.set(
            mapOf(
                "userId" to cleanUid,
                "title" to cleanTitle,
                "message" to cleanMessage,
                "type" to "admin_notice",
                "read" to false,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        logAction(
            adminUid,
            "send_user_notification",
            ref.path,
            "To=${targetName.ifBlank { cleanUid.take(8) }}, Title=$cleanTitle"
        )
    }

    // ---------- Bonus & APK Config ----------

    suspend fun updateAppConfig(config: AppConfig): Result<Unit> =
        runAdminOp(OperationType.WRITE, "app_config/settings") { adminUid ->
            db.collection("app_config").document("settings").set(
                mapOf(
                    "welcomeBonus" to config.welcomeBonus.coerceIn(0.0, 5000.0),
                    "referralBonus" to config.referralBonus.coerceIn(0.0, 5000.0),
                    "smsRewardRate" to config.smsRewardRate.coerceIn(0.0, 100.0),
                    "minWithdrawal" to config.minWithdrawal.coerceIn(1.0, 100000.0),
                    "apkVersion" to config.apkVersion.trim().ifEmpty { "1.0.0" }.take(40),
                    "apkSize" to config.apkSize.trim().ifEmpty { "18.4 MB" }.take(40),
                    "apkDownloadUrl" to config.apkDownloadUrl.trim().take(500),
                    "apkSha256" to config.apkSha256.trim().take(128),
                    "apkReleaseNotes" to config.apkReleaseNotes.trim().take(1000),
                    "lifetimeShareEnabled" to config.lifetimeShareEnabled,
                    "whatsappTaskReward" to config.whatsappTaskReward.coerceIn(0.0, 10000.0),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logAction(
                adminUid,
                "update_config",
                "app_config/settings",
                "Welcome=৳${config.welcomeBonus.toInt()}, Ref=৳${config.referralBonus.toInt()}, WA=৳${config.whatsappTaskReward.toInt()}, Lifetime=${config.lifetimeShareEnabled}, MinWD=৳${config.minWithdrawal.toInt()}"
            )
        }

    // ---------- Helpers ----------

    private suspend fun logAction(adminUid: String, action: String, targetPath: String, details: String) {
        try {
            db.collection("admin_logs").document().set(
                mapOf(
                    "adminUid" to adminUid,
                    "adminEmail" to (auth.currentUser?.email.orEmpty()),
                    "action" to action.take(120),
                    "targetPath" to targetPath.take(200),
                    "details" to details.take(500),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (_: Exception) {
            // Best-effort audit log should not fail already committed transaction
        }
    }

    private suspend fun runAdminOp(
        op: OperationType,
        path: String,
        block: suspend (String) -> Unit
    ): Result<Unit> = try {
        val adminUid = requireAdminUid()
        block(adminUid)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, op, path)
        Result.failure(Exception(friendlyFirestoreMessage(e, "Admin action failed.")))
    }

    private fun handleError(error: Throwable, op: OperationType, path: String) {
        val fsErr = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsErr == null && error is CancellationException) return
        handleFirestoreError(fsErr ?: error, op, path)
    }
}
