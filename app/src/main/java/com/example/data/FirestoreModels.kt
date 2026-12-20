package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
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
    @ServerTimestamp val lastSeenAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Wallet(
    @DocumentId val id: String = "",
    val userId: String = "",
    val mainBalance: Double = 0.0,
    val welcomeBonus: Double = 0.0,
    val smsEarnings: Double = 0.0,
    val taskEarnings: Double = 0.0,
    val referralEarnings: Double = 0.0,
    val totalWithdrawn: Double = 0.0,
    val welcomeBonusClaimed: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val totalEarnings: Double
        get() = welcomeBonus + smsEarnings + taskEarnings + referralEarnings
}

@Keep
@IgnoreExtraProperties
data class TransactionRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "adjustment",
    val amount: Double = 0.0,
    val title: String = "",
    val status: String = "completed",
    val referenceId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EarningTask(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "general",
    val rewardAmount: Double = 0.0,
    val instructions: String = "",
    val active: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TaskSubmission(
    @DocumentId val id: String = "",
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
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SmsRecord(
    @DocumentId val id: String = "",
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
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReferralRecord(
    @DocumentId val id: String = "",
    val referredUid: String = "",
    val referredName: String = "",
    val referrerId: String = "",
    val referralCode: String = "",
    val status: String = "pending",
    val bonusAmount: Double = 0.0,
    val bonusCredited: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WithdrawalRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val method: String = "nagad",
    val accountNumber: String = "",
    val amount: Double = 0.0,
    val status: String = "pending",
    val paymentReference: String = "",
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val active: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "info",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminLog(
    @DocumentId val id: String = "",
    val adminUid: String = "",
    val adminEmail: String = "",
    val action: String = "",
    val targetPath: String = "",
    val details: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppConfig(
    @DocumentId val id: String = "settings",
    val welcomeBonus: Double = 100.0,
    val referralBonus: Double = 50.0,
    val smsRewardRate: Double = 2.0,
    val minWithdrawal: Double = 250.0,
    val apkVersion: String = "1.0.0",
    val apkSize: String = "18.4 MB",
    val apkDownloadUrl: String = "",
    val apkSha256: String = "",
    val apkReleaseNotes: String = "Initial official TAKA volcano Android release with Firebase security rules, referral tracking, task dashboard, and wallet ledger.",
    val lifetimeShareEnabled: Boolean = false,
    val whatsappTaskReward: Double = 200.0,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReferralReward(
    @DocumentId val id: String = "",
    val referrerId: String = "",
    val referredUid: String = "",
    val referredName: String = "",
    val bonusAmount: Double = 0.0,
    val withdrawalId: String = "",
    val status: String = "credited",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserCredential(
    @DocumentId val id: String = "",
    val userId: String = "",
    val passwordHash: String = "",
    val passwordSalt: String = "",
    val passwordIterations: Int = 120_000,
    val mobileVerified: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WhatsAppConnectionRequest(
    @DocumentId val id: String = "",
    val request_id: String = "",
    val user_id: String = "",
    val user_name: String = "",
    val registered_mobile: String = "",
    val whatsapp_number: String = "",
    val country_code: String = "+880",
    val request_status: String = "request_submitted",
    val verified_connection_status: String = "unverified",
    val admin_note: String = "",
    @ServerTimestamp val created_at: Timestamp? = null,
    @ServerTimestamp val updated_at: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WhatsAppPrivateCode(
    @DocumentId val id: String = "linking",
    val pairing_code: String = "",
    val source: String = "",
    @ServerTimestamp val expires_at: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
