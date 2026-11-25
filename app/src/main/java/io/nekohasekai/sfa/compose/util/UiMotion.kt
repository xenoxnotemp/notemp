package io.nekohasekai.sfa.compose.util

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/**
 * Single source of truth for UI motion across the app.
 *
 * Every Compose transition (navigation, lists, cards, sheets) must take its
 * duration from these tokens so all screens move consistently. Do not use
 * raw duration literals in UI code; add a token here instead.
 */
object UiMotion {
    /** Standard screen and element transition; the dominant app-wide duration. */
    const val DURATION_NORMAL = 300

    /** Bottom tab switch and back-stack pops (slightly faster than normal). */
    const val DURATION_TAB = 220

    /** Quick element transitions (chips, small controls, inline changes). */
    const val DURATION_QUICK = 200

    /** Incoming content fade when no slide applies. */
    const val DURATION_FADE_IN = 160

    /** Outgoing content fade when no slide applies. */
    const val DURATION_FADE_OUT = 120

    /** Consistent non-bouncy spring for size/position changes (expanding groups, cards). */
    fun <T> standardSpring(): androidx.compose.animation.core.SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium,
    )

    /** Generic tween from a UiMotion duration token. */
    fun <T> tween(durationMillis: Int): androidx.compose.animation.core.TweenSpec<T> =
        tween(durationMillis)
}
