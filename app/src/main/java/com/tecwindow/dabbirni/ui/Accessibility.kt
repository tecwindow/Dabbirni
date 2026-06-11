package com.tecwindow.dabbirni.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import com.tecwindow.dabbirni.R
import com.tecwindow.dabbirni.spin.SpinController
import com.tecwindow.dabbirni.util.HapticManager

/**
 * Returns a function that posts a one-off TalkBack announcement. Used for the
 * "Spinning…" / "Result: …" callouts that have no on-screen focusable node,
 * mirroring `UIAccessibility.post(notification: .announcement)` on iOS.
 */
@Composable
fun rememberAnnouncer(): (String) -> Unit {
    val view = LocalView.current
    return remember(view) { 
        { message: String -> 
            @Suppress("DEPRECATION")
            view.announceForAccessibility(message) 
        } 
    }
} // <-- Added missing closing brace here

/** Builds a [SpinController] wired to haptics, TalkBack announcements, and localized copy. */
@Composable
fun rememberSpinController(): SpinController {
    val context = LocalContext.current
    val announce = rememberAnnouncer()
    val spinningMessage = stringResource(R.string.spinning)
    val resultTemplate = stringResource(R.string.result_announcement)
    return remember {
        SpinController(
            haptics = HapticManager(context),
            announce = announce,
            spinningMessage = spinningMessage,
            resultMessage = { name -> String.format(resultTemplate, name) }
        )
    }
}