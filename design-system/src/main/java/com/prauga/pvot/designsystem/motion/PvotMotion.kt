// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.motion

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.prauga.pvot.designsystem.theme.SettleEasing

/** Shared motion defaults. Every value is overridable at the call site. */
public object PvotMotion {

    // Every Pvot spring is critically damped: things glide and rest, they never overshoot or
    // wobble.
    private const val PressStiffness: Float = 700f

    /** Expo-out: arrives fast, eases to rest. */
    public val Settle: Easing = SettleEasing

    /** Length of a single item's reveal. */
    public const val RevealDurationMillis: Int = PvotDurations.Long

    /** Delay added per item in a staggered reveal. */
    public const val StaggerStepMillis: Int = 20

    /** Past this many items the delay stops growing, so long lists never wait. */
    public const val MaxStaggeredItems: Int = 3

    /** How far an item rises while it reveals. */
    public val RevealRise: Dp = 12.dp

    /** Scale of an element while it is pressed. */
    public const val PressedScale: Float = 0.97f

    /** Quick and critically damped, so a press lands at once and settles without a wobble. */
    public val PressSpring: SpringSpec<Float> = pressSpring()

    /** [PressSpring] for animations of other types. */
    public fun <T> pressSpring(): SpringSpec<T> =
        spring(dampingRatio = 1f, stiffness = PressStiffness)

    /**
     * A lively state change, such as a value snapping back: quick but critically damped, so it
     * arrives without overshooting.
     */
    public fun <T> bounceSpring(): SpringSpec<T> =
        spring(dampingRatio = 1f, stiffness = Spring.StiffnessMediumLow)

    /**
     * How long a touch rests on a control before the control owns it rather than the list it is in:
     * a quick swipe that starts on the control still scrolls, a press held this long, or a drag
     * already under way along it, keeps the touch.
     */
    public const val TouchHoldMillis: Long = 150

    /** A selection sliding to the item picked: firm, and settles without a bounce. */
    public fun <T> slideSpring(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 1024f)

    /** A selection following the finger: stiffer than [slideSpring], so it keeps up. */
    public fun <T> followSpring(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 2500f)

    /** A thumb or selection lifting into a lens while held, and settling back when let go. */
    public fun <T> liftSpring(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 676f)

    /**
     * Critically damped and quick: something that should catch up with the finger at once, such as
     * the nav bar's pill jumping under a finger that starts a scrub. Never overshoots.
     */
    public fun <T> quickSpring(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 700f)

    /**
     * Critically damped and calm: a selection gliding to rest on its target, such as the nav bar's
     * pill moving to a tapped tab. Never overshoots, so nothing wobbles in the bar.
     */
    public fun <T> restSpring(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 320f)

    /**
     * Critically damped and slow: a shape easing into another, such as the nav bar easing into its
     * compact form while the content scrolls. Interruptible mid-way, never overshoots.
     */
    public fun <T> glideSpring(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 170f)
}
