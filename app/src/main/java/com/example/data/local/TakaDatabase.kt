package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        UserCredentialEntity::class,
        WalletEntity::class,
        TransactionEntity::class,
        TaskEntity::class,
        TaskSubmissionEntity::class,
        SmsRecordEntity::class,
        ReferralEntity::class,
        ReferralRewardEntity::class,
        WithdrawalEntity::class,
        AnnouncementEntity::class,
        NotificationEntity::class,
        AdminLogEntity::class,
        AppConfigEntity::class,
        WhatsAppRequestEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TakaDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun credentialDao(): CredentialDao
    abstract fun walletDao(): WalletDao
    abstract fun transactionDao(): TransactionDao
    abstract fun taskDao(): TaskDao
    abstract fun taskSubmissionDao(): TaskSubmissionDao
    abstract fun smsRecordDao(): SmsRecordDao
    abstract fun referralDao(): ReferralDao
    abstract fun withdrawalDao(): WithdrawalDao
    abstract fun announcementDao(): AnnouncementDao
    abstract fun notificationDao(): NotificationDao
    abstract fun adminLogDao(): AdminLogDao
    abstract fun appConfigDao(): AppConfigDao
    abstract fun whatsAppRequestDao(): WhatsAppRequestDao

    companion object {
        @Volatile
        private var INSTANCE: TakaDatabase? = null

        fun getInstance(context: Context): TakaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TakaDatabase::class.java,
                    "taka_volcano_local.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
        }
    }
}
