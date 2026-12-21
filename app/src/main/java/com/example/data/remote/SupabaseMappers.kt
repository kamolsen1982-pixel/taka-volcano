package com.example.data.remote

import com.example.data.AdminLog
import com.example.data.Announcement
import com.example.data.AppConfig
import com.example.data.AppNotification
import com.example.data.AppTimestamp
import com.example.data.EarningTask
import com.example.data.ReferralRecord
import com.example.data.ReferralReward
import com.example.data.SmsRecord
import com.example.data.TaskSubmission
import com.example.data.TransactionRecord
import com.example.data.UserProfile
import com.example.data.Wallet
import com.example.data.WhatsAppConnectionRequest
import com.example.data.WithdrawalRequest
import org.json.JSONArray
import org.json.JSONObject

private fun JSONObject.optTs(key: String): AppTimestamp? {
    val ms = optLong(key, 0L)
    return if (ms > 0L) AppTimestamp.fromMillis(ms) else null
}

fun JSONObject.toUserProfile(): UserProfile {
    val uid = optString("user_id")
    return UserProfile(
        id = uid,
        userId = uid,
        fullName = optString("full_name"),
        email = optString("email"),
        mobileNumber = optString("mobile_number"),
        referralCode = optString("referral_code"),
        referredByCode = optString("referred_by_code"),
        referredByUid = optString("referred_by_uid"),
        role = optString("role", "user"),
        status = optString("status", "active"),
        whatsappCountryCode = optString("whatsapp_country_code", "+880"),
        whatsappNumber = optString("whatsapp_number"),
        whatsappStatus = optString("whatsapp_status", "disconnected"),
        welcomeBonusCredited = optBoolean("welcome_bonus_credited", false),
        firstWithdrawalPaid = optBoolean("first_withdrawal_paid", false),
        lastSeenAt = optTs("last_seen_ms"),
        createdAt = optTs("created_ms"),
        updatedAt = optTs("updated_ms")
    )
}

fun JSONObject.toWallet(): Wallet {
    val uid = optString("user_id")
    return Wallet(
        id = uid,
        userId = uid,
        mainBalance = optDouble("main_balance", 0.0),
        welcomeBonus = optDouble("welcome_bonus", 0.0),
        smsEarnings = optDouble("sms_earnings", 0.0),
        taskEarnings = optDouble("task_earnings", 0.0),
        referralEarnings = optDouble("referral_earnings", 0.0),
        totalWithdrawn = optDouble("total_withdrawn", 0.0),
        welcomeBonusClaimed = optBoolean("welcome_bonus_claimed", false),
        updatedAt = optTs("updated_ms")
    )
}

fun JSONObject.toAppConfig(): AppConfig = AppConfig(
    id = optString("id", "settings"),
    welcomeBonus = optDouble("welcome_bonus", 100.0),
    referralBonus = optDouble("referral_bonus", 50.0),
    smsRewardRate = optDouble("sms_reward_rate", 2.0),
    minWithdrawal = optDouble("min_withdrawal", 250.0),
    apkVersion = optString("apk_version", "1.0.0"),
    apkSize = optString("apk_size", "20.5 MB"),
    apkDownloadUrl = optString("apk_download_url"),
    apkSha256 = optString("apk_sha256"),
    apkReleaseNotes = optString("apk_release_notes"),
    lifetimeShareEnabled = optBoolean("lifetime_share_enabled", false),
    whatsappTaskReward = optDouble("whatsapp_task_reward", 200.0),
    updatedAt = optTs("updated_ms")
)

fun JSONObject.toAnnouncement(): Announcement = Announcement(
    id = optString("id"),
    title = optString("title"),
    message = optString("message"),
    active = optBoolean("active", true),
    createdBy = optString("created_by"),
    createdAt = optTs("created_ms"),
    updatedAt = optTs("updated_ms")
)

fun JSONObject.toEarningTask(): EarningTask = EarningTask(
    id = optString("id"),
    title = optString("title"),
    description = optString("description"),
    category = optString("category", "general"),
    rewardAmount = optDouble("reward_amount", 0.0),
    instructions = optString("instructions"),
    active = optBoolean("active", true),
    createdBy = optString("created_by"),
    createdAt = optTs("created_ms"),
    updatedAt = optTs("updated_ms")
)

fun JSONObject.toTaskSubmission(): TaskSubmission = TaskSubmission(
    id = optString("id"),
    taskId = optString("task_id"),
    taskTitle = optString("task_title"),
    userId = optString("user_id"),
    userName = optString("user_name"),
    submissionDetails = optString("submission_details"),
    deliveryVerified = optBoolean("delivery_verified", false),
    rewardAmount = optDouble("reward_amount", 0.0),
    requestedReward = optDouble("requested_reward", 0.0),
    status = optString("status", "pending"),
    adminNote = optString("admin_note"),
    createdAt = optTs("created_ms"),
    updatedAt = optTs("updated_ms")
)

fun JSONObject.toSmsRecord(): SmsRecord = SmsRecord(
    id = optString("id"),
    userId = optString("user_id"),
    userName = optString("user_name"),
    campaignName = optString("campaign_name"),
    recipientCount = optLong("recipient_count", 0L),
    deliveredCount = optLong("delivered_count", 0L),
    ratePerSms = optDouble("rate_per_sms", 2.0),
    rewardAmount = optDouble("reward_amount", 0.0),
    providerMessageId = optString("provider_message_id"),
    consentConfirmed = optBoolean("consent_confirmed", false),
    deliveryVerified = optBoolean("delivery_verified", false),
    duplicateChecked = optBoolean("duplicate_checked", false),
    status = optString("status", "pending"),
    adminNote = optString("admin_note"),
    createdAt = optTs("created_ms"),
    updatedAt = optTs("updated_ms")
)

fun JSONObject.toTransactionRecord(): TransactionRecord = TransactionRecord(
    id = optString("id"),
    userId = optString("user_id"),
    type = optString("type", "adjustment"),
    amount = optDouble("amount", 0.0),
    title = optString("title"),
    status = optString("status", "completed"),
    referenceId = optString("reference_id"),
    createdAt = optTs("created_ms")
)

fun JSONObject.toWithdrawalRequest(): WithdrawalRequest = WithdrawalRequest(
    id = optString("id"),
    userId = optString("user_id"),
    userName = optString("user_name"),
    method = optString("method", "nagad"),
    accountNumber = optString("account_number"),
    amount = optDouble("amount", 0.0),
    status = optString("status", "pending"),
    paymentReference = optString("payment_reference"),
    adminNote = optString("admin_note"),
    createdAt = optTs("created_ms"),
    updatedAt = optTs("updated_ms")
)

fun JSONObject.toReferralRecord(): ReferralRecord {
    val refUid = optString("referred_uid")
    return ReferralRecord(
        id = refUid,
        referredUid = refUid,
        referredName = optString("referred_name"),
        referrerId = optString("referrer_id"),
        referralCode = optString("referral_code"),
        status = optString("status", "pending"),
        bonusAmount = optDouble("bonus_amount", 0.0),
        bonusCredited = optBoolean("bonus_credited", false),
        createdAt = optTs("created_ms"),
        updatedAt = optTs("updated_ms")
    )
}

fun JSONObject.toReferralReward(): ReferralReward = ReferralReward(
    id = optString("id"),
    referrerId = optString("referrer_id"),
    referredUid = optString("referred_uid"),
    referredName = optString("referred_name"),
    bonusAmount = optDouble("bonus_amount", 0.0),
    withdrawalId = optString("withdrawal_id"),
    status = optString("status", "credited"),
    createdAt = optTs("created_ms")
)

fun JSONObject.toAppNotification(): AppNotification = AppNotification(
    id = optString("id"),
    userId = optString("user_id"),
    title = optString("title"),
    message = optString("message"),
    type = optString("type", "info"),
    read = optBoolean("read", false),
    createdAt = optTs("created_ms")
)

fun JSONObject.toWhatsAppRequest(): WhatsAppConnectionRequest {
    val reqId = optString("request_id")
    return WhatsAppConnectionRequest(
        id = reqId,
        request_id = reqId,
        user_id = optString("user_id"),
        user_name = optString("user_name"),
        registered_mobile = optString("registered_mobile"),
        whatsapp_number = optString("whatsapp_number"),
        country_code = optString("country_code", "+880"),
        request_status = optString("request_status", "pending_approval"),
        verified_connection_status = optString("verified_connection_status", "unverified"),
        admin_note = optString("admin_note"),
        created_at = optTs("created_ms"),
        updated_at = optTs("updated_ms")
    )
}

fun JSONObject.toAdminLog(): AdminLog = AdminLog(
    id = optString("id"),
    adminUid = optString("admin_uid"),
    adminEmail = optString("admin_email"),
    action = optString("action"),
    targetPath = optString("target_path"),
    details = optString("details"),
    createdAt = optTs("created_ms")
)

fun <T> JSONArray?.mapObjects(transform: (JSONObject) -> T): List<T> {
    if (this == null || length() == 0) return emptyList()
    val result = ArrayList<T>(length())
    for (i in 0 until length()) {
        val obj = optJSONObject(i) ?: continue
        result.add(transform(obj))
    }
    return result
}
