package id.catat.hutang.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateRectAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import id.catat.hutang.ui.i18n.AppStrings
import id.catat.hutang.ui.i18n.LocalAppStrings
import id.catat.hutang.ui.theme.LedgerColors
import id.catat.hutang.ui.theme.LocalLedgerColors
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.math.roundToInt

enum class TourAnchor {
    HOME_ADD_BUTTON,
    HOME_HERO_BREAKDOWN,
    TAB_LEDGER,
    LEDGER_VIEW_TOGGLE,
    TAB_SETTINGS
}

enum class TourTargetTab {
    HOME,
    LEDGER,
    SETTINGS
}

enum class TourStep(
    val targetTab: TourTargetTab,
    val anchor: TourAnchor,
    val allowsSpotlightTapToAdvance: Boolean = false
) {
    HOME_ADD(TourTargetTab.HOME, TourAnchor.HOME_ADD_BUTTON, allowsSpotlightTapToAdvance = false),
    HOME_BREAKDOWN(TourTargetTab.HOME, TourAnchor.HOME_HERO_BREAKDOWN, allowsSpotlightTapToAdvance = false),
    OPEN_LEDGER_TAB(TourTargetTab.HOME, TourAnchor.TAB_LEDGER, allowsSpotlightTapToAdvance = true),
    LEDGER_PER_PERSON(TourTargetTab.LEDGER, TourAnchor.LEDGER_VIEW_TOGGLE, allowsSpotlightTapToAdvance = false),
    OPEN_SETTINGS_TAB(TourTargetTab.SETTINGS, TourAnchor.TAB_SETTINGS, allowsSpotlightTapToAdvance = false)
}

@Stable
class TourAnchorRegistry {
    private val anchors = mutableStateMapOf<TourAnchor, Rect>()

    fun update(anchor: TourAnchor, boundsInRoot: Rect) {
        if (boundsInRoot.width > 0f && boundsInRoot.height > 0f) {
            anchors[anchor] = boundsInRoot
        }
    }

    fun remove(anchor: TourAnchor) {
        anchors.remove(anchor)
    }

    fun boundsOf(anchor: TourAnchor): Rect? = anchors[anchor]
}

val LocalTourAnchorRegistry = staticCompositionLocalOf<TourAnchorRegistry?> { null }

fun Modifier.tourAnchor(anchor: TourAnchor): Modifier = composed {
    val registry = LocalTourAnchorRegistry.current
    if (registry == null) {
        this
    } else {
        DisposableEffect(registry, anchor) {
            onDispose { registry.remove(anchor) }
        }
        this.onGloballyPositioned { coords ->
            registry.update(anchor, coords.boundsInRoot())
        }
    }
}

data class AppTourState(
    val active: Boolean = false,
    val stepIndex: Int = 0,
    val fromSettingsReplay: Boolean = false
) {
    val totalSteps: Int get() = TourStep.entries.size

    val currentStep: TourStep
        get() = TourStep.entries[stepIndex.coerceIn(0, totalSteps - 1)]

    val isFirstStep: Boolean get() = stepIndex <= 0

    val isLastStep: Boolean get() = stepIndex >= totalSteps - 1

    fun next(): AppTourState = if (isLastStep) {
        copy(active = false, stepIndex = 0)
    } else {
        copy(stepIndex = stepIndex + 1)
    }

    fun previous(): AppTourState = if (isFirstStep) {
        this
    } else {
        copy(stepIndex = stepIndex - 1)
    }
}

internal const val TOUR_SCRIM_ALPHA = 0.62f

internal fun tourSpotlightPaddingDp(anchor: TourAnchor): Pair<Float, Float> = when (anchor) {
    // Bottom nav items already touch screen edges; inset symmetrically so ring never clips and stays icon-centered
    TourAnchor.TAB_LEDGER, TourAnchor.TAB_SETTINGS -> -6f to -6f
    else -> 6f to 6f
}

internal fun tourSpotlightCornerRadiusDp(anchor: TourAnchor): Float = when (anchor) {
    TourAnchor.HOME_ADD_BUTTON -> 18f // Quick-add 12dp + 6dp spotlight padding = concentric
    TourAnchor.HOME_HERO_BREAKDOWN -> 14f // 8dp + 6dp padding
    TourAnchor.TAB_LEDGER, TourAnchor.TAB_SETTINGS -> 14f
    TourAnchor.LEDGER_VIEW_TOGGLE -> 16f // 10dp + 6dp padding
}

internal fun tourSpotlightOuterRingColor(colors: LedgerColors, isDark: Boolean): Color =
    if (isDark) colors.primary else colors.onPrimary

internal fun tourSpotlightInnerRingColor(colors: LedgerColors, isDark: Boolean): Color? =
    if (isDark) null else colors.primary

internal fun tourTooltipSurfaceColor(colors: LedgerColors): Color = colors.dialogSurface

internal fun tourTooltipBorderColor(colors: LedgerColors, isDark: Boolean): Color =
    if (isDark) colors.inputBorder else colors.cardBorder

internal data class TourTooltipPlacement(
    val bubbleX: Float,
    val bubbleY: Float,
    val bubbleWidthPx: Float,
    val maxBubbleHeightPx: Float,
    val placeAbove: Boolean,
    val arrowCenterXInBubblePx: Float
)

internal fun computeTourTooltipPlacement(
    screenWidthPx: Float,
    screenHeightPx: Float,
    safeLeftPx: Float,
    safeTopPx: Float,
    safeRightPx: Float,
    safeBottomPx: Float,
    marginPx: Float,
    gapPx: Float,
    maxBubbleWidthPx: Float,
    arrowWidthPx: Float,
    cornerRadiusPx: Float,
    estimatedHeightPx: Float,
    spotlightRect: Rect?
): TourTooltipPlacement {
    val leftBound = safeLeftPx + marginPx
    val rightBound = (screenWidthPx - safeRightPx - marginPx).coerceAtLeast(leftBound + 180f)
    val topBound = safeTopPx + marginPx
    val bottomBound = (screenHeightPx - safeBottomPx - marginPx).coerceAtLeast(topBound + 140f)
    val usableWidth = (rightBound - leftBound).coerceAtLeast(180f)
    val usableHeight = (bottomBound - topBound).coerceAtLeast(140f)

    val bubbleWidthPx = minOf(maxBubbleWidthPx, usableWidth).coerceAtLeast(180f)

    if (spotlightRect == null) {
        val maxHeight = usableHeight
        val usedHeight = estimatedHeightPx.coerceAtMost(maxHeight)
        return TourTooltipPlacement(
            bubbleX = leftBound + (usableWidth - bubbleWidthPx) / 2f,
            bubbleY = topBound + (usableHeight - usedHeight) / 2f,
            bubbleWidthPx = bubbleWidthPx,
            maxBubbleHeightPx = maxHeight,
            placeAbove = false,
            arrowCenterXInBubblePx = bubbleWidthPx / 2f
        )
    }

    val spaceAbove = (spotlightRect.top - gapPx - topBound).coerceAtLeast(0f)
    val spaceBelow = (bottomBound - (spotlightRect.bottom + gapPx)).coerceAtLeast(0f)
    val placeAbove = spaceAbove >= spaceBelow

    val maxHeight = (if (placeAbove) spaceAbove else spaceBelow)
        .coerceAtLeast(minOf(156f, usableHeight))
        .coerceAtMost(usableHeight)
    val clampedHeight = estimatedHeightPx.coerceAtMost(maxHeight)

    val bubbleX = (spotlightRect.center.x - bubbleWidthPx / 2f)
        .coerceIn(leftBound, (rightBound - bubbleWidthPx).coerceAtLeast(leftBound))

    val bubbleY = if (placeAbove) {
        (spotlightRect.top - gapPx - clampedHeight).coerceIn(topBound, (bottomBound - clampedHeight).coerceAtLeast(topBound))
    } else {
        (spotlightRect.bottom + gapPx).coerceIn(topBound, (bottomBound - clampedHeight).coerceAtLeast(topBound))
    }

    val minArrowCenter = cornerRadiusPx + arrowWidthPx / 2f + 4f
    val maxArrowCenter = (bubbleWidthPx - cornerRadiusPx - arrowWidthPx / 2f - 4f).coerceAtLeast(minArrowCenter)
    val arrowCenterX = (spotlightRect.center.x - bubbleX).coerceIn(minArrowCenter, maxArrowCenter)

    return TourTooltipPlacement(
        bubbleX = bubbleX,
        bubbleY = bubbleY,
        bubbleWidthPx = bubbleWidthPx,
        maxBubbleHeightPx = maxHeight,
        placeAbove = placeAbove,
        arrowCenterXInBubblePx = arrowCenterX
    )
}

private fun tooltipBubbleShape(
    cornerRadiusPx: Float,
    arrowWidthPx: Float,
    arrowHeightPx: Float,
    arrowCenterX: Float,
    arrowAtTop: Boolean
): Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val r = cornerRadiusPx.coerceIn(0f, minOf(w, (h - arrowHeightPx).coerceAtLeast(0f)) / 2f)
    val halfArrow = arrowWidthPx / 2f
    val ax = arrowCenterX.coerceIn(r + halfArrow, (w - r - halfArrow).coerceAtLeast(r + halfArrow))

    if (arrowAtTop) {
        val bodyTop = arrowHeightPx
        moveTo(r, bodyTop)
        lineTo(ax - halfArrow, bodyTop)
        lineTo(ax, 0f)
        lineTo(ax + halfArrow, bodyTop)
        lineTo(w - r, bodyTop)
        arcTo(Rect(w - 2f * r, bodyTop, w, bodyTop + 2f * r), -90f, 90f, false)
        lineTo(w, h - r)
        arcTo(Rect(w - 2f * r, h - 2f * r, w, h), 0f, 90f, false)
        lineTo(r, h)
        arcTo(Rect(0f, h - 2f * r, 2f * r, h), 90f, 90f, false)
        lineTo(0f, bodyTop + r)
        arcTo(Rect(0f, bodyTop, 2f * r, bodyTop + 2f * r), 180f, 90f, false)
        close()
    } else {
        val bodyBottom = (h - arrowHeightPx).coerceAtLeast(2f * r)
        moveTo(r, 0f)
        lineTo(w - r, 0f)
        arcTo(Rect(w - 2f * r, 0f, w, 2f * r), -90f, 90f, false)
        lineTo(w, bodyBottom - r)
        arcTo(Rect(w - 2f * r, bodyBottom - 2f * r, w, bodyBottom), 0f, 90f, false)
        lineTo(ax + halfArrow, bodyBottom)
        lineTo(ax, h)
        lineTo(ax - halfArrow, bodyBottom)
        lineTo(r, bodyBottom)
        arcTo(Rect(0f, bodyBottom - 2f * r, 2f * r, bodyBottom), 90f, 90f, false)
        lineTo(0f, r)
        arcTo(Rect(0f, 0f, 2f * r, 2f * r), 180f, 90f, false)
        close()
    }
}

private data class TourCoachCopy(
    val title: String,
    val body: String
)

private fun TourStep.resolveCopy(strings: AppStrings): TourCoachCopy = when (this) {
    TourStep.HOME_ADD -> TourCoachCopy(
        title = strings.tourStep1Title,
        body = strings.tourStep1Body
    )
    TourStep.HOME_BREAKDOWN -> TourCoachCopy(
        title = strings.tourStep2Title,
        body = strings.tourStep2Body
    )
    TourStep.OPEN_LEDGER_TAB -> TourCoachCopy(
        title = strings.tourStep3Title,
        body = strings.tourStep3Body
    )
    TourStep.LEDGER_PER_PERSON -> TourCoachCopy(
        title = strings.tourStep4Title,
        body = strings.tourStep4Body
    )
    TourStep.OPEN_SETTINGS_TAB -> TourCoachCopy(
        title = strings.tourStep5Title,
        body = strings.tourStep5Body
    )
}

@Composable
internal fun AppTourOverlay(
    state: AppTourState,
    registry: TourAnchorRegistry,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = state.active) {
        onSkip()
    }

    val colors = LocalLedgerColors.current
    val strings = LocalAppStrings.current
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val reducedMotion = rememberReducedMotion()
    val isDark = colors.canvas.red < 0.2f

    val safeInsets = WindowInsets.safeDrawing
    val safeLeftPx = safeInsets.getLeft(density, layoutDirection).toFloat()
    val safeTopPx = safeInsets.getTop(density).toFloat()
    val safeRightPx = safeInsets.getRight(density, layoutDirection).toFloat()
    val safeBottomPx = safeInsets.getBottom(density).toFloat()

    var overlayOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var tooltipHeightPx by remember { mutableStateOf(0) }

    val rawTarget = registry.boundsOf(state.currentStep.anchor)
    var allowCenteredFallback by remember(state.currentStep) { mutableStateOf(false) }

    LaunchedEffect(state.currentStep, rawTarget != null) {
        if (rawTarget != null) {
            allowCenteredFallback = false
        } else {
            delay(220)
            allowCenteredFallback = true
        }
    }

    val (padXDp, padYDp) = tourSpotlightPaddingDp(state.currentStep.anchor)
    val padXPx = with(density) { padXDp.dp.toPx() }
    val padYPx = with(density) { padYDp.dp.toPx() }
    val edgeInsetPx = with(density) { 6.dp.toPx() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .semantics { isTraversalGroup = true }
            .onGloballyPositioned { coords ->
                overlayOriginInRoot = coords.positionInRoot()
            }
    ) {
        val screenWidthPx = constraints.maxWidth.toFloat()
        val screenHeightPx = constraints.maxHeight.toFloat()

        val targetSpotlightRect = rawTarget?.let { r ->
            val rawLeft = r.left - overlayOriginInRoot.x - padXPx
            val rawTop = r.top - overlayOriginInRoot.y - padYPx
            val rawRight = r.right - overlayOriginInRoot.x + padXPx
            val rawBottom = r.bottom - overlayOriginInRoot.y + padYPx
            val clampedLeft = rawLeft.coerceIn(edgeInsetPx, (screenWidthPx - edgeInsetPx).coerceAtLeast(edgeInsetPx))
            val clampedTop = rawTop.coerceIn(edgeInsetPx, (screenHeightPx - edgeInsetPx).coerceAtLeast(edgeInsetPx))
            val clampedRight = rawRight.coerceIn(clampedLeft + 2f, (screenWidthPx - edgeInsetPx).coerceAtLeast(clampedLeft + 2f))
            val clampedBottom = rawBottom.coerceIn(clampedTop + 2f, (screenHeightPx - edgeInsetPx).coerceAtLeast(clampedTop + 2f))
            Rect(clampedLeft, clampedTop, clampedRight, clampedBottom)
        }

        val animatedSpotlightRect by animateRectAsState(
            targetValue = targetSpotlightRect ?: Rect.Zero,
            animationSpec = tween(durationMillis = if (reducedMotion) 0 else 180),
            label = "tour_spotlight_rect"
        )
        val drawSpotlightRect = if (targetSpotlightRect != null) animatedSpotlightRect else null

        val cornerPx = with(density) { tourSpotlightCornerRadiusDp(state.currentStep.anchor).dp.toPx() }
        val outerRingStrokePx = with(density) { 2.5.dp.toPx() }
        val innerRingStrokePx = with(density) { 1.5.dp.toPx() }
        val outerRingColor = tourSpotlightOuterRingColor(colors, isDark)
        val innerRingColor = tourSpotlightInnerRingColor(colors, isDark)
        val tapSlopPx = with(density) { 18.dp.toPx() }

        // Dimmed backdrop with concentric spotlight cutout and Warm Ledger Paper high-contrast ring
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(
                    state.stepIndex,
                    targetSpotlightRect,
                    state.currentStep.allowsSpotlightTapToAdvance
                ) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        val startPos = down.position
                        var movedTooFar = false
                        var upPos: Offset? = null
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            val isUp = change.changedToUp()
                            change.consume()
                            if (hypot(change.position.x - startPos.x, change.position.y - startPos.y) > tapSlopPx) {
                                movedTooFar = true
                            }
                            if (isUp) {
                                upPos = change.position
                                break
                            }
                            if (!change.pressed) break
                        }
                        if (
                            !movedTooFar &&
                            upPos != null &&
                            state.currentStep.allowsSpotlightTapToAdvance &&
                            targetSpotlightRect != null &&
                            targetSpotlightRect.contains(upPos)
                        ) {
                            onNext()
                        }
                    }
                }
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            drawRect(color = Color.Black.copy(alpha = TOUR_SCRIM_ALPHA))
            if (drawSpotlightRect != null && drawSpotlightRect.width > 1f && drawSpotlightRect.height > 1f) {
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = drawSpotlightRect.topLeft,
                    size = drawSpotlightRect.size,
                    cornerRadius = CornerRadius(cornerPx, cornerPx),
                    blendMode = BlendMode.Clear
                )
                drawRoundRect(
                    color = outerRingColor,
                    topLeft = drawSpotlightRect.topLeft,
                    size = drawSpotlightRect.size,
                    cornerRadius = CornerRadius(cornerPx, cornerPx),
                    style = Stroke(width = outerRingStrokePx)
                )
                if (innerRingColor != null) {
                    val inset = outerRingStrokePx * 0.7f
                    val innerWidth = (drawSpotlightRect.width - inset * 2f).coerceAtLeast(1f)
                    val innerHeight = (drawSpotlightRect.height - inset * 2f).coerceAtLeast(1f)
                    val innerCorner = (cornerPx - inset).coerceAtLeast(2f)
                    drawRoundRect(
                        color = innerRingColor,
                        topLeft = Offset(drawSpotlightRect.left + inset, drawSpotlightRect.top + inset),
                        size = Size(innerWidth, innerHeight),
                        cornerRadius = CornerRadius(innerCorner, innerCorner),
                        style = Stroke(width = innerRingStrokePx)
                    )
                }
            }
        }

        val showTooltip = targetSpotlightRect != null || allowCenteredFallback
        if (showTooltip) {
            val marginPx = with(density) { 16.dp.toPx() }
            val gapPx = with(density) { 10.dp.toPx() }
            val maxBubbleWidthPx = with(density) { 320.dp.toPx() }
            val arrowWidthDp = 16.dp
            val arrowHeightDp = 9.dp
            val arrowWidthPx = with(density) { arrowWidthDp.toPx() }
            val arrowHeightPx = with(density) { arrowHeightDp.toPx() }
            val bubbleCornerPx = with(density) { 14.dp.toPx() }
            val estimatedHeightPx = if (tooltipHeightPx > 0) {
                tooltipHeightPx.toFloat()
            } else {
                with(density) { 184.dp.toPx() }
            }

            val placement = computeTourTooltipPlacement(
                screenWidthPx = screenWidthPx,
                screenHeightPx = screenHeightPx,
                safeLeftPx = safeLeftPx,
                safeTopPx = safeTopPx,
                safeRightPx = safeRightPx,
                safeBottomPx = safeBottomPx,
                marginPx = marginPx,
                gapPx = gapPx,
                maxBubbleWidthPx = maxBubbleWidthPx,
                arrowWidthPx = arrowWidthPx,
                cornerRadiusPx = bubbleCornerPx,
                estimatedHeightPx = estimatedHeightPx,
                spotlightRect = targetSpotlightRect
            )

            val bubbleWidthDp = with(density) { placement.bubbleWidthPx.toDp() }
            val maxBubbleHeightDp = with(density) { placement.maxBubbleHeightPx.toDp() }
            val surfaceColor = tourTooltipSurfaceColor(colors)
            val borderColor = tourTooltipBorderColor(colors, isDark)
            val bubbleShape: Shape = if (targetSpotlightRect != null) {
                tooltipBubbleShape(
                    cornerRadiusPx = bubbleCornerPx,
                    arrowWidthPx = arrowWidthPx,
                    arrowHeightPx = arrowHeightPx,
                    arrowCenterX = placement.arrowCenterXInBubblePx,
                    arrowAtTop = !placement.placeAbove
                )
            } else {
                RoundedCornerShape(14.dp)
            }

            val topContentPad = if (targetSpotlightRect != null && !placement.placeAbove) arrowHeightDp else 0.dp
            val bottomContentPad = if (targetSpotlightRect != null && placement.placeAbove) arrowHeightDp else 0.dp

            Surface(
                modifier = Modifier
                    .offset { IntOffset(placement.bubbleX.roundToInt(), placement.bubbleY.roundToInt()) }
                    .width(bubbleWidthDp)
                    .heightIn(max = maxBubbleHeightDp)
                    .onGloballyPositioned { coords ->
                        tooltipHeightPx = coords.size.height
                    },
                shape = bubbleShape,
                color = surfaceColor,
                border = BorderStroke(1.dp, borderColor),
                shadowElevation = 0.dp
            ) {
                AnimatedContent(
                    targetState = state.currentStep,
                    transitionSpec = {
                        val ms = if (reducedMotion) 0 else 160
                        fadeIn(tween(ms)) togetherWith fadeOut(tween(ms))
                    },
                    label = "compact_tour_step"
                ) { step ->
                    val copy = step.resolveCopy(strings)
                    val stepNumber = state.stepIndex + 1
                    val stepAccessibleText = strings.tourStepCounter(stepNumber, state.totalSteps)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = topContentPad, bottom = bottomContentPad)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .semantics { liveRegion = LiveRegionMode.Polite },
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Stable 48dp header row prevents vertical layout jump on the final step
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.semantics(mergeDescendants = true) {
                                    contentDescription = stepAccessibleText
                                }
                            ) {
                                Text(
                                    text = "$stepNumber/${state.totalSteps}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = colors.primary
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val inactiveSegmentColor = if (isDark) {
                                        colors.inputBorder.copy(alpha = 0.55f)
                                    } else {
                                        colors.progressTrack
                                    }
                                    repeat(state.totalSteps) { index ->
                                        Box(
                                            modifier = Modifier
                                                .width(if (index == state.stepIndex) 16.dp else 8.dp)
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(
                                                    if (index <= state.stepIndex) colors.primary
                                                    else inactiveSegmentColor
                                                )
                                        )
                                    }
                                }
                            }
                            if (!state.isLastStep) {
                                TextButton(
                                    onClick = onSkip,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        text = strings.tourSkip,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.textSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Text(
                            text = copy.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary,
                            modifier = Modifier.semantics { heading() }
                        )

                        Text(
                            text = copy.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )

                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!state.isFirstStep) {
                                TextButton(
                                    onClick = onPrevious,
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        text = strings.tourPrevious,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Button(
                                onClick = onNext,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primary,
                                    contentColor = colors.onPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = if (state.isLastStep) strings.tourFinish else strings.tourNext,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
