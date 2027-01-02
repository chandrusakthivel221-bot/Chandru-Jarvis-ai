package com.chandru.jarvis.actions

import android.content.Context
import com.chandru.jarvis.ai.JarvisAction
import com.chandru.jarvis.core.PendingConfirmation
import com.chandru.jarvis.service.JarvisAccessibilityService

sealed class ActionOutcome {
    data class Completed(val message: String) : ActionOutcome()
    data class NeedsConfirmation(val confirmation: PendingConfirmation) : ActionOutcome()
    data class Failed(val reason: String) : ActionOutcome()
}

object ActionExecutor {

    fun execute(
        context: Context,
        action: JarvisAction,
        confirmed: Boolean = false
    ): ActionOutcome {
        return when (action) {
            is JarvisAction.None -> ActionOutcome.Completed("")

            is JarvisAction.OpenApp -> {
                val res = AppLauncher.openApp(context, action.appName)
                res.fold(
                    onSuccess = { ActionOutcome.Completed(it) },
                    onFailure = { ActionOutcome.Failed(it.message ?: "Failed to open app") }
                )
            }

            is JarvisAction.OpenSettings -> {
                if (!confirmed && isSensitiveSettings(action.section)) {
                    return ActionOutcome.NeedsConfirmation(
                        PendingConfirmation(
                            title = "Confirm Settings Change",
                            description = "Open ${action.section} settings?",
                            actionType = "OPEN_SETTINGS",
                            target = action.section
                        )
                    )
                }
                val res = SystemControl.openSettingsSection(context, action.section)
                res.fold(
                    onSuccess = { ActionOutcome.Completed(it) },
                    onFailure = { ActionOutcome.Failed(it.message ?: "Failed to open settings") }
                )
            }

            is JarvisAction.SetBrightness -> {
                val res = SystemControl.openSettingsSection(context, "display")
                res.fold(
                    onSuccess = {
                        ActionOutcome.Completed("Android 16 security-kaga Display Settings thiranthurukken; brightness ${action.percent}% adjust pannunga.")
                    },
                    onFailure = { ActionOutcome.Failed(it.message ?: "Brightness action failed") }
                )
            }

            is JarvisAction.ReadScreen -> {
                val text = JarvisAccessibilityService.instance?.extractCurrentScreenText().orEmpty()
                if (text.isBlank()) {
                    ActionOutcome.Failed("Accessibility Service off-la irukku. Settings-la enable pannunga.")
                } else {
                    ActionOutcome.Completed("Screen text read.")
                }
            }

            is JarvisAction.TakeScreenshot -> {
                ActionOutcome.Completed("OPPO-la Volume Down + Power button alladhu 3-finger swipe use panni screenshot edukkalam.")
            }
        }
    }

    private fun isSensitiveSettings(section: String): Boolean {
        val s = section.lowercase()
        return s.contains("accessibility") || s.contains("security") || s.contains("overlay")
    }
}
