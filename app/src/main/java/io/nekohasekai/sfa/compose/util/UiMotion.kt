package io.nekohasekai.sfa.compose.util

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically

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
    fun <T> standardSpring(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium,
    )

    /** Gentle bouncy spring for reorderable list item placement. */
    fun <T> reorderSpring(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow,
    )

    /** Generic tween from a UiMotion duration token. */
    fun <T> tween(durationMillis: Int): TweenSpec<T> =
        androidx.compose.animation.core.tween(durationMillis)

    fun <T> normalTween(): TweenSpec<T> = tween(DURATION_NORMAL)

    fun <T> quickTween(): TweenSpec<T> = tween(DURATION_QUICK)

    val fadeEnter: EnterTransition = fadeIn(tween(DURATION_FADE_IN))
    val fadeExit: ExitTransition = fadeOut(tween(DURATION_FADE_OUT))
    val expandEnter: EnterTransition = fadeIn(tween(DURATION_FADE_IN)) + expandVertically(tween(DURATION_NORMAL))
    val shrinkExit: ExitTransition = fadeOut(tween(DURATION_FADE_OUT)) + shrinkVertically(tween(DURATION_NORMAL))
    val barSlideIn: EnterTransition = slideInVertically(tween(DURATION_NORMAL)) { it } + fadeIn(tween(DURATION_FADE_IN))
    val barSlideOut: ExitTransition = slideOutVertically(tween(DURATION_NORMAL)) { it } + fadeOut(tween(DURATION_FADE_OUT))
    val fabScaleIn: EnterTransition = scaleIn(tween(DURATION_QUICK)) + fadeIn(tween(DURATION_FADE_IN))
    val fabScaleOut: ExitTransition = scaleOut(tween(DURATION_QUICK)) + fadeOut(tween(DURATION_FADE_OUT))
}
