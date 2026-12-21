package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminLog
import com.example.data.AdminRepository
import com.example.data.Announcement
import com.example.data.AppConfig
import com.example.data.EarningTask
import com.example.data.ReferralRecord
import com.example.data.SmsRecord
import com.example.data.TaskSubmission
import com.example.data.UserProfile
import com.example.data.Wallet
import com.example.data.WhatsAppConnectionRequest
import com.example.data.WithdrawalRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val adminRepo: AdminRepository
) : ViewModel() {

    private val stopTimeout = 5000L

    private val _feedback = MutableSharedFlow<AppFeedback>()
    val feedback: SharedFlow<AppFeedback> = _feedback.asSharedFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val users: StateFlow<List<UserProfile>> = adminRepo.observeAllUsers().safeList()
    val wallets: StateFlow<List<Wallet>> = adminRepo.observeAllWallets().safeList()
    val tasks: StateFlow<List<EarningTask>> = adminRepo.observeAllTasks().safeList()
    val submissions: StateFlow<List<TaskSubmission>> = adminRepo.observeAllSubmissions().safeList()
    val smsRecords: StateFlow<List<SmsRecord>> = adminRepo.observeAllSmsRecords().safeList()
    val withdrawals: StateFlow<List<WithdrawalRequest>> = adminRepo.observeAllWithdrawals().safeList()
    val referrals: StateFlow<List<ReferralRecord>> = adminRepo.observeAllReferrals().safeList()
    val announcements: StateFlow<List<Announcement>> = adminRepo.observeAllAnnouncements().safeList()
    val whatsAppRequests: StateFlow<List<WhatsAppConnectionRequest>> = adminRepo.observeWhatsAppRequests().safeList()
    val logs: StateFlow<List<AdminLog>> = adminRepo.observeAdminLogs().safeList()

    fun refreshOverview(silent: Boolean = false) {
        viewModelScope.launch {
            val res = adminRepo.refreshOverview()
            if (!silent) {
                res.onFailure { _feedback.emit(AppFeedback.Error(it.message ?: "Failed to refresh admin data.")) }
            }
        }
    }

    fun setUserStatus(uid: String, status: String) = launchOp("User updated to $status.") {
        adminRepo.setUserStatus(uid, status)
    }

    fun resetUserPassword(uid: String, newPassword: String) = launchOp("User password updated.") {
        adminRepo.resetUserPassword(uid, newPassword)
    }

    fun createTask(title: String, desc: String, category: String, reward: Double, instructions: String) =
        launchOp("Task created.") { adminRepo.createTask(title, desc, category, reward, instructions) }

    fun updateTask(id: String, title: String, desc: String, category: String, reward: Double, instructions: String, active: Boolean) =
        launchOp("Task updated.") { adminRepo.updateTask(id, title, desc, category, reward, instructions, active) }

    fun deleteTask(id: String) = launchOp("Task deleted.") { adminRepo.deleteTask(id) }

    fun reviewSubmission(sub: TaskSubmission, status: String, reward: Double, note: String) =
        launchOp("Submission marked $status.") { adminRepo.reviewTaskSubmission(sub, status, reward, note) }

    fun reviewSms(record: SmsRecord, status: String, verifiedDelivered: Long, note: String) =
        launchOp("SMS record marked $status.") { adminRepo.reviewSmsRecord(record, status, verifiedDelivered, note) }

    fun processWithdrawal(wd: WithdrawalRequest, status: String, ref: String, note: String) =
        launchOp(
            if (status == "paid") "Withdrawal marked Paid. Eligible referral bonus checked & triggered."
            else "Withdrawal marked $status."
        ) { adminRepo.processWithdrawal(wd, status, ref, note) }

    fun saveAnnouncement(id: String?, title: String, message: String, active: Boolean) =
        launchOp("Announcement saved.") { adminRepo.saveAnnouncement(id, title, message, active) }

    fun toggleAnnouncement(id: String, active: Boolean) =
        launchOp(if (active) "Announcement turned ON." else "Announcement turned OFF.") {
            adminRepo.toggleAnnouncement(id, active)
        }

    fun sendUserNotification(targetUid: String, targetName: String, title: String, message: String) =
        launchOp("Notification sent to ${targetName.ifBlank { "user" }}. It will scroll across their app.") {
            adminRepo.sendUserNotification(targetUid, targetName, title, message)
        }

    fun updateAppConfig(config: AppConfig) =
        launchOp("Bonus & APK configuration saved.") { adminRepo.updateAppConfig(config) }

    fun updateWhatsAppRequest(req: WhatsAppConnectionRequest, status: String, note: String) =
        launchOp(
            if (status == "active") {
                "Accepted! ${req.user_name.ifBlank { "User" }}'s WhatsApp linking reward has been added to their balance."
            } else {
                "WhatsApp request updated to ${status.replace('_', ' ')}. User notified."
            }
        ) {
            adminRepo.updateWhatsAppRequestStatus(req, status, note)
        }

    fun sendWhatsAppPairingCode(req: WhatsAppConnectionRequest, pairingCode: String, note: String) =
        launchOp("Pairing code sent to ${req.user_name.ifBlank { "user" }}! It will appear on their WhatsApp screen immediately.") {
            adminRepo.sendWhatsAppPairingCode(req, pairingCode, note)
        }

    private fun launchOp(successMsg: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = block()
            _isBusy.value = false
            res.onSuccess { _feedback.emit(AppFeedback.Success(successMsg)) }
                .onFailure { _feedback.emit(AppFeedback.Error(it.message ?: "Admin action failed.")) }
        }
    }

    private fun <T> Flow<List<T>>.safeList(): StateFlow<List<T>> =
        this.catch { error ->
            if (error is CancellationException) throw error
            emit(emptyList())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(stopTimeout), emptyList())
}
