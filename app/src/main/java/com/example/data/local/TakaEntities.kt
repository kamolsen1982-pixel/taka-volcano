package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["mobileKey"], unique = true),
        Index(value = ["referralCode"], unique = true)
    ]
)
data class UserEntity(
    @PrimaryKey val userId: String,
    val fullName: String,
    val email: String = "",
    val mobileNumber: String,
    val mobileKey: String,
    val referralCode: String,
    val referredByCode: String = "",
    val referredByUid: String = "",
    val role: String = "user",
    val status: String = "active",
    val whatsappCountryCode: String = "+880",
    val whatsappNumber: String = "",
    val whatsappStatus: String = "disconnected",
    val welcomeBonusCredited: Boolean = true,
    val firstWithdrawalPaid: Boolean = false,
    val lastSeenMillis: Long = System.currentTimeMillis(),
    val createdMillis: Long = System.currentTimeMillis(),
    val updatedMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_credentials")
data class UserCredentialEntity(
    @PrimaryKey val userId: String,
    val passwordHash: String,
    val passwordSalt: String,
    val passwordIterations: Int,
    val createdMillis: Long = System.currentTimeMillis(),
    val updatedMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallets")
data class WalletEntity(
    @PrimaryKey val userId: String,
    val mainBalance: Double = 0.0,
    val welcomeBonus: Double = 0.0,
    val smsEarnings: Double = 0.0,
    val taskEarnings: Double = 0.0,
    val referralEarnings: Double = 0.0,
    val totalWithdrawn: Double = 0.0,
    val welcomeBonusClaimed: Boolean = true,
    val updatedMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "transactions", indices = [Index("userId")])
data class TransactionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val type: String,
    val amount: Double,
    val title: String,
    val status: String,
    val referenceId: String,
    val createdMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val rewardAmount: Double,
    val instructions: String,
    val active: Boolean = true,
    val createdBy: String,
    val createdMillis: Long = System.currentTimeMillis(),
    val updatedMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "task_submissions", indices = [Index("userId")])
data class TaskSubmissionEntity(
    @PrimaryKey val id: String,
    val taskId: String,
    val taskTitle: String,
    val userId: String,
    val userName: String,
    val submissionDetails: String,
    val deliveryVerified: Boolean = false,
    val rewardAmount: Double = 0.0,
    val requestedReward: Double = 0.0,
    val status: String = "pending",
    val adminNote: String = "",
    val createdMillis: Long = System.currentTimeMillis(),
    val updatedMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "sms_records", indices = [Index("userId")])
data class SmsRecordEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userName: String,
    val campaignName: String,
    val recipientCount: Long,
    val deliveredCount: Long,
    val ratePerSms: Double,
    val rewardAmount: Double = 0.0,
    val providerMessageId: String,
    val consentConfirmed: Boolean = true,
    val deliveryVerified: Boolean = false,
    val duplicateChecked: Boolean = false,
    val status: String = "pending",
    val adminNote: String = "",
    val createdMillis: Long = System.currentTimeMillis(),
    val updatedMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "referrals", indices = [Index("referrerId")])
data class ReferralEntity(
    @PrimaryKey val referredUid: String,
    val referredName: String,
    val referrerId: String,
    val referralCode: String,
    val status: String = "pending",
    val bonusAmount: Double = 0.0,
    val bonusCredited: Boolean = false,
    val createdMillis: Long = System.currentTimeMillis(),
    val updatedMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "referral_rewards", indices = [Index("referrerId")])
data class ReferralRewardEntity(
    @PrimaryKey val id: String,
    val referrerId: String,
    val referredUid: String,
    val referredName: String,
    val bonusAmount: Double,
    val withdrawalId: String,
    val status: String = "credited",
    val createdMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "withdrawals", indices = [Index("userId")])
data class WithdrawalEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userName: String,
    val method: String = "nagad",
    val accountNumber: String,
    val amount: Double,
    val status: String = "pending",
    val paymentReference: String = "",
    val adminNote: String = "",
    val createdMillis: Long = System.currentTimeMillis(),
    val updatedMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val active: Boolean = true,
    val createdBy: String,
    val createdMillis: Long = System.currentTimeMillis(),
    val updatedMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications", indices = [Index("userId")])
data class NotificationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val message: String,
    val type: String = "info",
    val read: Boolean = false,
    val createdMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "admin_logs")
data class AdminLogEntity(
    @PrimaryKey val id: String,
    val adminUid: String,
    val adminEmail: String = "",
    val action: String,
    val targetPath: String,
    val details: String,
    val createdMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_config")
data class AppConfigEntity(
    @PrimaryKey val id: String = "settings",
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
    val updatedMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "whatsapp_connection_requests", indices = [Index("userId")])
data class WhatsAppRequestEntity(
    @PrimaryKey val requestId: String,
    val userId: String,
    val userName: String,
    val registeredMobile: String,
    val whatsappNumber: String,
    val countryCode: String = "+880",
    val requestStatus: String = "request_submitted",
    val verifiedConnectionStatus: String = "unverified",
    val adminNote: String = "",
    val createdMillis: Long = System.currentTimeMillis(),
    val updatedMillis: Long = System.currentTimeMillis()
)
