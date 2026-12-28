// SPDX-FileCopyrightText: 2026 The LineageOS Project
// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.effects

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.requireGraphicsContext
import androidx.compose.ui.node.traverseAncestors
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/**
 * How [pvotGlass] looks: a clear glass like a drop of water.
 *
 * Every size is for a glass whose shorter side is [referenceSize], and scales with the shorter side
 * of the glass it is drawn on, so the glass looks the same at any size.
 *
 * @param referenceSize The shorter side the other sizes are tuned for
 * @param band How far in from the edge the rim reaches: the bend, reflection and light
 * @param strength How far in the bend reads at the very edge: the rim shows what lies that far
 *   inside it, pulled out to the edge, as a drop of water does
 * @param aberration How far apart red and blue split at the edge
 * @param edgeBlur How much the rim is softened, strongest at the edge
 * @param blur How much what shows through is frosted, middle and rim alike
 * @param reflection How strongly the rim mirrors what lies just outside it, 0 to 1
 * @param mirrorScale How far out the mirror reaches, for its depth into the rim
 * @param glow How bright the rim's light is at the edge facing the light, 0 to 1
 * @param darkGlow How much of that light shows over what is dark, 0 to 1
 * @param vividSpread How much further than the bend vivid colors spread into the rim
 * @param vividMix How strongly that spread shows for a fully saturated color, 0 to 1
 * @param fillColor The glass's tint, drawn over what shows through
 * @param frost The blur, in dp, of a glass at the frosted end of [PvotGlassDefaults.style]; it does
 *   not scale with the glass's size
 * @param frostMix How far the blur is [frost] rather than [blur], 0 to 1
 * @param dome How far the middle magnifies what is under it, as the pull at the very edge: 0 for a
 *   flat pane whose middle shows the content as it is, more for a drop of water that swells it, as
 *   a lifted thumb does over its track
 * @param saturation How much more vivid what shows through is, 1 for as it is; glass makes the
 *   colors behind it richer
 */
@Immutable
public data class PvotGlassStyle(
    val referenceSize: Dp = 46.dp,
    val band: Dp = 12.dp,
    val strength: Dp = 21.dp,
    val aberration: Dp = 2.dp,
    val edgeBlur: Dp = 2.5.dp,
    val blur: Dp = 0.dp,
    val reflection: Float = 0f,
    val mirrorScale: Float = 1f,
    val glow: Float = 0.13f,
    val darkGlow: Float = 0.35f,
    val vividSpread: Dp = 11.dp,
    val vividMix: Float = 0f,
    val fillColor: Color = PvotGlassDefaults.FillColor,
    val frost: Dp = PvotGlassDefaults.FrostBlur,
    val frostMix: Float = 0f,
    val dome: Dp = 0.dp,
    val saturation: Float = PvotGlassDefaults.Saturation,
) {
    /** Whether the edge lens (the bend, split, reflection, light and dome) has anything to draw. */
    internal val lensActive: Boolean
        get() =
            strength.value > 0f ||
                aberration.value > 0f ||
                reflection > 0f ||
                glow > 0f ||
                vividMix > 0f ||
                dome.value > 0f
}

/**
 * How much liquid glass the app asks for, from 0 to 1, read by every glass in the tree.
 *
 * 1 is the full effect, 0 the cheapest: a frosted blur and a tint, with none of the edge bend, rim
 * or light, as a frosted header or bar would be. Provide it near the root and let the user set it;
 * see [PvotGlassDefaults.style].
 */
public val LocalPvotGlassIntensity: ProvidableCompositionLocal<Float> = staticCompositionLocalOf {
    1f
}

/** Defaults for [pvotGlass] and [pvotGlassRim]. */
public object PvotGlassDefaults {

    /** A corner radius that rounds the glass into a capsule, or a circle if it is square. */
    public val CapsuleRadius: Dp = Dp.Infinity

    /**
     * The glass's tint on a dark theme: a dark grey at a little over half strength, so the glass
     * has a body of its own and what bends at its rim stands out against it.
     */
    public val FillColor: Color = Color(0x9E282828)

    /**
     * The glass's tint on a light theme: white at a little over half strength, for the same body
     * over a light background.
     */
    public val LightThemeFillColor: Color = Color(0x99FFFFFF)

    /** How much more vivid what shows through the glass is, as iOS draws it. */
    public const val Saturation: Float = 1.5f

    /**
     * How much brighter the rim's light is on a light theme, where a faint light vanishes against
     * the background.
     */
    public const val LightThemeGlowGain: Float = 1.6f

    /** The glass's tint for the theme in scope: [LightThemeFillColor] on a light theme. */
    @Composable
    public fun themeFillColor(): Color =
        if (MaterialTheme.colorScheme.background.luminance() > 0.5f) LightThemeFillColor
        else FillColor

    /** The glass's default look. */
    public val Style: PvotGlassStyle = PvotGlassStyle()

    /** The blur of a fully frosted glass, the same at any size. */
    public val FrostBlur: Dp = 12.dp

    /** Below this intensity the edge lens is switched off altogether, which saves its cost. */
    public const val LensThreshold: Float = 0.15f

    /** Whether this device can blur what is behind the glass, Android 12 and up. */
    public val isBlurSupported: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    /**
     * Whether this device can draw the edge lens: Android 13 and up on a device that declares media
     * performance class 13 or higher. The lens shader roughly doubles the GPU time of a scrolling
     * screen on a mid-range GPU, which then misses a 90 Hz frame on most frames, so such devices
     * keep the frosted look.
     */
    public val isLensSupported: Boolean
        get() =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                Build.VERSION.MEDIA_PERFORMANCE_CLASS >= Build.VERSION_CODES.TIRAMISU

    /**
     * The most glass this device can draw: 1 ([GlassIntensity]) where it can blur (Android 12+),
     * and 0 elsewhere, where the glass is a flat, nearly opaque surface. Every glass reads its
     * intensity through this, so a setting above it is harmless.
     */
    public fun maxIntensity(): Float = if (isBlurSupported) GlassIntensity else SolidIntensity

    /** What an app should start with: [GlassIntensity] where the device can blur, else solid. */
    public fun defaultIntensity(): Float = maxIntensity()

    /**
     * The intensity at which glass is solid: an opaque surface, no blur and no lens, which costs
     * nothing to draw. The stop for a user who wants no transparency, and what [PvotGlassIntensity]
     * falls to under battery saver.
     */
    public const val SolidIntensity: Float = 0f

    /** The intensity of a light frost: a soft blur under a surface-colored tint. */
    public const val FrostedIntensity: Float = 0.1f

    /**
     * The intensity of full glass: a deep blur under a dark, smoky tint of the ground, with the
     * color behind lifted a little and a hairline rim, as the bars of the best Android apps draw
     * it. There is no refraction at the edge; the lens is kept for a thumb lifted under the finger.
     */
    public const val GlassIntensity: Float = 1f

    /**
     * The blur of [GlassIntensity]: soft enough that shapes behind the glass still read, as X draws
     * it.
     */
    public val GlassBlur: Dp = 16.dp

    /** How much of the ground's color tints the glass at [GlassIntensity]. */
    public const val GlassTintAlpha: Float = 0.55f

    /** How much more vivid the color behind the glass is at [GlassIntensity]. */
    public const val GlassSaturation: Float = 1.35f

    /** The look of [PvotGlassMaterial.Clear]: [Style], a faint haze and a light blur. */
    public val ClearStyle: PvotGlassStyle = Style

    /**
     * The look of a lens: a thumb or a selection lifted off its track while held. No blur, so what
     * is under it stays sharp, a dome that swells it, a firmer bend at the edge and a wider color
     * split, as a drop of water over the track.
     */
    public val LensStyle: PvotGlassStyle =
        Style.copy(
            band = 8.dp,
            dome = 5.dp,
            strength = 24.dp,
            aberration = 5.dp,
            glow = 0.3f,
            fillColor = Color(0x14FFFFFF),
        )

    /**
     * The look of a lens over labels, such as a tab bar's selection: a light bend at the edge with
     * a strong split, so what crosses the rim fringes into color, softened a little, and no dome.
     */
    public val LabelLensStyle: PvotGlassStyle =
        Style.copy(
            band = 8.dp,
            edgeBlur = 2.dp,
            strength = 9.dp,
            aberration = 4.dp,
            glow = 0.3f,
            fillColor = Color(0x14FFFFFF),
        )

    /**
     * [LensStyle] at [lift], from 0 (a thumb at rest: nothing but its face) to 1 (the lens fully
     * lifted), for a glass that grows into a lens while held.
     *
     * @param lift How far the thumb is lifted, 0 to 1
     * @param base The style of the fully lifted lens
     */
    public fun lensStyle(lift: Float, base: PvotGlassStyle = LensStyle): PvotGlassStyle {
        val l = lift.coerceIn(0f, 1f)
        return base.copy(
            strength = base.strength * l,
            aberration = base.aberration * l,
            dome = base.dome * l,
            reflection = base.reflection * l,
            glow = base.glow * l,
            vividMix = base.vividMix * l,
            fillColor = base.fillColor.copy(alpha = base.fillColor.alpha * l),
        )
    }

    /**
     * How much of the content color fills the lens a held control lifts into: a plain, lighter
     * capsule with a lit rim, never a refraction of what is under it.
     */
    public const val HeldLensAlpha: Float = 0.14f

    /** The look of [PvotGlassMaterial.Regular]: a blur behind the glass and a softer bend. */
    public val RegularStyle: PvotGlassStyle = Style.copy(blur = 10.dp, strength = 15.dp)

    /** The look of [PvotGlassMaterial.Thick]: the deepest blur, with the lens held back. */
    public val ThickStyle: PvotGlassStyle =
        Style.copy(blur = 18.dp, strength = 9.dp, aberration = 1.dp)

    /** The style of [material] at full intensity, before its tint is applied. */
    public fun styleOf(material: PvotGlassMaterial): PvotGlassStyle =
        when (material) {
            PvotGlassMaterial.Clear -> ClearStyle
            PvotGlassMaterial.Regular -> RegularStyle
            PvotGlassMaterial.Thick -> ThickStyle
        }

    /**
     * The tint of [material] at full intensity: the faint haze for [PvotGlassMaterial.Clear], and
     * [colorScheme]'s `surfaceVariant` at about half strength for [PvotGlassMaterial.Regular] or
     * nearly opaque for [PvotGlassMaterial.Thick], which is what keeps text on them readable.
     */
    public fun materialFill(material: PvotGlassMaterial, colorScheme: ColorScheme): Color =
        when (material) {
            PvotGlassMaterial.Clear -> FillColor
            PvotGlassMaterial.Regular -> colorScheme.surfaceVariant.copy(alpha = RegularFillAlpha)
            PvotGlassMaterial.Thick -> colorScheme.surfaceVariant.copy(alpha = ThickFillAlpha)
        }

    /**
     * [base] at [intensity] with the tint of [material]: [style] with the material's fill, so a
     * [PvotGlassMaterial.Regular] or [PvotGlassMaterial.Thick] glass keeps its surface color at any
     * intensity.
     *
     * @param intensity How much glass, 0 to 1
     * @param material How much the glass hides what is behind it
     * @param base The style at full intensity; the material's by default
     */
    @Composable
    public fun style(
        intensity: Float,
        material: PvotGlassMaterial,
        base: PvotGlassStyle = styleOf(material),
    ): PvotGlassStyle =
        style(intensity, base.copy(fillColor = materialFill(material, MaterialTheme.colorScheme)))

    /**
     * The full-intensity style of [material] with its tint, for a glass that applies the intensity
     * itself, such as `PvotGlassCard(style = PvotGlassDefaults.materialStyle(Regular))`.
     */
    @Composable
    public fun materialStyle(material: PvotGlassMaterial): PvotGlassStyle =
        styleOf(material).copy(fillColor = materialFill(material, MaterialTheme.colorScheme))

    private const val RegularFillAlpha: Float = 0.45f

    private const val ThickFillAlpha: Float = 0.78f

    /** The intensity in [LocalPvotGlassIntensity], held to what the device can draw. */
    @Composable
    public fun currentIntensity(): Float =
        LocalPvotGlassIntensity.current.coerceIn(0f, maxIntensity())

    /**
     * [base] at [intensity]: an opaque surface at [SolidIntensity], a light frost at
     * [FrostedIntensity], and the smoked glass of [GlassIntensity] at 1, with the stops between
     * blended.
     *
     * No step draws the edge lens: refraction across a whole bar or card reads as a gimmick. The
     * blur deepens from [FrostBlur] to [GlassBlur] and the tint turns from a surface-colored frost
     * into the ground's own color, so the glass darkens what passes under it rather than milking
     * it. A [base] with its own tint (a [PvotGlassMaterial.Regular] or [PvotGlassMaterial.Thick]
     * glass carrying text) keeps that tint, so its text stays readable. At [SolidIntensity] there
     * is no blur either: the glass is an opaque surface that costs nothing.
     *
     * @param intensity How much glass, 0 to 1
     * @param base The style at full intensity
     */
    @Composable
    public fun style(intensity: Float, base: PvotGlassStyle = Style): PvotGlassStyle {
        val i = intensity.coerceIn(0f, maxIntensity())
        val scheme = MaterialTheme.colorScheme
        val surface = scheme.surfaceVariant
        if (i <= SolidIntensity || !isBlurSupported) {
            return solidStyle(base, surface)
        }
        val frost = surface.copy(alpha = FrostFillAlpha)
        // How far from the frost to full glass, 0 at Frosted and 1 at Glass.
        val toGlass =
            ((i - FrostedIntensity) / (GlassIntensity - FrostedIntensity)).coerceIn(0f, 1f)
        val glassTint =
            if (base.fillColor == FillColor) scheme.background.copy(alpha = GlassTintAlpha)
            else base.fillColor
        val frostAt = (i / FrostedIntensity).coerceIn(0f, 1f)
        return solidStyle(base, surface)
            .copy(
                fillColor =
                    lerp(
                        lerp(surface.copy(alpha = NoBlurFillAlpha), frost, frostAt),
                        glassTint,
                        toGlass,
                    ),
                frost = FrostBlur + (GlassBlur - FrostBlur) * toGlass,
                frostMix = 1f,
                saturation = 1f + (GlassSaturation - 1f) * toGlass,
            )
    }

    /** [base] with no lens and no blur: an opaque surface of [surface]'s color. */
    private fun solidStyle(base: PvotGlassStyle, surface: Color): PvotGlassStyle =
        base.copy(
            strength = 0.dp,
            aberration = 0.dp,
            edgeBlur = 0.dp,
            vividSpread = 0.dp,
            reflection = 0f,
            glow = 0f,
            darkGlow = 0f,
            vividMix = 0f,
            dome = 0.dp,
            saturation = 1f,
            fillColor = surface.copy(alpha = NoBlurFillAlpha),
            frost = 0.dp,
            frostMix = 1f,
        )

    /**
     * A hairline edge for glass at [intensity], for the glass's [shape]. Without the rim's light
     * the glass would melt into a background of its own color; this line keeps it distinct, and it
     * fades out as the intensity rises and the rim takes over (on a light theme it stays faintly).
     * Put it before [pvotGlass] in the modifier chain so it draws over the glass.
     *
     * @param intensity How much glass, 0 to 1
     * @param shape The glass's shape
     */
    @Composable
    public fun Modifier.edge(
        intensity: Float,
        shape: androidx.compose.ui.graphics.Shape,
    ): Modifier {
        // On a light theme the rim's white light vanishes against a white background, so the line
        // never fully fades there.
        val light = MaterialTheme.colorScheme.background.luminance() > 0.5f
        val strength = maxOf(1f - intensity.coerceIn(0f, 1f), if (light) LightThemeEdge else 0f)
        if (strength <= 0f) return this
        return border(
            width = EdgeWidth,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = strength),
            shape = shape,
        )
    }

    private val EdgeWidth: Dp = 1.dp

    private const val LightThemeEdge: Float = 0.6f

    private const val FrostFillAlpha: Float = 0.7f

    private const val NoBlurFillAlpha: Float = 1f

    /** Width of the rim of light round the glass. */
    public val RimWidth: Dp = 1.dp

    /** How much the rim of light is blurred, 0 for a crisp line. */
    public val RimSoftness: Dp = 0.dp

    /** The glass's tint while it is pressed: brighter, as if lit from inside. */
    public val PressedFillColor: Color = Color(0x26FFFFFF)

    /** How much a glass control swells while it is pressed. */
    public const val PressedScale: Float = 1.04f

    /** How much a glass control's longer side grows while pressed, see [pvotGlassPress]. */
    public val PressGrow: Dp = 15.dp

    /** How much a pressed glass control stretches toward a drag. */
    public val PressStretch: Dp = 6.dp

    /** How far a pressed glass control follows a drag before it holds back. */
    public val PressFollow: Dp = 8.dp

    /** The light at the point of touch on a pressed glass control. */
    public val PressHighlightColor: Color = Color(0x12FFFFFF)

    /** How far the light at the point of touch reaches. */
    public val HighlightRadius: Dp = 120.dp

    /** How long the light at the point of touch takes to fade once the finger lifts. */
    public const val HighlightFadeMillis: Int = 220

    /** How a glass control swells under the finger: firm, settles quickly. */
    public val PressSpring: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 515f)

    /**
     * How a glass control eases back when let go: critically damped, so it settles without
     * overshooting.
     */
    public val ReleaseSpring: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 320f)
}

/**
 * Draws this element's background as glass over [backdrop]: what lies behind shows through, a
 * little more vivid and frosted if the style says so, and a soft rim along the edge pulls what lies
 * just inside it out to the edge, as a drop of water does, with a slight red and blue split and a
 * soft light in place of a border. With a [PvotGlassStyle.dome] the middle swells what is under it
 * too.
 *
 * The rim needs Android 13, the frost Android 12; before them the glass is its tint alone. Only
 * what is drawn in [backdrop] shows through, not other windows or the wallpaper.
 *
 * @param backdrop The content behind the glass, marked with [pvotGlassBackdrop], or null to draw
 *   only the tint and the rim's light
 * @param cornerRadius The glass's corner radius, [PvotGlassDefaults.CapsuleRadius] for a capsule
 * @param style How the glass looks
 */
public fun Modifier.pvotGlass(
    backdrop: PvotGlassBackdrop?,
    cornerRadius: Dp = PvotGlassDefaults.CapsuleRadius,
    style: PvotGlassStyle = PvotGlassDefaults.Style,
): Modifier = this then GlassElement(backdrop, cornerRadius, style)

private data class GlassElement(
    val backdrop: PvotGlassBackdrop?,
    val cornerRadius: Dp,
    val style: PvotGlassStyle,
) : ModifierNodeElement<GlassNode>() {

    override fun create(): GlassNode = GlassNode(backdrop, cornerRadius, style)

    override fun update(node: GlassNode) {
        node.update(backdrop, cornerRadius, style)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "pvotGlass"
        properties["backdrop"] = backdrop
        properties["cornerRadius"] = cornerRadius
        properties["style"] = style
    }
}

private class GlassNode(
    var backdrop: PvotGlassBackdrop?,
    var cornerRadius: Dp,
    var style: PvotGlassStyle,
) : Modifier.Node(), DrawModifierNode, GlobalPositionAwareModifierNode {

    private var frost: GraphicsLayer? = null
    private var lens: GraphicsLayer? = null
    private var clip: GraphicsLayer? = null
    private var lensShader: RuntimeShader? = null
    private var positionInRoot = Offset.Unspecified
    private var insideBackdrop = false
    private var lensKey: Any? = null
    private var margin = 0

    override fun onAttach() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val context = requireGraphicsContext()
            frost = context.createGraphicsLayer()
            clip = context.createGraphicsLayer().apply { clip = true }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                lens = context.createGraphicsLayer()
                lensShader = RuntimeShader(LENS_SHADER)
            }
        }
        attachBackdrop()
    }

    override fun onDetach() {
        detachBackdrop()
        val context = requireGraphicsContext()
        listOfNotNull(frost, lens, clip).forEach(context::releaseGraphicsLayer)
        frost = null
        lens = null
        clip = null
        lensShader = null
        lensKey = null
    }

    fun update(backdrop: PvotGlassBackdrop?, cornerRadius: Dp, style: PvotGlassStyle) {
        if (backdrop !== this.backdrop) {
            detachBackdrop()
            this.backdrop = backdrop
            attachBackdrop()
        }
        this.cornerRadius = cornerRadius
        this.style = style
        lensKey = null
        invalidateDraw()
    }

    private fun attachBackdrop() {
        val backdrop = backdrop ?: return
        backdrop.glasses += this
        insideBackdrop = false
        traverseAncestors(GlassBackdropNode.TraverseKey) { node ->
            if ((node as GlassBackdropNode).backdrop === backdrop) insideBackdrop = true
            !insideBackdrop
        }
    }

    private fun detachBackdrop() {
        backdrop?.glasses?.remove(this)
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        val position = coordinates.positionInRoot()
        if (position != positionInRoot) {
            positionInRoot = position
            invalidateDraw()
        }
    }

    override fun ContentDrawScope.draw() {
        if (size.width > 0f && size.height > 0f) {
            val radius = min(cornerRadius.toPx(), size.minDimension / 2f)
            drawBackdrop(radius)
            drawRoundRect(style.fillColor, cornerRadius = CornerRadius(radius))
        }
        drawContent()
    }

    private fun ContentDrawScope.drawBackdrop(radius: Float) {
        val frost = frost ?: return
        val clip = clip ?: return
        val lens = if (style.lensActive) lens else null
        val shader = lensShader
        val source = backdrop?.layer
        val sourcePosition = backdrop?.positionInRoot ?: Offset.Unspecified
        val hasSource =
            source != null &&
                !insideBackdrop &&
                sourcePosition.isSpecified &&
                positionInRoot.isSpecified
        if (!hasSource && (lens == null || shader == null)) return

        val width = size.width.toInt()
        val height = size.height.toInt()
        updateLens(width, height, radius)
        val copySize = IntSize(width + margin * 2, height + margin * 2)

        frost.record(copySize) {
            if (hasSource) {
                translate(
                    margin - (positionInRoot.x - sourcePosition.x),
                    margin - (positionInRoot.y - sourcePosition.y),
                ) {
                    drawLayer(source!!)
                }
            }
        }
        val top =
            if (lens != null && shader != null) {
                lens.record(copySize) { drawLayer(frost) }
                lens
            } else {
                frost
            }
        clip.setRoundRectOutline(Offset.Zero, size, radius)
        clip.record(IntSize(width, height)) {
            translate(-margin.toFloat(), -margin.toFloat()) { drawLayer(top) }
        }
        drawLayer(clip)
    }

    private fun ContentDrawScope.updateLens(width: Int, height: Int, radius: Float) {
        val key = Triple(width, height, radius) to density
        if (key == lensKey) return
        lensKey = key
        val scale = min(width, height) / style.referenceSize.toPx()
        val band = style.band.toPx() * scale
        val strength = style.strength.toPx() * scale
        val aberration = style.aberration.toPx() * scale
        val edgeBlur = style.edgeBlur.toPx() * scale
        val vividSpread = style.vividSpread.toPx() * scale
        val dome = style.dome.toPx() * scale
        val blur = lerp(style.blur.toPx() * scale, style.frost.toPx(), style.frostMix)
        margin =
            ceil(
                    max(
                        strength + aberration + edgeBlur * 2 + vividSpread,
                        band * style.mirrorScale,
                    ) + blur * 2,
                )
                .toInt() + 2
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            frost?.renderEffect = frostEffect(blur, style.saturation)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && style.lensActive) {
            setLensUniforms(
                radius,
                width,
                height,
                band,
                strength,
                aberration,
                edgeBlur,
                vividSpread,
                dome,
            )
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private fun frostEffect(blur: Float, saturation: Float): RenderEffect? {
        val blurred = if (blur > 0f) BlurEffect(blur, blur, TileMode.Clamp) else null
        if (saturation == 1f) return blurred
        val matrix = ColorMatrix().apply { setToSaturation(saturation) }
        val filter = android.graphics.ColorMatrixColorFilter(matrix.values)
        val saturated =
            if (blurred != null) {
                android.graphics.RenderEffect.createColorFilterEffect(
                    filter,
                    blurred.asAndroidRenderEffect(),
                )
            } else {
                android.graphics.RenderEffect.createColorFilterEffect(filter)
            }
        return saturated.asComposeRenderEffect()
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun setLensUniforms(
        radius: Float,
        width: Int,
        height: Int,
        band: Float,
        strength: Float,
        aberration: Float,
        edgeBlur: Float,
        vividSpread: Float,
        dome: Float,
    ) {
        val shader = lensShader ?: return
        shader.setFloatUniform("origin", margin.toFloat(), margin.toFloat())
        shader.setFloatUniform("size", width.toFloat(), height.toFloat())
        shader.setFloatUniform("radius", radius)
        shader.setFloatUniform("band", band)
        shader.setFloatUniform("strength", strength)
        shader.setFloatUniform("aberration", aberration)
        shader.setFloatUniform("edgeBlur", edgeBlur)
        shader.setFloatUniform("vividSpread", vividSpread)
        shader.setFloatUniform("reflection", style.reflection)
        shader.setFloatUniform("mirrorScale", style.mirrorScale)
        shader.setFloatUniform("glow", style.glow)
        shader.setFloatUniform("darkGlow", style.darkGlow)
        shader.setFloatUniform("vividMix", style.vividMix)
        shader.setFloatUniform("dome", dome)
        lens?.renderEffect =
            android.graphics.RenderEffect.createRuntimeShaderEffect(shader, "content")
                .asComposeRenderEffect()
    }
}

private const val LENS_SHADER =
    """
uniform shader content;
uniform float2 origin;
uniform float2 size;
uniform float radius;
uniform float band;
uniform float strength;
uniform float aberration;
uniform float edgeBlur;
uniform float reflection;
uniform float mirrorScale;
uniform float glow;
uniform float darkGlow;
uniform float vividSpread;
uniform float vividMix;
uniform float dome;

// Distance from p to the edge of a rounded rect of half-size b, corner r, centred
// at 0: negative inside.
float roundRect(float2 p, float2 b, float r) {
    float2 q = abs(p) - b + r;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

half4 split(float2 at, float2 apart) {
    half4 c = content.eval(at);
    half4 red = content.eval(at - apart);
    half4 blue = content.eval(at + apart);
    return half4(red.r, c.g, blue.b, max(c.a, max(red.a, blue.a)));
}

// How vivid a colour is: its saturation, by how opaque it is. 0 for grey or black, and
// fading out for very dark colours, whose saturation is only noise.
float vividness(half4 c) {
    float hi = max(c.r, max(c.g, c.b));
    float lo = min(c.r, min(c.g, c.b));
    return clamp((hi - lo) / max(hi, 0.25) * c.a, 0.0, 1.0);
}

float2 swell(float2 p, float2 halfSize) {
    if (dome <= 0.0) return float2(0.0);
    float2 q = p / max(halfSize, float2(1.0));
    float r = min(length(q), 1.0);
    return -q * (dome * r);
}

half4 main(float2 coord) {
    float2 halfSize = size * 0.5;
    float2 p = coord - origin - halfSize;
    if (roundRect(p, halfSize, radius) >= 0.0) {
        return content.eval(coord);
    }
    float2 domed = swell(p, halfSize);
    // The band is laid out against the same shape with its corners rounded at least
    // as much as the band is deep: against the glass's own corners, a band deeper
    // than they are round would meet itself at each inner corner in a sharp diagonal
    // (the nearest edge changing there from a side to the top or bottom). So its
    // lines, and the bend and the light that follow them, curve round the corners.
    // Between the glass's own corner and that rounder one, the band is at its edge.
    float bandRadius = max(radius, band);
    float d = min(roundRect(p, halfSize, bandRadius), 0.0);
    // 1 at the edge, 0 from band in.
    float t = clamp(1.0 + d / band, 0.0, 1.0);
    if (t <= 0.0) {
        return content.eval(coord + domed);
    }
    // The outward normal: the distance's gradient.
    float2 n = float2(
        roundRect(p + float2(1.0, 0.0), halfSize, bandRadius)
            - roundRect(p - float2(1.0, 0.0), halfSize, bandRadius),
        roundRect(p + float2(0.0, 1.0), halfSize, bandRadius)
            - roundRect(p - float2(0.0, 1.0), halfSize, bandRadius));
    n = n / max(length(n), 0.0001);
    float2 tangent = float2(-n.y, n.x);
    float ease = t * t;
    // The same, eased in and out (a smoothstep): what grows across the band does so
    // with no step, so the rim fades into the middle with no edge of its own.
    float ramp = t * t * (3.0 - 2.0 * t);
    float2 apart = n * (aberration * ease);

    // The bend.
    float2 at = coord + domed - n * (strength * ease);
    float soft = edgeBlur * ramp;
    half4 bent = split(at, apart) * 0.4
        + split(at + tangent * soft, apart) * 0.15
        + split(at - tangent * soft, apart) * 0.15
        + split(at + n * soft, apart) * 0.15
        + split(at - n * soft, apart) * 0.15;

    // The reflection: as far outside the edge as this point is inside it.
    float inside = -d;
    half4 mirrored = split(coord + n * (inside * (1.0 + mirrorScale)), apart);
    half4 c = mix(bent, mirrored, half(reflection * ramp));

    // Vivid colours spread further in: a wider ring round the bend, mixed in only
    // as much as it is saturated.
    float reach = vividSpread * ramp;
    float diag = reach * 0.7071;
    half4 around = (split(at + tangent * reach, apart)
        + split(at - tangent * reach, apart)
        + split(at + n * reach, apart)
        + split(at - n * reach, apart)
        + split(at + (n + tangent) * diag, apart)
        + split(at + (n - tangent) * diag, apart)
        + split(at - (n + tangent) * diag, apart)
        + split(at - (n - tangent) * diag, apart)) * 0.125;
    c = mix(c, around, half(clamp(vividMix * ramp * vividness(around), 0.0, 1.0)));

    // The rim's light, no line: brighter towards the edge and on the side facing the
    // light, laid over whatever shows there (also over the bare wallpaper).
    float facing = clamp(dot(n, float2(-0.7071, -0.7071)) * 0.5 + 0.5, 0.0, 1.0);
    // Over what is dark or bare only darkGlow of it, rising to all of it over what is
    // bright, where it shows no more than a haze would.
    float seen = max(c.r, max(c.g, c.b));
    float lift = mix(darkGlow, 1.0, smoothstep(0.0, 0.5, seen));
    half light = half(glow * lift * pow(t, 2.5) * (0.45 + 0.55 * facing));
    return half4(light) + c * (1.0 - light);
}
"""
