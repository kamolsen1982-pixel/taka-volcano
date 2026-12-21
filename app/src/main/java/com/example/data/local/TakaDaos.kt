package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE userId = :uid LIMIT 1")
    fun observeUser(uid: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE userId = :uid LIMIT 1")
    suspend fun getUserById(uid: String): UserEntity?

    @Query("SELECT * FROM users WHERE mobileKey = :mobileKey LIMIT 1")
    suspend fun getUserByMobileKey(mobileKey: String): UserEntity?

    @Query("SELECT * FROM users WHERE referralCode = :code LIMIT 1")
    suspend fun getUserByReferralCode(code: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY createdMillis DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'admin'")
    suspend fun countAdmins(): Int

    @Query("SELECT COUNT(*) FROM users WHERE role = 'admin'")
    fun observeAdminCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET fullName = :fullName, updatedMillis = :now WHERE userId = :uid")
    suspend fun updateFullName(uid: String, fullName: String, now: Long)

    @Query("UPDATE users SET lastSeenMillis = :now, updatedMillis = :now WHERE userId = :uid")
    suspend fun touchLastSeen(uid: String, now: Long)

    @Query("UPDATE users SET status = :status, updatedMillis = :now WHERE userId = :uid")
    suspend fun updateStatus(uid: String, status: String, now: Long)

    @Query("UPDATE users SET whatsappCountryCode = :code, whatsappNumber = :number, whatsappStatus = :status, updatedMillis = :now WHERE userId = :uid")
    suspend fun updateWhatsApp(uid: String, code: String, number: String, status: String, now: Long)

    @Query("UPDATE users SET whatsappStatus = :status, updatedMillis = :now WHERE userId = :uid")
    suspend fun updateWhatsAppStatus(uid: String, status: String, now: Long)

    @Query("UPDATE users SET firstWithdrawalPaid = 1, updatedMillis = :now WHERE userId = :uid")
    suspend fun markFirstWithdrawalPaid(uid: String, now: Long)
}

@Dao
interface CredentialDao {
    @Query("SELECT * FROM user_credentials WHERE userId = :uid LIMIT 1")
    fun observeCredential(uid: String): Flow<UserCredentialEntity?>

    @Query("SELECT * FROM user_credentials WHERE userId = :uid LIMIT 1")
    suspend fun getCredential(uid: String): UserCredentialEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCredential(credential: UserCredentialEntity)
}

@Dao
interface WalletDao {
    @Query("SELECT * FROM wallets WHERE userId = :uid LIMIT 1")
    fun observeWallet(uid: String): Flow<WalletEntity?>

    @Query("SELECT * FROM wallets WHERE userId = :uid LIMIT 1")
    suspend fun getWallet(uid: String): WalletEntity?

    @Query("SELECT * FROM wallets")
    fun observeAllWallets(): Flow<List<WalletEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWallet(wallet: WalletEntity)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE userId = :uid ORDER BY createdMillis DESC")
    fun observeUserTransactions(uid: String): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: TransactionEntity)
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE active = 1 ORDER BY createdMillis DESC")
    fun observeActiveTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks ORDER BY createdMillis DESC")
    fun observeAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: String): TaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: String)
}

@Dao
interface TaskSubmissionDao {
    @Query("SELECT * FROM task_submissions WHERE userId = :uid ORDER BY createdMillis DESC")
    fun observeUserSubmissions(uid: String): Flow<List<TaskSubmissionEntity>>

    @Query("SELECT * FROM task_submissions ORDER BY createdMillis DESC")
    fun observeAllSubmissions(): Flow<List<TaskSubmissionEntity>>

    @Query("SELECT * FROM task_submissions WHERE id = :id LIMIT 1")
    suspend fun getSubmission(id: String): TaskSubmissionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubmission(submission: TaskSubmissionEntity)
}

@Dao
interface SmsRecordDao {
    @Query("SELECT * FROM sms_records WHERE userId = :uid ORDER BY createdMillis DESC")
    fun observeUserSmsRecords(uid: String): Flow<List<SmsRecordEntity>>

    @Query("SELECT * FROM sms_records ORDER BY createdMillis DESC")
    fun observeAllSmsRecords(): Flow<List<SmsRecordEntity>>

    @Query("SELECT * FROM sms_records WHERE id = :id LIMIT 1")
    suspend fun getSmsRecord(id: String): SmsRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSmsRecord(record: SmsRecordEntity)
}

@Dao
interface ReferralDao {
    @Query("SELECT * FROM referrals WHERE referrerId = :uid ORDER BY createdMillis DESC")
    fun observeMyReferrals(uid: String): Flow<List<ReferralEntity>>

    @Query("SELECT * FROM referrals ORDER BY createdMillis DESC")
    fun observeAllReferrals(): Flow<List<ReferralEntity>>

    @Query("SELECT * FROM referrals WHERE referredUid = :referredUid LIMIT 1")
    suspend fun getReferral(referredUid: String): ReferralEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReferral(referral: ReferralEntity)

    @Query("SELECT * FROM referral_rewards WHERE referrerId = :uid ORDER BY createdMillis DESC")
    fun observeMyRewards(uid: String): Flow<List<ReferralRewardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReward(reward: ReferralRewardEntity)
}

@Dao
interface WithdrawalDao {
    @Query("SELECT * FROM withdrawals WHERE userId = :uid ORDER BY createdMillis DESC")
    fun observeUserWithdrawals(uid: String): Flow<List<WithdrawalEntity>>

    @Query("SELECT * FROM withdrawals ORDER BY createdMillis DESC")
    fun observeAllWithdrawals(): Flow<List<WithdrawalEntity>>

    @Query("SELECT * FROM withdrawals WHERE id = :id LIMIT 1")
    suspend fun getWithdrawal(id: String): WithdrawalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWithdrawal(withdrawal: WithdrawalEntity)
}

@Dao
interface AnnouncementDao {
    @Query("SELECT * FROM announcements WHERE active = 1 ORDER BY updatedMillis DESC")
    fun observeActiveAnnouncements(): Flow<List<AnnouncementEntity>>

    @Query("SELECT * FROM announcements ORDER BY updatedMillis DESC")
    fun observeAllAnnouncements(): Flow<List<AnnouncementEntity>>

    @Query("SELECT * FROM announcements WHERE id = :id LIMIT 1")
    suspend fun getAnnouncement(id: String): AnnouncementEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAnnouncement(announcement: AnnouncementEntity)

    @Query("UPDATE announcements SET active = :active, updatedMillis = :now WHERE id = :id")
    suspend fun toggleActive(id: String, active: Boolean, now: Long)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications WHERE userId = :uid ORDER BY createdMillis DESC")
    fun observeUserNotifications(uid: String): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET read = 1 WHERE id = :id")
    suspend fun markRead(id: String)

    @Query("UPDATE notifications SET read = 1 WHERE id IN (:ids)")
    suspend fun markAllRead(ids: List<String>)
}

@Dao
interface AdminLogDao {
    @Query("SELECT * FROM admin_logs ORDER BY createdMillis DESC")
    fun observeLogs(): Flow<List<AdminLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AdminLogEntity)
}

@Dao
interface AppConfigDao {
    @Query("SELECT * FROM app_config WHERE id = 'settings' LIMIT 1")
    fun observeConfig(): Flow<AppConfigEntity?>

    @Query("SELECT * FROM app_config WHERE id = 'settings' LIMIT 1")
    suspend fun getConfig(): AppConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConfig(config: AppConfigEntity)
}

@Dao
interface WhatsAppRequestDao {
    @Query("SELECT * FROM whatsapp_connection_requests WHERE userId = :uid ORDER BY createdMillis DESC")
    fun observeUserRequests(uid: String): Flow<List<WhatsAppRequestEntity>>

    @Query("SELECT * FROM whatsapp_connection_requests ORDER BY createdMillis DESC")
    fun observeAllRequests(): Flow<List<WhatsAppRequestEntity>>

    @Query("SELECT * FROM whatsapp_connection_requests WHERE requestId = :id LIMIT 1")
    suspend fun getRequest(id: String): WhatsAppRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRequest(request: WhatsAppRequestEntity)
}
