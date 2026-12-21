package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Announcement
import com.example.data.AppConfig
import com.example.data.AppNotification
import com.example.data.EarningTask
import com.example.data.ReferralRecord
import com.example.data.ReferralReward
import com.example.data.SmsRecord
import com.example.data.TakaRepository
import com.example.data.TaskSubmission
import com.example.data.TransactionRecord
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.Wallet
import com.example.data.WhatsAppConnectionRequest
import com.example.data.WhatsAppPrivateCode
import com.example.data.WithdrawalRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

sealed interface AppFeedback {
    data class Success(val message: String) : AppFeedback
    data class Error(val message: String) : AppFeedback
}

class TakaViewModel(
    private val repository: TakaRepository,
    val currentUserId: String,
    initialIsAdmin: Boolean = false
) : ViewModel() {

    private val stopTimeout = 5000L

    private val _feedback = MutableSharedFlow<AppFeedback>()
    val feedback: SharedFlow<AppFeedback> = _feedback.asSharedFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _isAdmin = MutableStateFlow(initialIsAdmin)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _justRegisteredWithWelcome = MutableStateFlow(false)
    val justRegisteredWithWelcome: StateFlow<Boolean> = _justRegisteredWithWelcome.asStateFlow()

    private val _isLoadingProfile = MutableStateFlow(true)
    private val _profileLoadError = MutableStateFlow<String?>(null)

    val profileState: StateFlow<UiState<UserProfile?>> =
        kotlinx.coroutines.flow.combine(
            repository.observeUserProfile(currentUserId),
            _isLoadingProfile,
            _profileLoadError
        ) { profile, loading, err ->
            when {
                profile != null -> UiState.Success(profile)
                err != null -> UiState.Error(err)
                loading -> UiState.Loading
                else -> UiState.Success(null)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(stopTimeout), UiState.Loading)

    val walletState: StateFlow<UiState<Wallet?>> =
        repository.observeWallet(currentUserId).toUiState()

    val appConfig: StateFlow<AppConfig> =
        repository.observeAppConfig()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(stopTimeout), AppConfig())

    val announcements: StateFlow<List<Announcement>> =
        repository.observeActiveAnnouncements(currentUserId).toSafeList()

    val activeTasks: StateFlow<UiState<List<EarningTask>>> =
        repository.observeActiveTasks(currentUserId).toUiState()

    val submissions: StateFlow<UiState<List<TaskSubmission>>> =
        repository.observeUserSubmissions(currentUserId).toUiState()

    val smsRecords: StateFlow<UiState<List<SmsRecord>>> =
        repository.observeUserSmsRecords(currentUserId).toUiState()

    val transactions: StateFlow<UiState<List<TransactionRecord>>> =
        repository.observeUserTransactions(currentUserId).toUiState()

    val withdrawals: StateFlow<UiState<List<WithdrawalRequest>>> =
        repository.observeUserWithdrawals(currentUserId).toUiState()

    val referrals: StateFlow<UiState<List<ReferralRecord>>> =
        repository.observeMyReferrals(currentUserId).toUiState()

    val referralRewards: StateFlow<List<ReferralReward>> =
        repository.observeMyReferralRewards(currentUserId).toSafeList()

    val todayEarnings: StateFlow<Double> =
        transactions
            .map { state ->
                val list = (state as? UiState.Success)?.data ?: return@map 0.0
                val now = Calendar.getInstance()
                val todayYear = now.get(Calendar.YEAR)
                val todayDay = now.get(Calendar.DAY_OF_YEAR)
                val cal = Calendar.getInstance()
                list.filter { tx ->
                    if (tx.status != "completed" || tx.type == "withdrawal") return@filter false
                    val date = tx.createdAt?.toDate() ?: return@filter false
                    cal.time = date
                    cal.get(Calendar.YEAR) == todayYear && cal.get(Calendar.DAY_OF_YEAR) == todayDay
                }.sumOf { it.amount }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(stopTimeout), 0.0)

    val notifications: StateFlow<UiState<List<AppNotification>>> =
        repository.observeNotifications(currentUserId).toUiState()

    val hasAppPassword: StateFlow<Boolean> =
        repository.observeHasAppPassword(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(stopTimeout), false)

    private val _appSessionUnlocked = MutableStateFlow(true)
    val appSessionUnlocked: StateFlow<Boolean> = _appSessionUnlocked.asStateFlow()

    val whatsAppRequests: StateFlow<List<WhatsAppConnectionRequest>> =
        repository.observeMyWhatsAppRequests(currentUserId).toSafeList()

    val activePrivateCode: StateFlow<WhatsAppPrivateCode?> =
        whatsAppRequests
            .map { list ->
                val match = list.firstOrNull { req ->
                    req.request_status in listOf("code_available", "waiting_for_connection", "pending_approval", "request_submitted", "active") &&
                        com.example.util.WhatsAppCodeCodec.decode(req.admin_note).first.isNotBlank()
                }
                match?.let { req ->
                    val code = com.example.util.WhatsAppCodeCodec.decode(req.admin_note).first
                    WhatsAppPrivateCode(
                        id = req.request_id,
                        pairing_code = code,
                        source = "Admin Panel",
                        expires_at = req.updated_at
                    )
                }
            }
            .distinctUntilChanged()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(stopTimeout), null)

    init {
        refreshDashboard()
    }

    fun refreshDashboard(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent && _isLoadingProfile.value) {
                _profileLoadError.value = null
            }
            val res = repository.refreshDashboard()
            _isLoadingProfile.value = false
            res.onSuccess { profile ->
                _profileLoadError.value = null
                _isAdmin.value = profile.role == "admin"
            }.onFailure { err ->
                if (!silent) {
                    _profileLoadError.value = err.message ?: "Unable to connect to server."
                }
            }
        }
    }

    fun refreshAdminStatus() {
        viewModelScope.launch {
            _isAdmin.value = repository.checkIsAdmin(currentUserId)
        }
    }

    fun refreshLastSeen() {
        refreshDashboard(silent = true)
    }

    fun logout(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.logout()
            onDone()
        }
    }

    fun clearWelcomeFlag() {
        _justRegisteredWithWelcome.value = false
    }

    fun registerUser(
        fullName: String,
        mobileNumber: String,
        referralCode: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.registerUser(fullName, mobileNumber, referralCode, password)
            _isBusy.value = false
            result.onSuccess {
                _appSessionUnlocked.value = true
                _justRegisteredWithWelcome.value = true
                _feedback.emit(
                    AppFeedback.Success("Welcome to TAKA volcano! ৳${appConfig.value.welcomeBonus.toInt()} Welcome Bonus credited.")
                )
                onSuccess()
            }.onFailure { err ->
                _feedback.emit(AppFeedback.Error(err.message ?: "Registration failed."))
            }
        }
    }

    fun lockAppSession() {
        _appSessionUnlocked.value = false
    }

    fun unlockAppSession() {
        _appSessionUnlocked.value = true
    }

    fun verifyAppLogin(mobileNumber: String, password: String, profile: UserProfile) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.verifyAppLogin(mobileNumber, password, profile)
            _isBusy.value = false
            res.onSuccess {
                _appSessionUnlocked.value = true
                _feedback.emit(AppFeedback.Success("Welcome back, ${profile.fullName}!"))
            }.onFailure {
                _feedback.emit(AppFeedback.Error(it.message ?: "Login failed."))
            }
        }
    }

    fun changeAppPassword(currentPassword: String, newPassword: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.changeAppPassword(currentPassword, newPassword)
            _isBusy.value = false
            res.onSuccess {
                _appSessionUnlocked.value = true
                _feedback.emit(AppFeedback.Success("Password updated securely."))
                onSuccess()
            }.onFailure {
                _feedback.emit(AppFeedback.Error(it.message ?: "Could not update password."))
            }
        }
    }

    fun updateFullName(fullName: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateProfileName(fullName)
            _isBusy.value = false
            res.onSuccess {
                _feedback.emit(AppFeedback.Success("Profile updated."))
            }.onFailure {
                _feedback.emit(AppFeedback.Error(it.message ?: "Could not update profile."))
            }
        }
    }

    fun createWhatsAppRequest(profile: UserProfile, countryCode: String, number: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createWhatsAppRequest(profile, countryCode, number)
            _isBusy.value = false
            res.onSuccess { reqId ->
                _feedback.emit(
                    AppFeedback.Success("Request ${reqId.take(8)} submitted and visible in Admin Panel. Official pairing code appears privately when available.")
                )
            }.onFailure {
                _feedback.emit(AppFeedback.Error(it.message ?: "Could not submit WhatsApp request."))
            }
        }
    }

    fun disconnectWhatsApp() {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.disconnectWhatsApp()
            _isBusy.value = false
            res.onSuccess {
                _feedback.emit(AppFeedback.Success("WhatsApp session reset to disconnected."))
            }.onFailure {
                _feedback.emit(AppFeedback.Error(it.message ?: "Disconnect failed."))
            }
        }
    }

    fun submitTask(task: EarningTask, userName: String, details: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitTask(task, userName, details)
            _isBusy.value = false
            res.onSuccess { id ->
                _feedback.emit(AppFeedback.Success("Task submitted! Awaiting delivery verification and admin approval."))
                onDone(id)
            }.onFailure {
                _feedback.emit(AppFeedback.Error(it.message ?: "Submission failed."))
            }
        }
    }

    fun submitSmsRecord(
        userName: String,
        campaignName: String,
        recipientCount: Int,
        deliveredCount: Int,
        providerMessageId: String,
        consentConfirmed: Boolean,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val rate = appConfig.value.smsRewardRate
            val res = repository.submitSmsRecord(
                userName = userName,
                campaignName = campaignName,
                recipientCount = recipientCount,
                deliveredCount = deliveredCount,
                providerMessageId = providerMessageId,
                ratePerSms = rate,
                consentConfirmed = consentConfirmed
            )
            _isBusy.value = false
            res.onSuccess {
                _feedback.emit(AppFeedback.Success("SMS delivery log submitted for verification (৳${rate.toInt()}/verified SMS)."))
                onDone()
            }.onFailure {
                _feedback.emit(AppFeedback.Error(it.message ?: "Failed to submit SMS log."))
            }
        }
    }

    fun submitWithdrawal(
        userName: String,
        method: String,
        accountNumber: String,
        amount: Double,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            val wallet = (walletState.value as? UiState.Success)?.data
            val balance = wallet?.mainBalance ?: 0.0
            val minWithdraw = appConfig.value.minWithdrawal
            _isBusy.value = true
            val res = repository.requestWithdrawal(
                userName = userName,
                method = method,
                accountNumber = accountNumber,
                amount = amount,
                minWithdrawal = minWithdraw,
                availableBalance = balance
            )
            _isBusy.value = false
            res.onSuccess {
                _feedback.emit(AppFeedback.Success("Withdrawal request submitted! Awaiting admin review."))
                onDone()
            }.onFailure {
                _feedback.emit(AppFeedback.Error(it.message ?: "Withdrawal request failed."))
            }
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun markAllNotificationsRead(list: List<AppNotification>) {
        val unreadIds = list.filter { !it.read }.map { it.id }.filter { it.isNotBlank() }
        if (unreadIds.isEmpty()) return
        viewModelScope.launch {
            repository.markAllNotificationsRead(unreadIds)
                .onSuccess { _feedback.emit(AppFeedback.Success("All notifications marked as read.")) }
        }
    }

    private fun <T> Flow<T>.toUiState(): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(UiState.Error(error.message ?: "Unable to load data. Please try again."))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(stopTimeout), UiState.Loading)

    private fun <T> Flow<List<T>>.toSafeList(): StateFlow<List<T>> =
        this.catch { error ->
            if (error is CancellationException) throw error
            emit(emptyList())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(stopTimeout), emptyList())
}
