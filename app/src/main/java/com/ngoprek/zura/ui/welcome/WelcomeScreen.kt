package com.ngoprek.zura.ui.welcome

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.ngoprek.zura.data.ExploreFeed
import com.ngoprek.zura.data.Welcome
import com.ngoprek.zura.data.settings.AppSettings

/**
 * ZURA V4 replaces the multi-step onboarding wizard (language, artists, appearance,
 * and YouTube Music sign-in) with a single compact Liquid Glass welcome overlay.
 */
@Composable
fun WelcomeScreen(
    onDone: () -> Unit,
    @Suppress("UNUSED_PARAMETER") loadPopular: (suspend () -> List<ExploreFeed.Artist>)? = null,
    @Suppress("UNUSED_PARAMETER") loadSimilar: suspend (String) -> List<ExploreFeed.Artist> = ArtistChain::load,
) {
    val ui by AppSettings.ui.collectAsState()
    ZuraWelcomeOverlay(
        onDismiss = {
            Welcome.finish()
            onDone()
        },
        reduceMotion = ui.reduceAnimation,
    )
}
