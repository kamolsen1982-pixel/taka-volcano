package com.example.data

import java.util.Date

/**
 * Pure-Kotlin timestamp wrapper compatible with existing UI formatting helpers.
 */
data class AppTimestamp(val millis: Long = System.currentTimeMillis()) : Comparable<AppTimestamp> {
    fun toDate(): Date = Date(millis)

    override fun compareTo(other: AppTimestamp): Int = millis.compareTo(other.millis)

    companion object {
        fun now(): AppTimestamp = AppTimestamp(System.currentTimeMillis())
        fun fromMillis(millis: Long): AppTimestamp = AppTimestamp(millis)
    }
}

data class UserProfile(
    val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val mobileNumber: String = "",
    val referralCode: String = "",
    val referredByCode: String = "",
    val referredByUid: String = "",
    val role: String = "user",
    val status: String = "active",
    val whatsappCountryCode: String = "+880",
    val whatsappNumber: String = "",
    val whatsappStatus: String = "disconnected",
    val welcomeBonusCredited: Boolean = false,
    val firstWithdrawalPaid: Boolean = false,
    val lastSeenAt: AppTimestamp? = null,
    val createdAt: AppTimestamp? = null,
    val updatedAt: AppTimestamp? = null
)

data class Wallet(
    val id: String = "",
    val userId: String = "",
    val mainBalance: Double = 0.0,
    val welcomeBonus: Double = 0.0,
    val smsEarnings: Double = 0.0,
    val taskEarnings: Double = 0.0,
    val referralEarnings: Double = 0.0,
    val totalWithdrawn: Double = 0.0,
    val welcomeBonusClaimed: Boolean = false,
    val updatedAt: AppTimestamp? = null
) {
    val totalEarnings: Double
        get() = welcomeBonus + smsEarnings + taskEarnings + referralEarnings
}

data class TransactionRecord(
    val id: String = "",
    val userId: String = "",
    val type: String = "adjustment",
    val amount: Double = 0.0,
    val title: String = "",
    val status: String = "completed",
    val referenceId: String = "",
    val createdAt: AppTimestamp? = null
)

data class EarningTask(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "general",
    val rewardAmount: Double = 0.0,
    val instructions: String = "",
    val active: Boolean = true,
    val createdBy: String = "",
    val createdAt: AppTimestamp? = null,
    val updatedAt: AppTimestamp? = null
)

data class TaskSubmission(
    val id: String = "",
    val taskId: String = "",
    val taskTitle: String = "",
    val userId: String = "",
    val userName: String = "",
    val submissionDetails: String = "",
    val deliveryVerified: Boolean = false,
    val rewardAmount: Double = 0.0,
    val requestedReward: Double = 0.0,
    val status: String = "pending",
    val adminNote: String = "",
    val createdAt: AppTimestamp? = null,
    val updatedAt: AppTimestamp? = null
)

data class SmsRecord(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val campaignName: String = "",
    val recipientCount: Long = 0L,
    val deliveredCount: Long = 0L,
    val ratePerSms: Double = 2.0,
    val rewardAmount: Double = 0.0,
    val providerMessageId: String = "",
    val consentConfirmed: Boolean = false,
    val deliveryVerified: Boolean = false,
    val duplicateChecked: Boolean = false,
    val status: String = "pending",
    val adminNote: String = "",
    val createdAt: AppTimestamp? = null,
    val updatedAt: AppTimestamp? = null
)

data class ReferralRecord(
    val id: String = "",
    val referredUid: String = "",
    val referredName: String = "",
    val referrerId: String = "",
    val referralCode: String = "",
    val status: String = "pending",
    val bonusAmount: Double = 0.0,
    val bonusCredited: Boolean = false,
    val createdAt: AppTimestamp? = null,
    val updatedAt: AppTimestamp? = null
)

data class WithdrawalRequest(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val method: String = "nagad",
    val accountNumber: String = "",
    val amount: Double = 0.0,
    val status: String = "pending",
    val paymentReference: String = "",
    val adminNote: String = "",
    val createdAt: AppTimestamp? = null,
    val updatedAt: AppTimestamp? = null
)

data class Announcement(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val active: Boolean = true,
    val createdBy: String = "",
    val createdAt: AppTimestamp? = null,
    val updatedAt: AppTimestamp? = null
)

data class AppNotification(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "info",
    val read: Boolean = false,
    val createdAt: AppTimestamp? = null
)

data class AdminLog(
    val id: String = "",
    val adminUid: String = "",
    val adminEmail: String = "",
    val action: String = "",
    val targetPath: String = "",
    val details: String = "",
    val createdAt: AppTimestamp? = null
)

data class AppConfig(
    val id: String = "settings",
    val welcomeBonus: Double = 100.0,
    val referralBonus: Double = 50.0,
    val smsRewardRate: Double = 2.0,
    val minWithdrawal: Double = 250.0,
    val apkVersion: String = "1.0.0",
    val apkSize: String = "20.5 MB",
    val apkDownloadUrl: String = "",
    val apkSha256: String = "",
    val apkReleaseNotes: String = "TAKA volcano local edition — fast Name, Mobile Number & Password registration with no OTP required.",
    val lifetimeShareEnabled: Boolean = false,
    val whatsappTaskReward: Double = 200.0,
    val updatedAt: AppTimestamp? = null
)

data class ReferralReward(
    val id: String = "",
    val referrerId: String = "",
    val referredUid: String = "",
    val referredName: String = "",
    val bonusAmount: Double = 0.0,
    val withdrawalId: String = "",
    val status: String = "credited",
    val createdAt: AppTimestamp? = null
)

data class WhatsAppConnectionRequest(
    val id: String = "",
    val request_id: String = "",
    val user_id: String = "",
    val user_name: String = "",
    val registered_mobile: String = "",
    val whatsapp_number: String = "",
    val country_code: String = "+880",
    val request_status: String = "request_submitted",
    val verified_connection_status: String = "unverified",
    val admin_note: String = "",
    val created_at: AppTimestamp? = null,
    val updated_at: AppTimestamp? = null
)

data class WhatsAppPrivateCode(
    val id: String = "linking",
    val pairing_code: String = "",
    val source: String = "",
    val expires_at: AppTimestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
