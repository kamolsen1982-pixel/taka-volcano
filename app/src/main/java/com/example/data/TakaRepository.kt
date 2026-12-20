package com.example.data

import com.example.auth.BOOTSTRAP_ADMIN_EMAIL
import com.example.auth.PasswordHasher
import com.example.auth.candidatePhoneRegistryKeys
import com.example.auth.normalizePhoneToE164
import com.example.auth.phoneRegistryKey
import com.example.auth.phonesMatch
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale

class TakaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please log in with your mobile number to continue.")

    fun currentUserEmail(): String = auth.currentUser?.email.orEmpty()

    fun currentUserPhoneNumber(): String = auth.currentUser?.phoneNumber.orEmpty()

    fun isCurrentUserAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
    }

    suspend fun checkAdminDocument(uid: String): Boolean {
        val user = auth.currentUser
        if (user != null && user.email.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true)) {
            if (user.isEmailVerified) return true
            val tokenVerified = try {
                val tokenResult = user.getIdToken(false).await()
                tokenResult.claims["email_verified"] == true
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                false
            }
            if (tokenVerified) return true
            // Fallback reload once in case cached user flags are stale
            val reloadedVerified = try {
                user.reload().await()
                auth.currentUser?.isEmailVerified == true
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                false
            }
            if (reloadedVerified) return true
        }
        return try {
            db.collection("admins").document(uid).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    // ---------- Real-time Streams ----------

    fun observeUserProfile(uid: String): Flow<UserProfile?> =
        db.collection("users").document(uid)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) snapshot.toObject(UserProfile::class.java, est) else null
            }
            .catch { logIfActive(it, OperationType.GET, "users/$uid", uid); throw it }

    fun observeWallet(uid: String): Flow<Wallet?> =
        db.collection("wallets").document(uid)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) snapshot.toObject(Wallet::class.java, est) else null
            }
            .catch { logIfActive(it, OperationType.GET, "wallets/$uid", uid); throw it }

    fun observeAppConfig(): Flow<AppConfig> =
        db.collection("app_config").document("settings")
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(AppConfig::class.java, est) ?: AppConfig()
                } else {
                    AppConfig()
                }
            }
            .catch { error ->
                val fsErr = findFirestoreError(error)
                if (fsErr == null && error is CancellationException) throw error
                emit(AppConfig())
            }

    fun observeActiveAnnouncements(uid: String): Flow<List<Announcement>> =
        db.collection("announcements")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(Announcement::class.java, est)
                    .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { logIfActive(it, OperationType.LIST, "announcements", uid); throw it }

    fun observeActiveTasks(uid: String): Flow<List<EarningTask>> =
        db.collection("tasks")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(EarningTask::class.java, est)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { logIfActive(it, OperationType.LIST, "tasks", uid); throw it }

    fun observeUserSubmissions(uid: String): Flow<List<TaskSubmission>> =
        db.collection("task_submissions")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(TaskSubmission::class.java, est)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { logIfActive(it, OperationType.LIST, "task_submissions", uid); throw it }

    fun observeUserSmsRecords(uid: String): Flow<List<SmsRecord>> =
        db.collection("sms_records")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(SmsRecord::class.java, est)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { logIfActive(it, OperationType.LIST, "sms_records", uid); throw it }

    fun observeUserTransactions(uid: String): Flow<List<TransactionRecord>> =
        db.collection("transactions")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(TransactionRecord::class.java, est)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { logIfActive(it, OperationType.LIST, "transactions", uid); throw it }

    fun observeUserWithdrawals(uid: String): Flow<List<WithdrawalRequest>> =
        db.collection("withdrawals")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(WithdrawalRequest::class.java, est)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { logIfActive(it, OperationType.LIST, "withdrawals", uid); throw it }

    fun observeMyReferrals(uid: String): Flow<List<ReferralRecord>> =
        db.collection("referrals")
            .whereEqualTo("referrerId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(ReferralRecord::class.java, est)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { logIfActive(it, OperationType.LIST, "referrals", uid); throw it }

    fun observeMyReferralRewards(uid: String): Flow<List<ReferralReward>> =
        db.collection("referral_rewards")
            .whereEqualTo("referrerId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(ReferralReward::class.java, est)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { logIfActive(it, OperationType.LIST, "referral_rewards", uid); throw it }

    fun observeNotifications(uid: String): Flow<List<AppNotification>> =
        db.collection("notifications")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(AppNotification::class.java, est)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { logIfActive(it, OperationType.LIST, "notifications", uid); throw it }

    fun observeHasAppPassword(uid: String): Flow<Boolean> =
        db.collection("user_credentials").document(uid)
            .snapshots()
            .map { it.exists() && !it.getString("passwordHash").isNullOrBlank() }
            .catch { error ->
                val fsErr = findFirestoreError(error)
                if (fsErr == null && error is CancellationException) throw error
                emit(false)
            }

    fun observeMyWhatsAppRequests(uid: String): Flow<List<WhatsAppConnectionRequest>> =
        db.collection("whatsapp_connection_requests")
            .whereEqualTo("user_id", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(WhatsAppConnectionRequest::class.java, est)
                    .sortedByDescending { it.created_at ?: Timestamp(0, 0) }
            }
            .catch { logIfActive(it, OperationType.LIST, "whatsapp_connection_requests", uid); throw it }

    fun observePrivateWhatsAppCode(requestId: String): Flow<WhatsAppPrivateCode?> =
        db.collection("whatsapp_connection_requests")
            .document(requestId)
            .collection("private")
            .document("linking")
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) snapshot.toObject(WhatsAppPrivateCode::class.java, est) else null
            }
            .catch { error ->
                val fsErr = findFirestoreError(error)
                if (fsErr == null && error is CancellationException) throw error
                emit(null)
            }

    // ---------- Registration & Automatic ৳100 Welcome Bonus ----------

    suspend fun registerUser(
        fullName: String,
        rawMobile: String,
        rawReferralCode: String,
        password: String
    ): Result<UserProfile> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanName = fullName.trim()
        val e164Phone = normalizePhoneToE164(rawMobile)
        val normalizedPhone = phoneRegistryKey(rawMobile)
        val cleanRefCode = rawReferralCode.trim().uppercase(Locale.US).filter { it.isLetterOrDigit() }

        if (cleanName.length < 2 || cleanName.length > 80) {
            return Result.failure(IllegalArgumentException("Full Name must be between 2 and 80 characters."))
        }
        if (e164Phone == null || normalizedPhone.length !in 10..15) {
            return Result.failure(IllegalArgumentException("Enter a valid active mobile number (e.g. 017XXXXXXXX)."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        val verifiedPhone = auth.currentUser?.phoneNumber.orEmpty()
        val verifiedEmail = auth.currentUser?.email.orEmpty()
        if (verifiedPhone.isBlank() && verifiedEmail.isBlank()) {
            return Result.failure(IllegalStateException("Please verify your mobile number via SMS OTP or sign in with Google first."))
        }
        if (verifiedPhone.isNotBlank() && !phonesMatch(verifiedPhone, e164Phone)) {
            return Result.failure(IllegalStateException("Verified mobile number does not match the number entered."))
        }

        return try {
            // Check duplicate mobile number across normalized and legacy BD formats
            val phoneRef = db.collection("phone_registry").document(normalizedPhone)
            for (candidateKey in candidatePhoneRegistryKeys(rawMobile)) {
                val snap = db.collection("phone_registry").document(candidateKey).get().await()
                if (snap.exists() && snap.getString("userId") != uid) {
                    return Result.failure(
                        IllegalStateException("This mobile number is already registered. Please log in instead.")
                    )
                }
            }

            // Read welcome bonus config
            val configSnap = try {
                db.collection("app_config").document("settings").get().await()
            } catch (_: Exception) {
                null
            }
            val welcomeBonus = if (configSnap != null && configSnap.exists()) {
                configSnap.getDouble("welcomeBonus") ?: 100.0
            } else {
                100.0
            }

            // Resolve optional referral code (never allow self-referral)
            var referrerUid: String? = null
            var validUsedCode: String? = null
            if (cleanRefCode.isNotEmpty()) {
                if (cleanRefCode.length < 4 || cleanRefCode.length > 24) {
                    return Result.failure(IllegalArgumentException("Referral code format is invalid."))
                }
                val refSnap = db.collection("referral_codes").document(cleanRefCode).get().await()
                if (!refSnap.exists()) {
                    return Result.failure(IllegalArgumentException("Referral code '$cleanRefCode' was not found."))
                }
                val ownerUid = refSnap.getString("userId").orEmpty()
                if (ownerUid.isBlank() || ownerUid == uid) {
                    return Result.failure(IllegalArgumentException("You cannot refer yourself."))
                }
                referrerUid = ownerUid
                validUsedCode = cleanRefCode
            }

            // Prevent duplicate account registration on same UID
            val userRef = db.collection("users").document(uid)
            val existingUser = userRef.get().await()
            if (existingUser.exists()) {
                return Result.failure(
                    IllegalStateException("This mobile number is already registered. Please go to Login.")
                )
            }

            val myReferralCode = generateReferralCode(uid)
            val email = if (verifiedPhone.isNotBlank()) "" else verifiedEmail
            val isPhoneVerified = verifiedPhone.isNotBlank()
            val hashedPassword = withContext(Dispatchers.Default) { PasswordHasher.hash(password) }
            val batch = db.batch()

            // 1. Reserve phone number
            batch.set(
                phoneRef,
                mapOf(
                    "userId" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            // 2. Register unique referral code
            batch.set(
                db.collection("referral_codes").document(myReferralCode),
                mapOf(
                    "userId" to uid,
                    "code" to myReferralCode,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            // 2b. Owner-only hashed password credential (never plaintext, never readable by admins)
            batch.set(
                db.collection("user_credentials").document(uid),
                mapOf(
                    "userId" to uid,
                    "passwordHash" to hashedPassword.hashBase64,
                    "passwordSalt" to hashedPassword.saltBase64,
                    "passwordIterations" to hashedPassword.iterations,
                    "mobileVerified" to isPhoneVerified,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            // 3. User profile (no balance fields here; role locked to 'user')
            val userMap = mutableMapOf<String, Any>(
                "userId" to uid,
                "fullName" to cleanName,
                "email" to email,
                "mobileNumber" to e164Phone,
                "referralCode" to myReferralCode,
                "role" to "user",
                "status" to "active",
                "whatsappCountryCode" to "+880",
                "whatsappNumber" to "",
                "whatsappStatus" to "disconnected",
                "welcomeBonusCredited" to true,
                "firstWithdrawalPaid" to false,
                "lastSeenAt" to FieldValue.serverTimestamp(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (validUsedCode != null && referrerUid != null) {
                userMap["referredByCode"] = validUsedCode
                userMap["referredByUid"] = referrerUid
            }
            batch.set(userRef, userMap)

            // 4. Immutable welcome bonus transaction (deterministic ID prevents double claim)
            val welcomeTxId = "welcome_$uid"
            batch.set(
                db.collection("transactions").document(welcomeTxId),
                mapOf(
                    "userId" to uid,
                    "type" to "welcome_bonus",
                    "amount" to welcomeBonus,
                    "title" to "Welcome Bonus",
                    "status" to "completed",
                    "referenceId" to welcomeTxId,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            // 5. Wallet initialized with exact welcome bonus
            batch.set(
                db.collection("wallets").document(uid),
                mapOf(
                    "userId" to uid,
                    "mainBalance" to welcomeBonus,
                    "welcomeBonus" to welcomeBonus,
                    "smsEarnings" to 0.0,
                    "taskEarnings" to 0.0,
                    "referralEarnings" to 0.0,
                    "totalWithdrawn" to 0.0,
                    "welcomeBonusClaimed" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            // 6. Welcome bonus notification
            batch.set(
                db.collection("notifications").document("welcome_$uid"),
                mapOf(
                    "userId" to uid,
                    "title" to "Welcome Bonus Received",
                    "message" to "৳${welcomeBonus.toInt()} has been automatically credited to your TAKA volcano Main Balance.",
                    "type" to "welcome_bonus",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            // 7. Permanent referral relationship (document ID = referredUid prevents duplicates)
            if (validUsedCode != null && referrerUid != null) {
                batch.set(
                    db.collection("referrals").document(uid),
                    mapOf(
                        "referredUid" to uid,
                        "referredName" to cleanName,
                        "referrerId" to referrerUid,
                        "referralCode" to validUsedCode,
                        "status" to "pending",
                        "bonusAmount" to 0.0,
                        "bonusCredited" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()
            val created = userRef.get().await().toObject(UserProfile::class.java, est)
                ?: UserProfile(
                    userId = uid,
                    fullName = cleanName,
                    email = email,
                    mobileNumber = e164Phone,
                    referralCode = myReferralCode,
                    referredByCode = validUsedCode.orEmpty(),
                    referredByUid = referrerUid.orEmpty(),
                    welcomeBonusCredited = true
                )
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(Exception(friendlyFirestoreMessage(e, "Registration failed.")))
        }
    }

    suspend fun touchLastSeen(): Result<Unit> = runMutation(OperationType.UPDATE, "users") { uid ->
        db.collection("users").document(uid)
            .update(
                mapOf(
                    "lastSeenAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
    }

    suspend fun updateProfileName(fullName: String): Result<Unit> {
        val clean = fullName.trim()
        if (clean.length < 2 || clean.length > 80) {
            return Result.failure(IllegalArgumentException("Name must be 2–80 characters."))
        }
        return runMutation(OperationType.UPDATE, "users") { uid ->
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "fullName" to clean,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
        }
    }

    // ---------- App Password Verification & Reset (Owner-Only PBKDF2) ----------

    suspend fun hasRegisteredProfileForCurrentUser(): Boolean {
        val uid = auth.currentUser?.uid ?: return false
        return try {
            db.collection("users").document(uid).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    suspend fun verifyPasswordForCurrentUser(password: String): Result<Boolean> {
        if (password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter your password."))
        }
        return try {
            val uid = requireUserId()
            val credSnap = db.collection("user_credentials").document(uid).get().await()
            if (!credSnap.exists()) {
                return Result.failure(IllegalStateException("No password is set for this account yet. Use Forgot Password to set one."))
            }
            val hash = credSnap.getString("passwordHash").orEmpty()
            val salt = credSnap.getString("passwordSalt").orEmpty()
            val iterations = (credSnap.getLong("passwordIterations") ?: PasswordHasher.DEFAULT_ITERATIONS.toLong()).toInt()
            val ok = withContext(Dispatchers.Default) {
                PasswordHasher.verify(password, hash, salt, iterations)
            }
            if (ok) Result.success(true)
            else Result.failure(IllegalArgumentException("Incorrect password. Please try again or use Forgot Password."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "user_credentials")
            Result.failure(Exception(friendlyFirestoreMessage(e, "Login verification failed.")))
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

    suspend fun setOrResetAppPassword(newPassword: String): Result<Unit> {
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("New password must be at least 6 characters."))
        }
        return runMutation(OperationType.WRITE, "user_credentials") { uid ->
            val hashed = withContext(Dispatchers.Default) { PasswordHasher.hash(newPassword) }
            val ref = db.collection("user_credentials").document(uid)
            val snap = ref.get().await()
            val isPhoneVerified = auth.currentUser?.phoneNumber != null
            if (snap.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "passwordHash" to hashed.hashBase64,
                    "passwordSalt" to hashed.saltBase64,
                    "passwordIterations" to hashed.iterations,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (isPhoneVerified) {
                    updates["mobileVerified"] = true
                }
                ref.update(updates).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "passwordHash" to hashed.hashBase64,
                        "passwordSalt" to hashed.saltBase64,
                        "passwordIterations" to hashed.iterations,
                        "mobileVerified" to isPhoneVerified,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
    }

    // ---------- WhatsApp Connection Request (Official Authorized Flow Only) ----------

    suspend fun createWhatsAppRequest(
        profile: UserProfile,
        countryCode: String,
        rawNumber: String
    ): Result<String> {
        val rawCode = countryCode.trim().ifEmpty { "+880" }
        val cleanCode = (if (rawCode.startsWith("+")) rawCode else "+$rawCode")
            .filterIndexed { idx, ch -> (idx == 0 && ch == '+') || ch.isDigit() }
            .take(8)
        val cleanNumber = rawNumber.filter { it.isDigit() }.take(15)
        if (cleanCode.length < 2) {
            return Result.failure(IllegalArgumentException("Enter a valid country code (e.g. +880)."))
        }
        if (cleanNumber.length < 7 || cleanNumber.length > 15) {
            return Result.failure(IllegalArgumentException("Enter a valid WhatsApp mobile number (7–15 digits)."))
        }
        val fullWhatsAppNumber = "$cleanCode$cleanNumber"
        if (fullWhatsAppNumber.length < 8 || fullWhatsAppNumber.length > 24) {
            return Result.failure(IllegalArgumentException("WhatsApp number with country code is invalid."))
        }

        return try {
            val uid = requireUserId()
            val reqRef = db.collection("whatsapp_connection_requests").document()
            val reqId = reqRef.id
            val notifId = "wa_req_${uid}_$reqId"
            val userName = profile.fullName.trim().ifBlank { "Member" }.take(80)
            val regMobile = profile.mobileNumber.trim().ifBlank { "0000000" }.take(20)

            val batch = db.batch()
            // Dedicated whatsapp_connection_requests record with exact snake_case fields
            batch.set(
                reqRef,
                mapOf(
                    "request_id" to reqId,
                    "user_id" to uid,
                    "user_name" to userName,
                    "registered_mobile" to regMobile,
                    "whatsapp_number" to fullWhatsAppNumber,
                    "country_code" to cleanCode,
                    "request_status" to "pending_approval",
                    "verified_connection_status" to "unverified",
                    "admin_note" to "",
                    "created_at" to FieldValue.serverTimestamp(),
                    "updated_at" to FieldValue.serverTimestamp()
                )
            )
            // Update user's summary status — NEVER sets 'active' from client
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "whatsappCountryCode" to cleanCode,
                    "whatsappNumber" to cleanNumber,
                    "whatsappStatus" to "pending_auth",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            // Owner-scoped submission notification
            batch.set(
                db.collection("notifications").document(notifId),
                mapOf(
                    "userId" to uid,
                    "title" to "WhatsApp Request Submitted",
                    "message" to "Your connection request for $fullWhatsAppNumber (ID: ${reqId.take(8)}) is Pending Approval.",
                    "type" to "whatsapp_request_submitted",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(reqId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "whatsapp_connection_requests")
            Result.failure(Exception(friendlyFirestoreMessage(e, "Could not submit WhatsApp connection request.")))
        }
    }

    suspend fun disconnectWhatsApp(): Result<Unit> = runMutation(OperationType.UPDATE, "users") { uid ->
        db.collection("users").document(uid)
            .update(
                mapOf(
                    "whatsappStatus" to "disconnected",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
    }

    // ---------- Task Submission ----------

    suspend fun submitTask(
        task: EarningTask,
        userName: String,
        details: String
    ): Result<String> {
        val cleanDetails = details.trim()
        if (cleanDetails.length < 3 || cleanDetails.length > 1500) {
            return Result.failure(IllegalArgumentException("Submission details must be 3–1500 characters."))
        }
        return try {
            val uid = requireUserId()
            val docRef = db.collection("task_submissions").document()
            val payload = mapOf(
                "taskId" to task.id,
                "taskTitle" to task.title.take(120),
                "userId" to uid,
                "userName" to userName.take(80),
                "submissionDetails" to cleanDetails,
                "deliveryVerified" to false,
                "rewardAmount" to 0.0,
                "requestedReward" to task.rewardAmount,
                "status" to "pending",
                "adminNote" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "task_submissions")
            Result.failure(Exception(friendlyFirestoreMessage(e, "Failed to submit task.")))
        }
    }

    // ---------- SMS Earning Submission ----------

    suspend fun submitSmsRecord(
        userName: String,
        campaignName: String,
        recipientCount: Int,
        deliveredCount: Int,
        providerMessageId: String,
        ratePerSms: Double,
        consentConfirmed: Boolean
    ): Result<String> {
        val cleanCampaign = campaignName.trim()
        val cleanMsgId = providerMessageId.trim()
        if (cleanCampaign.length < 2 || cleanCampaign.length > 120) {
            return Result.failure(IllegalArgumentException("Campaign name must be 2–120 characters."))
        }
        if (recipientCount < 1 || recipientCount > 10000) {
            return Result.failure(IllegalArgumentException("Recipient count must be between 1 and 10,000."))
        }
        if (deliveredCount < 0 || deliveredCount > recipientCount) {
            return Result.failure(IllegalArgumentException("Delivered count cannot exceed recipient count."))
        }
        if (cleanMsgId.length < 2 || cleanMsgId.length > 128) {
            return Result.failure(IllegalArgumentException("Enter a valid authorized provider batch/message ID."))
        }
        if (!consentConfirmed) {
            return Result.failure(IllegalArgumentException("You must confirm recipients opted in (consent-based messaging)."))
        }
        return try {
            val uid = requireUserId()
            val docRef = db.collection("sms_records").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "userName" to userName.take(80),
                    "campaignName" to cleanCampaign,
                    "recipientCount" to recipientCount,
                    "deliveredCount" to deliveredCount,
                    "ratePerSms" to ratePerSms,
                    "rewardAmount" to 0.0, // Credited ONLY after admin verifies delivery & approves
                    "providerMessageId" to cleanMsgId,
                    "consentConfirmed" to true,
                    "deliveryVerified" to false,
                    "duplicateChecked" to false,
                    "status" to "pending",
                    "adminNote" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "sms_records")
            Result.failure(Exception(friendlyFirestoreMessage(e, "Failed to log SMS record.")))
        }
    }

    // ---------- Withdrawal Request ----------

    suspend fun requestWithdrawal(
        userName: String,
        method: String,
        accountNumber: String,
        amount: Double,
        minWithdrawal: Double,
        availableBalance: Double
    ): Result<String> {
        val cleanMethod = method.lowercase(Locale.US)
        val cleanAccount = accountNumber.filter { it.isDigit() }
        if (cleanMethod != "nagad") {
            return Result.failure(IllegalArgumentException("Withdrawals are available via Nagad only."))
        }
        if (cleanAccount.length < 10 || cleanAccount.length > 16) {
            return Result.failure(IllegalArgumentException("Enter a valid Nagad account number (11 digits)."))
        }
        if (amount < minWithdrawal) {
            return Result.failure(IllegalArgumentException("Minimum withdrawal is ৳${minWithdrawal.toInt()}."))
        }
        if (amount > availableBalance) {
            return Result.failure(IllegalArgumentException("Insufficient balance (available: ৳${availableBalance.toInt()})."))
        }
        return try {
            val uid = requireUserId()
            val docRef = db.collection("withdrawals").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "userName" to userName.take(80),
                    "method" to cleanMethod,
                    "accountNumber" to cleanAccount,
                    "amount" to amount,
                    "status" to "pending",
                    "paymentReference" to "",
                    "adminNote" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "withdrawals")
            Result.failure(Exception(friendlyFirestoreMessage(e, "Withdrawal request failed.")))
        }
    }

    // ---------- Notifications ----------

    suspend fun markNotificationRead(notificationId: String): Result<Unit> =
        runMutation(OperationType.UPDATE, "notifications/$notificationId") { _ ->
            db.collection("notifications").document(notificationId)
                .update(mapOf("read" to true))
                .await()
        }

    suspend fun markAllNotificationsRead(ids: List<String>): Result<Unit> =
        runMutation(OperationType.UPDATE, "notifications") { _ ->
            val batch = db.batch()
            ids.take(400).forEach { id ->
                batch.update(db.collection("notifications").document(id), mapOf("read" to true))
            }
            batch.commit().await()
        }

    // ---------- Helpers ----------

    private suspend fun runMutation(
        op: OperationType,
        path: String,
        block: suspend (String) -> Unit
    ): Result<Unit> = try {
        val uid = requireUserId()
        block(uid)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, op, path)
        Result.failure(Exception(friendlyFirestoreMessage(e)))
    }

    private fun logIfActive(error: Throwable, op: OperationType, path: String, uid: String) {
        val fsErr = findFirestoreError(error)
        if (fsErr == null && error is CancellationException) return
        if (auth.currentUser?.uid == uid) {
            handleFirestoreError(fsErr ?: error, op, path)
        }
    }

    private fun findFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private fun generateReferralCode(uid: String): String {
        val clean = uid.uppercase(Locale.US).filter { it.isLetterOrDigit() }
        val suffix = clean.take(6).padEnd(6, 'X')
        val hash = (uid.hashCode() and 0x7FFFFFFF).toString(36).uppercase(Locale.US).take(2).padStart(2, '0')
        return "TV$suffix$hash".take(10)
    }
}
