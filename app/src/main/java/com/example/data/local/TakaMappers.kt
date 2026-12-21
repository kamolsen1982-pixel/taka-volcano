package com.example.data.local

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

fun UserEntity.toModel(): UserProfile = UserProfile(
    id = userId,
    userId = userId,
    fullName = fullName,
    email = email,
    mobileNumber = mobileNumber,
    referralCode = referralCode,
    referredByCode = referredByCode,
    referredByUid = referredByUid,
    role = role,
    status = status,
    whatsappCountryCode = whatsappCountryCode,
    whatsappNumber = whatsappNumber,
    whatsappStatus = whatsappStatus,
    welcomeBonusCredited = welcomeBonusCredited,
    firstWithdrawalPaid = firstWithdrawalPaid,
    lastSeenAt = AppTimestamp.fromMillis(lastSeenMillis),
    createdAt = AppTimestamp.fromMillis(createdMillis),
    updatedAt = AppTimestamp.fromMillis(updatedMillis)
)

fun WalletEntity.toModel(): Wallet = Wallet(
    id = userId,
    userId = userId,
    mainBalance = mainBalance,
    welcomeBonus = welcomeBonus,
    smsEarnings = smsEarnings,
    taskEarnings = taskEarnings,
    referralEarnings = referralEarnings,
    totalWithdrawn = totalWithdrawn,
    welcomeBonusClaimed = welcomeBonusClaimed,
    updatedAt = AppTimestamp.fromMillis(updatedMillis)
)

fun TransactionEntity.toModel(): TransactionRecord = TransactionRecord(
    id = id,
    userId = userId,
    type = type,
    amount = amount,
    title = title,
    status = status,
    referenceId = referenceId,
    createdAt = AppTimestamp.fromMillis(createdMillis)
)

fun TaskEntity.toModel(): EarningTask = EarningTask(
    id = id,
    title = title,
    description = description,
    category = category,
    rewardAmount = rewardAmount,
    instructions = instructions,
    active = active,
    createdBy = createdBy,
    createdAt = AppTimestamp.fromMillis(createdMillis),
    updatedAt = AppTimestamp.fromMillis(updatedMillis)
)

fun TaskSubmissionEntity.toModel(): TaskSubmission = TaskSubmission(
    id = id,
    taskId = taskId,
    taskTitle = taskTitle,
    userId = userId,
    userName = userName,
    submissionDetails = submissionDetails,
    deliveryVerified = deliveryVerified,
    rewardAmount = rewardAmount,
    requestedReward = requestedReward,
    status = status,
    adminNote = adminNote,
    createdAt = AppTimestamp.fromMillis(createdMillis),
    updatedAt = AppTimestamp.fromMillis(updatedMillis)
)

fun SmsRecordEntity.toModel(): SmsRecord = SmsRecord(
    id = id,
    userId = userId,
    userName = userName,
    campaignName = campaignName,
    recipientCount = recipientCount,
    deliveredCount = deliveredCount,
    ratePerSms = ratePerSms,
    rewardAmount = rewardAmount,
    providerMessageId = providerMessageId,
    consentConfirmed = consentConfirmed,
    deliveryVerified = deliveryVerified,
    duplicateChecked = duplicateChecked,
    status = status,
    adminNote = adminNote,
    createdAt = AppTimestamp.fromMillis(createdMillis),
    updatedAt = AppTimestamp.fromMillis(updatedMillis)
)

fun ReferralEntity.toModel(): ReferralRecord = ReferralRecord(
    id = referredUid,
    referredUid = referredUid,
    referredName = referredName,
    referrerId = referrerId,
    referralCode = referralCode,
    status = status,
    bonusAmount = bonusAmount,
    bonusCredited = bonusCredited,
    createdAt = AppTimestamp.fromMillis(createdMillis),
    updatedAt = AppTimestamp.fromMillis(updatedMillis)
)

fun ReferralRewardEntity.toModel(): ReferralReward = ReferralReward(
    id = id,
    referrerId = referrerId,
    referredUid = referredUid,
    referredName = referredName,
    bonusAmount = bonusAmount,
    withdrawalId = withdrawalId,
    status = status,
    createdAt = AppTimestamp.fromMillis(createdMillis)
)

fun WithdrawalEntity.toModel(): WithdrawalRequest = WithdrawalRequest(
    id = id,
    userId = userId,
    userName = userName,
    method = method,
    accountNumber = accountNumber,
    amount = amount,
    status = status,
    paymentReference = paymentReference,
    adminNote = adminNote,
    createdAt = AppTimestamp.fromMillis(createdMillis),
    updatedAt = AppTimestamp.fromMillis(updatedMillis)
)

fun AnnouncementEntity.toModel(): Announcement = Announcement(
    id = id,
    title = title,
    message = message,
    active = active,
    createdBy = createdBy,
    createdAt = AppTimestamp.fromMillis(createdMillis),
    updatedAt = AppTimestamp.fromMillis(updatedMillis)
)

fun NotificationEntity.toModel(): AppNotification = AppNotification(
    id = id,
    userId = userId,
    title = title,
    message = message,
    type = type,
    read = read,
    createdAt = AppTimestamp.fromMillis(createdMillis)
)

fun AdminLogEntity.toModel(): AdminLog = AdminLog(
    id = id,
    adminUid = adminUid,
    adminEmail = adminEmail,
    action = action,
    targetPath = targetPath,
    details = details,
    createdAt = AppTimestamp.fromMillis(createdMillis)
)

fun AppConfigEntity.toModel(): AppConfig = AppConfig(
    id = id,
    welcomeBonus = welcomeBonus,
    referralBonus = referralBonus,
    smsRewardRate = smsRewardRate,
    minWithdrawal = minWithdrawal,
    apkVersion = apkVersion,
    apkSize = apkSize,
    apkDownloadUrl = apkDownloadUrl,
    apkSha256 = apkSha256,
    apkReleaseNotes = apkReleaseNotes,
    lifetimeShareEnabled = lifetimeShareEnabled,
    whatsappTaskReward = whatsappTaskReward,
    updatedAt = AppTimestamp.fromMillis(updatedMillis)
)

fun WhatsAppRequestEntity.toModel(): WhatsAppConnectionRequest = WhatsAppConnectionRequest(
    id = requestId,
    request_id = requestId,
    user_id = userId,
    user_name = userName,
    registered_mobile = registeredMobile,
    whatsapp_number = whatsappNumber,
    country_code = countryCode,
    request_status = requestStatus,
    verified_connection_status = verifiedConnectionStatus,
    admin_note = adminNote,
    created_at = AppTimestamp.fromMillis(createdMillis),
    updated_at = AppTimestamp.fromMillis(updatedMillis)
)
