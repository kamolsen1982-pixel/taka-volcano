package com.example.data

import com.example.auth.normalizePhoneToE164
import com.example.auth.phonesMatch
import com.example.data.local.SessionManager
import com.example.data.remote.SessionExpiredException
import com.example.data.remote.SupabaseClient
import com.example.data.remote.mapObjects
import com.example.data.remote.toAnnouncement
import com.example.data.remote.toAppConfig
import com.example.data.remote.toAppNotification
import com.example.data.remote.toEarningTask
import com.example.data.remote.toReferralRecord
import com.example.data.remote.toReferralReward
import com.example.data.remote.toSmsRecord
import com.example.data.remote.toTaskSubmission
import com.example.data.remote.toTransactionRecord
import com.example.data.remote.toUserProfile
import com.example.data.remote.toWallet
import com.example.data.remote.toWhatsAppRequest
import com.example.data.remote.toWithdrawalRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import org.json.JSONObject
import java.util.Locale

/**
 * Cloud Supabase-backed repository (zero Firebase, zero OTP, zero Gmail).
 * Accounts survive app uninstall/reinstall and all task/withdrawal submissions sync live to the Admin Panel.
 */
class TakaRepository(
    private val client: SupabaseClient,
    private val session: SessionManager
) {
    private val _profile = MutableStateFlow<UserProfile?>(null)
    private val _wallet = MutableStateFlow<Wallet?>(null)
    private val _appConfig = MutableStateFlow(AppConfig())
    private val _announcements = MutableStateFlow<List<Announcement>>(emptyList())
    private val _tasks = MutableStateFlow<List<EarningTask>>(emptyList())
    private val _submissions = MutableStateFlow<List<TaskSubmission>>(emptyList())
    private val _smsRecords = MutableStateFlow<List<SmsRecord>>(emptyList())
    private val _transactions = MutableStateFlow<List<TransactionRecord>>(emptyList())
    private val _withdrawals = MutableStateFlow<List<WithdrawalRequest>>(emptyList())
    private val _referrals = MutableStateFlow<List<ReferralRecord>>(emptyList())
    private val _referralRewards = MutableStateFlow<List<ReferralReward>>(emptyList())
    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    private val _whatsAppRequests = MutableStateFlow<List<WhatsAppConnectionRequest>>(emptyList())
    private val _hasAdmin = MutableStateFlow(true)
    private val _dashboardLoaded = MutableStateFlow(false)
    private val _lastError = MutableStateFlow<String?>(null)

    val dashboardLoaded: Flow<Boolean> = _dashboardLoaded.asStateFlow()
    val lastError: Flow<String?> = _lastError.asStateFlow()

    private fun requireToken(): String =
        session.getSessionToken()
            ?: throw SessionExpiredException("Please log in with your mobile number and password.")

    fun observeHasAdmin(): Flow<Boolean> = _hasAdmin.asStateFlow()

    suspend fun refreshHasAdmin(): Boolean {
        return try {
            val res = client.rpcObject("tv_has_admin")
            val exists = res.optBoolean("has_admin", true)
            _hasAdmin.value = exists
            exists
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            _hasAdmin.value
        }
    }

    suspend fun checkIsAdmin(uid: String): Boolean {
        val profile = _profile.value
        return if (profile != null && profile.userId == uid) {
            profile.role == "admin"
        } else {
            session.activeUserRole.value == "admin"
        }
    }

    // ---------- Streams ----------

    fun observeUserProfile(uid: String): Flow<UserProfile?> = _profile.asStateFlow()
    fun observeWallet(uid: String): Flow<Wallet?> = _wallet.asStateFlow()
    fun observeAppConfig(): Flow<AppConfig> = _appConfig.asStateFlow()
    fun observeActiveAnnouncements(uid: String): Flow<List<Announcement>> = _announcements.asStateFlow()
    fun observeActiveTasks(uid: String): Flow<List<EarningTask>> = _tasks.asStateFlow()
    fun observeUserSubmissions(uid: String): Flow<List<TaskSubmission>> = _submissions.asStateFlow()
    fun observeUserSmsRecords(uid: String): Flow<List<SmsRecord>> = _smsRecords.asStateFlow()
    fun observeUserTransactions(uid: String): Flow<List<TransactionRecord>> = _transactions.asStateFlow()
    fun observeUserWithdrawals(uid: String): Flow<List<WithdrawalRequest>> = _withdrawals.asStateFlow()
    fun observeMyReferrals(uid: String): Flow<List<ReferralRecord>> = _referrals.asStateFlow()
    fun observeMyReferralRewards(uid: String): Flow<List<ReferralReward>> = _referralRewards.asStateFlow()
    fun observeNotifications(uid: String): Flow<List<AppNotification>> = _notifications.asStateFlow()
    fun observeHasAppPassword(uid: String): Flow<Boolean> = flowOf(true)
    fun observeMyWhatsAppRequests(uid: String): Flow<List<WhatsAppConnectionRequest>> = _whatsAppRequests.asStateFlow()
    fun observePrivateWhatsAppCode(requestId: String): Flow<WhatsAppPrivateCode?> = flowOf(null)

    // ---------- Dashboard Sync ----------

    suspend fun refreshDashboard(): Result<UserProfile> {
        return try {
            val token = requireToken()
            val payload = JSONObject().put("p_token", token)
            val data = client.rpcObject("tv_get_dashboard", payload)

            val userObj = data.optJSONObject("user")
                ?: throw IllegalStateException("Could not load user profile.")
            val profile = userObj.toUserProfile()
            _profile.value = profile
            session.updateRole(profile.role)

            _wallet.value = data.optJSONObject("wallet")?.toWallet()
            data.optJSONObject("config")?.let { _appConfig.value = it.toAppConfig() }
            _announcements.value = data.optJSONArray("announcements").mapObjects { it.toAnnouncement() }
            _tasks.value = data.optJSONArray("tasks").mapObjects { it.toEarningTask() }
            _submissions.value = data.optJSONArray("submissions").mapObjects { it.toTaskSubmission() }
            _smsRecords.value = data.optJSONArray("sms_records").mapObjects { it.toSmsRecord() }
            _transactions.value = data.optJSONArray("transactions").mapObjects { it.toTransactionRecord() }
            _withdrawals.value = data.optJSONArray("withdrawals").mapObjects { it.toWithdrawalRequest() }
            _referrals.value = data.optJSONArray("referrals").mapObjects { it.toReferralRecord() }
            _referralRewards.value = data.optJSONArray("referral_rewards").mapObjects { it.toReferralReward() }
            _notifications.value = data.optJSONArray("notifications").mapObjects { it.toAppNotification() }
            _whatsAppRequests.value = data.optJSONArray("whatsapp_requests").mapObjects { it.toWhatsAppRequest() }
            _lastError.value = null
            _dashboardLoaded.value = true
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: SessionExpiredException) {
            session.clearSession()
            _lastError.value = e.message
            Result.failure(e)
        } catch (e: Exception) {
            val msg = e.message ?: "Unable to connect to server."
            _lastError.value = msg
            Result.failure(Exception(msg))
        }
    }

    // ---------- Registration & Login (Zero OTP, Zero Gmail, Uninstall-proof) ----------

    suspend fun registerUser(
        fullName: String,
        rawMobile: String,
        rawReferralCode: String,
        password: String,
        claimInitialAdmin: Boolean = false
    ): Result<UserProfile> {
        val cleanName = fullName.trim()
        val e164Phone = normalizePhoneToE164(rawMobile)
        val cleanRefCode = rawReferralCode.trim().uppercase(Locale.US).filter { it.isLetterOrDigit() }

        if (cleanName.length < 2 || cleanName.length > 80) {
            return Result.failure(IllegalArgumentException("Full Name must be between 2 and 80 characters."))
        }
        if (e164Phone == null) {
            return Result.failure(IllegalArgumentException("Enter a valid active mobile number (e.g. 017XXXXXXXX)."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }

        return try {
            val params = JSONObject()
                .put("p_full_name", cleanName)
                .put("p_mobile_number", e164Phone)
                .put("p_password", password)
                .put("p_referral_code", cleanRefCode)
                .put("p_claim_initial_admin", claimInitialAdmin)

            val res = client.rpcObject("tv_register_user", params)
            val token = res.optString("token")
            val userJson = res.optJSONObject("user")
                ?: return Result.failure(IllegalStateException("Registration response was incomplete."))
            val profile = userJson.toUserProfile()
            session.setSession(profile.userId, token, profile.role)
            _profile.value = profile
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Registration failed. Please try again."))
        }
    }

    suspend fun loginUser(rawMobile: String, password: String): Result<UserProfile> {
        val e164Phone = normalizePhoneToE164(rawMobile)
            ?: return Result.failure(IllegalArgumentException("Enter a valid mobile number (e.g. 017XXXXXXXX)."))
        if (password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter your password."))
        }
        return try {
            val params = JSONObject()
                .put("p_mobile_number", e164Phone)
                .put("p_password", password)
            val res = client.rpcObject("tv_login_user", params)
            val token = res.optString("token")
            val userJson = res.optJSONObject("user")
                ?: return Result.failure(IllegalStateException("Login response was incomplete."))
            val profile = userJson.toUserProfile()
            session.setSession(profile.userId, token, profile.role)
            _profile.value = profile
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Login failed. Please try again."))
        }
    }

    suspend fun logout() {
        try {
            val token = session.getSessionToken()
            if (!token.isNullOrBlank()) {
                client.rpcUnit("tv_logout", JSONObject().put("p_token", token))
            }
        } catch (_: Exception) {
        } finally {
            session.clearSession()
        }
    }

    suspend fun touchLastSeen(): Result<Unit> = refreshDashboard().map { Unit }

    suspend fun updateProfileName(fullName: String): Result<Unit> {
        val clean = fullName.trim()
        if (clean.length < 2 || clean.length > 80) {
            return Result.failure(IllegalArgumentException("Name must be 2–80 characters."))
        }
        return runMutation { token ->
            client.rpcUnit(
                "tv_update_profile_name",
                JSONObject().put("p_token", token).put("p_full_name", clean)
            )
            refreshDashboard()
        }
    }

    // ---------- Password Verification & Change ----------

    suspend fun verifyPasswordForCurrentUser(password: String): Result<Boolean> {
        if (password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter your password."))
        }
        return try {
            val token = requireToken()
            client.rpcObject(
                "tv_verify_password",
                JSONObject().put("p_token", token).put("p_password", password)
            )
            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Incorrect password."))
        }
    }

    suspend fun verifyAppLogin(
        mobileNumber: String,
        password: String,
        profile: UserProfile
    ): Result<Boolean> {
        val cleanPhone = mobileNumber.trim()
        if (cleanPhone.isBlank() || password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter your registered mobile number and password."))
        }
        if (!phonesMatch(cleanPhone, profile.mobileNumber)) {
            return Result.failure(IllegalArgumentException("Mobile number does not match this account."))
        }
        return verifyPasswordForCurrentUser(password)
    }

    suspend fun changeAppPassword(currentPassword: String, newPassword: String): Result<Unit> {
        if (currentPassword.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter your current password."))
        }
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("New password must be at least 6 characters."))
        }
        return runMutation { token ->
            client.rpcObject(
                "tv_change_password",
                JSONObject()
                    .put("p_token", token)
                    .put("p_current_password", currentPassword)
                    .put("p_new_password", newPassword)
            )
        }
    }

    // ---------- WhatsApp Connection Request ----------

    suspend fun createWhatsAppRequest(
        profile: UserProfile,
        countryCode: String,
        number: String
    ): Result<String> {
        val cleanCode = countryCode.trim().ifEmpty { "+880" }.take(8)
        val cleanDigits = number.filter(Char::isDigit).take(15)
        if (cleanDigits.length < 8) {
            return Result.failure(IllegalArgumentException("Enter a valid WhatsApp number (at least 8 digits)."))
        }
        return try {
            val token = requireToken()
            val res = client.rpcObject(
                "tv_submit_whatsapp_request",
                JSONObject()
                    .put("p_token", token)
                    .put("p_country_code", cleanCode)
                    .put("p_number", cleanDigits)
            )
            refreshDashboard()
            Result.success(res.optString("id"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Could not submit WhatsApp request."))
        }
    }

    suspend fun disconnectWhatsApp(): Result<Unit> = runMutation { token ->
        client.rpcObject("tv_disconnect_whatsapp", JSONObject().put("p_token", token))
        refreshDashboard()
    }

    // ---------- Task Submission (Goes straight to Admin Panel online!) ----------

    suspend fun submitTask(
        task: EarningTask,
        userName: String,
        details: String
    ): Result<String> {
        val cleanDetails = details.trim()
        if (cleanDetails.length < 3) {
            return Result.failure(IllegalArgumentException("Enter task completion details (at least 3 characters)."))
        }
        return try {
            val token = requireToken()
            val res = client.rpcObject(
                "tv_submit_task",
                JSONObject()
                    .put("p_token", token)
                    .put("p_task_id", task.id)
                    .put("p_details", cleanDetails.take(1500))
            )
            refreshDashboard()
            Result.success(res.optString("id"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Submission failed."))
        }
    }

    // ---------- SMS Earning Record ----------

    suspend fun submitSmsRecord(
        userName: String,
        campaignName: String,
        recipientCount: Int,
        deliveredCount: Int,
        providerMessageId: String,
        ratePerSms: Double,
        consentConfirmed: Boolean
    ): Result<String> {
        if (!consentConfirmed) {
            return Result.failure(IllegalArgumentException("Please confirm consent before submitting."))
        }
        return try {
            val token = requireToken()
            val res = client.rpcObject(
                "tv_submit_sms",
                JSONObject()
                    .put("p_token", token)
                    .put("p_campaign_name", campaignName.trim())
                    .put("p_recipient_count", recipientCount)
                    .put("p_delivered_count", deliveredCount)
                    .put("p_provider_message_id", providerMessageId.trim())
                    .put("p_consent_confirmed", consentConfirmed)
            )
            refreshDashboard()
            Result.success(res.optString("id"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Failed to submit SMS log."))
        }
    }

    // ---------- Nagad Withdrawal Request ----------

    suspend fun requestWithdrawal(
        userName: String,
        method: String,
        accountNumber: String,
        amount: Double,
        minWithdrawal: Double,
        availableBalance: Double
    ): Result<String> {
        val cleanDigits = accountNumber.filter(Char::isDigit)
        if (cleanDigits.length !in 10..16) {
            return Result.failure(IllegalArgumentException("Enter a valid Nagad mobile number (11 digits)."))
        }
        return try {
            val token = requireToken()
            val res = client.rpcObject(
                "tv_request_withdrawal",
                JSONObject()
                    .put("p_token", token)
                    .put("p_method", method.ifBlank { "nagad" })
                    .put("p_account_number", cleanDigits)
                    .put("p_amount", amount)
            )
            refreshDashboard()
            Result.success(res.optString("id"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Withdrawal request failed."))
        }
    }

    // ---------- Notifications ----------

    suspend fun markNotificationRead(id: String): Result<Unit> = runMutation { token ->
        client.rpcObject(
            "tv_mark_notification_read",
            JSONObject().put("p_token", token).put("p_notification_id", id)
        )
        _notifications.value = _notifications.value.map { if (it.id == id) it.copy(read = true) else it }
    }

    suspend fun markAllNotificationsRead(ids: List<String>): Result<Unit> = runMutation { token ->
        client.rpcObject("tv_mark_all_notifications_read", JSONObject().put("p_token", token))
        _notifications.value = _notifications.value.map { it.copy(read = true) }
    }

    private suspend fun runMutation(block: suspend (String) -> Unit): Result<Unit> = try {
        val token = requireToken()
        block(token)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: SessionExpiredException) {
        session.clearSession()
        Result.failure(e)
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "Action failed."))
    }
}
