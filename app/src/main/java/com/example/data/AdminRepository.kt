package com.example.data

import com.example.data.local.SessionManager
import com.example.data.remote.SessionExpiredException
import com.example.data.remote.SupabaseClient
import com.example.data.remote.mapObjects
import com.example.data.remote.toAdminLog
import com.example.data.remote.toAnnouncement
import com.example.data.remote.toEarningTask
import com.example.data.remote.toReferralRecord
import com.example.data.remote.toSmsRecord
import com.example.data.remote.toTaskSubmission
import com.example.data.remote.toUserProfile
import com.example.data.remote.toWallet
import com.example.data.remote.toWhatsAppRequest
import com.example.data.remote.toWithdrawalRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

/**
 * Cloud Supabase-backed AdminRepository. Every RPC verifies `role = 'admin'` server-side inside Postgres.
 */
class AdminRepository(
    private val client: SupabaseClient,
    private val session: SessionManager
) {
    private val _users = MutableStateFlow<List<UserProfile>>(emptyList())
    private val _wallets = MutableStateFlow<List<Wallet>>(emptyList())
    private val _tasks = MutableStateFlow<List<EarningTask>>(emptyList())
    private val _submissions = MutableStateFlow<List<TaskSubmission>>(emptyList())
    private val _smsRecords = MutableStateFlow<List<SmsRecord>>(emptyList())
    private val _withdrawals = MutableStateFlow<List<WithdrawalRequest>>(emptyList())
    private val _referrals = MutableStateFlow<List<ReferralRecord>>(emptyList())
    private val _announcements = MutableStateFlow<List<Announcement>>(emptyList())
    private val _whatsAppRequests = MutableStateFlow<List<WhatsAppConnectionRequest>>(emptyList())
    private val _logs = MutableStateFlow<List<AdminLog>>(emptyList())

    private fun requireToken(): String =
        session.getSessionToken() ?: throw SessionExpiredException("Admin login required.")

    // ---------- Reactive Streams ----------

    fun observeAllUsers(): Flow<List<UserProfile>> = _users.asStateFlow()
    fun observeAllWallets(): Flow<List<Wallet>> = _wallets.asStateFlow()
    fun observeAllTasks(): Flow<List<EarningTask>> = _tasks.asStateFlow()
    fun observeAllSubmissions(): Flow<List<TaskSubmission>> = _submissions.asStateFlow()
    fun observeAllSmsRecords(): Flow<List<SmsRecord>> = _smsRecords.asStateFlow()
    fun observeAllWithdrawals(): Flow<List<WithdrawalRequest>> = _withdrawals.asStateFlow()
    fun observeAllReferrals(): Flow<List<ReferralRecord>> = _referrals.asStateFlow()
    fun observeAllAnnouncements(): Flow<List<Announcement>> = _announcements.asStateFlow()
    fun observeAdminLogs(): Flow<List<AdminLog>> = _logs.asStateFlow()
    fun observeWhatsAppRequests(): Flow<List<WhatsAppConnectionRequest>> = _whatsAppRequests.asStateFlow()

    // ---------- Sync ----------

    suspend fun refreshOverview(): Result<Unit> {
        return try {
            val token = requireToken()
            val data = client.rpcObject("tv_admin_get_overview", JSONObject().put("p_token", token))
            _users.value = data.optJSONArray("users").mapObjects { it.toUserProfile() }
            _wallets.value = data.optJSONArray("wallets").mapObjects { it.toWallet() }
            _tasks.value = data.optJSONArray("tasks").mapObjects { it.toEarningTask() }
            _submissions.value = data.optJSONArray("submissions").mapObjects { it.toTaskSubmission() }
            _smsRecords.value = data.optJSONArray("sms_records").mapObjects { it.toSmsRecord() }
            _withdrawals.value = data.optJSONArray("withdrawals").mapObjects { it.toWithdrawalRequest() }
            _referrals.value = data.optJSONArray("referrals").mapObjects { it.toReferralRecord() }
            _announcements.value = data.optJSONArray("announcements").mapObjects { it.toAnnouncement() }
            _whatsAppRequests.value = data.optJSONArray("whatsapp_requests").mapObjects { it.toWhatsAppRequest() }
            _logs.value = data.optJSONArray("logs").mapObjects { it.toAdminLog() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: SessionExpiredException) {
            session.clearSession()
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Could not load admin panel data."))
        }
    }

    // ---------- WhatsApp Requests ----------

    suspend fun updateWhatsAppRequestStatus(
        request: WhatsAppConnectionRequest,
        newStatus: String,
        adminNote: String
    ): Result<Unit> = runAdminOp { token ->
        val existingCode = com.example.util.WhatsAppCodeCodec.decode(request.admin_note).first
        val encodedNote = if (existingCode.isNotBlank()) {
            com.example.util.WhatsAppCodeCodec.encode(existingCode, adminNote)
        } else {
            adminNote.trim()
        }
        client.rpcObject(
            "tv_admin_update_whatsapp",
            JSONObject()
                .put("p_token", token)
                .put("p_request_id", request.id.ifBlank { request.request_id })
                .put("p_status", newStatus.lowercase())
                .put("p_admin_note", encodedNote)
        )
    }

    suspend fun sendWhatsAppPairingCode(
        request: WhatsAppConnectionRequest,
        rawPairingCode: String,
        adminNote: String
    ): Result<Unit> = runAdminOp { token ->
        val code = com.example.util.WhatsAppCodeCodec.normalizeCode(rawPairingCode)
        if (code.length < 3) {
            throw IllegalArgumentException("Enter a valid pairing code (at least 3 characters).")
        }
        val reqId = request.id.ifBlank { request.request_id }
        val encodedNote = com.example.util.WhatsAppCodeCodec.encode(code, adminNote)
        client.rpcObject(
            "tv_admin_update_whatsapp",
            JSONObject()
                .put("p_token", token)
                .put("p_request_id", reqId)
                .put("p_status", "code_available")
                .put("p_admin_note", encodedNote)
        )
        // Also send a direct top-bar notification so the user gets alerted immediately
        runCatching {
            client.rpcObject(
                "tv_admin_send_notification",
                JSONObject()
                    .put("p_token", token)
                    .put("p_target_user_id", request.user_id.trim())
                    .put("p_title", "WhatsApp Pairing Code Ready")
                    .put("p_message", "Your WhatsApp code is $code. Open WhatsApp Connect to copy it.")
            )
        }
    }

    // ---------- User Management ----------

    suspend fun setUserStatus(targetUid: String, status: String): Result<Unit> = runAdminOp { token ->
        client.rpcObject(
            "tv_admin_set_user_status",
            JSONObject()
                .put("p_token", token)
                .put("p_target_user_id", targetUid)
                .put("p_status", status)
        )
    }

    suspend fun resetUserPassword(targetUid: String, newPassword: String): Result<Unit> = runAdminOp { token ->
        if (newPassword.length < 6) throw IllegalArgumentException("Password must be at least 6 characters.")
        client.rpcObject(
            "tv_admin_reset_user_password",
            JSONObject()
                .put("p_token", token)
                .put("p_target_user_id", targetUid)
                .put("p_new_password", newPassword)
        )
    }

    // ---------- Task Management ----------

    suspend fun createTask(
        title: String,
        description: String,
        category: String,
        rewardAmount: Double,
        instructions: String
    ): Result<Unit> = runAdminOp { token ->
        client.rpcObject(
            "tv_admin_save_task",
            JSONObject()
                .put("p_token", token)
                .put("p_task_id", "")
                .put("p_title", title.trim())
                .put("p_description", description.trim())
                .put("p_category", category.lowercase())
                .put("p_reward_amount", rewardAmount.coerceAtLeast(0.0))
                .put("p_instructions", instructions.trim())
                .put("p_active", true)
        )
    }

    suspend fun updateTask(
        taskId: String,
        title: String,
        description: String,
        category: String,
        rewardAmount: Double,
        instructions: String,
        active: Boolean
    ): Result<Unit> = runAdminOp { token ->
        client.rpcObject(
            "tv_admin_save_task",
            JSONObject()
                .put("p_token", token)
                .put("p_task_id", taskId)
                .put("p_title", title.trim())
                .put("p_description", description.trim())
                .put("p_category", category.lowercase())
                .put("p_reward_amount", rewardAmount.coerceAtLeast(0.0))
                .put("p_instructions", instructions.trim())
                .put("p_active", active)
        )
    }

    suspend fun deleteTask(taskId: String): Result<Unit> = runAdminOp { token ->
        client.rpcObject(
            "tv_admin_delete_task",
            JSONObject()
                .put("p_token", token)
                .put("p_task_id", taskId)
        )
    }

    // ---------- Task Submission Review ----------

    suspend fun reviewTaskSubmission(
        submission: TaskSubmission,
        newStatus: String,
        rewardAmount: Double,
        adminNote: String
    ): Result<Unit> = runAdminOp { token ->
        client.rpcObject(
            "tv_admin_review_submission",
            JSONObject()
                .put("p_token", token)
                .put("p_submission_id", submission.id)
                .put("p_status", newStatus.lowercase())
                .put("p_reward_amount", rewardAmount.coerceAtLeast(0.0))
                .put("p_admin_note", adminNote.trim())
        )
    }

    // ---------- SMS Record Review ----------

    suspend fun reviewSmsRecord(
        record: SmsRecord,
        newStatus: String,
        verifiedDeliveredCount: Long,
        adminNote: String
    ): Result<Unit> = runAdminOp { token ->
        client.rpcObject(
            "tv_admin_review_sms",
            JSONObject()
                .put("p_token", token)
                .put("p_record_id", record.id)
                .put("p_status", newStatus.lowercase())
                .put("p_verified_delivered", verifiedDeliveredCount)
                .put("p_admin_note", adminNote.trim())
        )
    }

    // ---------- Withdrawal Processing ----------

    suspend fun processWithdrawal(
        withdrawal: WithdrawalRequest,
        newStatus: String,
        paymentReference: String,
        adminNote: String
    ): Result<Unit> = runAdminOp { token ->
        client.rpcObject(
            "tv_admin_process_withdrawal",
            JSONObject()
                .put("p_token", token)
                .put("p_withdrawal_id", withdrawal.id)
                .put("p_status", newStatus.lowercase())
                .put("p_payment_reference", paymentReference.trim())
                .put("p_admin_note", adminNote.trim())
        )
    }

    // ---------- Announcements ----------

    suspend fun saveAnnouncement(id: String?, title: String, message: String, active: Boolean): Result<Unit> =
        runAdminOp { token ->
            client.rpcObject(
                "tv_admin_save_announcement",
                JSONObject()
                    .put("p_token", token)
                    .put("p_id", id.orEmpty())
                    .put("p_title", title.trim())
                    .put("p_message", message.trim())
                    .put("p_active", active)
            )
        }

    suspend fun toggleAnnouncement(id: String, active: Boolean): Result<Unit> = runAdminOp { token ->
        client.rpcObject(
            "tv_admin_toggle_announcement",
            JSONObject()
                .put("p_token", token)
                .put("p_id", id)
                .put("p_active", active)
        )
    }

    // ---------- Direct Admin Notification ----------

    suspend fun sendUserNotification(targetUid: String, targetName: String, title: String, message: String): Result<Unit> =
        runAdminOp { token ->
            client.rpcObject(
                "tv_admin_send_notification",
                JSONObject()
                    .put("p_token", token)
                    .put("p_target_user_id", targetUid.trim())
                    .put("p_title", title.trim())
                    .put("p_message", message.trim())
            )
        }

    // ---------- App Config ----------

    suspend fun updateAppConfig(config: AppConfig): Result<Unit> = runAdminOp { token ->
        client.rpcObject(
            "tv_admin_update_config",
            JSONObject()
                .put("p_token", token)
                .put("p_welcome_bonus", config.welcomeBonus)
                .put("p_referral_bonus", config.referralBonus)
                .put("p_sms_reward_rate", config.smsRewardRate)
                .put("p_min_withdrawal", config.minWithdrawal)
                .put("p_apk_version", config.apkVersion.trim())
                .put("p_apk_size", config.apkSize.trim())
                .put("p_apk_download_url", config.apkDownloadUrl.trim())
                .put("p_apk_sha256", config.apkSha256.trim())
                .put("p_apk_release_notes", config.apkReleaseNotes.trim())
                .put("p_lifetime_share_enabled", config.lifetimeShareEnabled)
                .put("p_whatsapp_task_reward", config.whatsappTaskReward)
        )
    }

    private suspend fun runAdminOp(block: suspend (String) -> Unit): Result<Unit> = try {
        val token = requireToken()
        block(token)
        refreshOverview()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: SessionExpiredException) {
        session.clearSession()
        Result.failure(e)
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "Admin action failed."))
    }
}
