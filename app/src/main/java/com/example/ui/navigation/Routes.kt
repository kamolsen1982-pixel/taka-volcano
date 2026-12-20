package com.example.ui.navigation

object Routes {
    // 4 Bottom Navigation Tabs (Home, Team, Withdraw, My Account)
    const val HOME = "home"
    const val REFERRAL = "referral"
    const val WITHDRAW = "withdraw"
    const val PROFILE = "profile"

    // Standalone Feature Pages
    const val TASKS = "tasks"
    const val WALLET = "wallet"
    const val REWARD_DETAILS = "reward_details"
    const val WHATSAPP_CONNECT = "whatsapp_connect"
    const val SMS_EARNING = "sms_earning"
    const val NOTIFICATIONS = "notifications"
    const val APP_DOWNLOAD = "app_download"
    const val TASK_DETAIL = "task_detail/{taskId}"
    const val SUBMISSION_DETAIL = "submission_detail/{submissionId}"
    const val ADMIN_PANEL = "admin_panel"

    fun taskDetail(taskId: String) = "task_detail/$taskId"
    fun submissionDetail(submissionId: String) = "submission_detail/$submissionId"

    val bottomTabs = setOf(HOME, REFERRAL, WITHDRAW, PROFILE)
}
