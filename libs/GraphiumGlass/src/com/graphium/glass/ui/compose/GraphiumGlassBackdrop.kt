/*
 * Copyright (C) 2025-2026 AxionOS
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.graphium.glass

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewTreeObserver
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.geometry.isUnspecified
import androidx.compose.ui.geometry.takeOrElse
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.setFrom
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.LayoutAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.ObserverModifierNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.observeReads
import androidx.compose.ui.node.requireGraphicsContext
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalGraphicsContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.toIntSize
import androidx.compose.ui.unit.toSize
import com.graphium.glass.domain.interactor.GraphiumGlassBackdropInteractor
import com.graphium.glass.model.GraphiumGlassBackdropSettingsModel
import com.graphium.glass.model.GraphiumGlassBackdropSettingsSubscription
import com.graphium.glass.ui.view.GraphiumGlassViewBackdrop
import kotlin.math.roundToInt

@Composable
fun rememberGraphiumGlassBackdropState(
    positionStrategy: GraphiumGlassBackdropPositionStrategy = GraphiumGlassBackdropPositionStrategy.Auto,
): GraphiumGlassBackdropState = remember { GraphiumGlassBackdropState() }.apply {
    this.positionStrategy = positionStrategy
}

enum class GraphiumGlassBackdropPositionStrategy {
    Local,
    Screen,
    Auto,
}

@Stable
class GraphiumGlassBackdropState {
    var positionStrategy by mutableStateOf(GraphiumGlassBackdropPositionStrategy.Auto)
    internal var resolvedPositionStrategy by mutableStateOf(GraphiumGlassBackdropPositionStrategy.Local)
    internal val areas = mutableStateListOf<GraphiumGlassBackdropArea>()

    internal fun addArea(area: GraphiumGlassBackdropArea) {
        areas += area
    }

    internal fun removeArea(area: GraphiumGlassBackdropArea) {
        areas -= area
    }
}

@Immutable
data class GraphiumGlassBackdropStyle(
    val blurRadius: Dp = Dp.Unspecified,
    val tint: Color = Color.Unspecified,
    val fallbackColor: Color = Color.Unspecified,
    val cornerRadius: Dp = Dp.Unspecified,
    val rim: GraphiumGlassRim = GraphiumGlassRim.None,
)

object GraphiumGlassBackdropDefaults {
    val BlurRadius = GRAPHIUM_GLASS_BACKDROP_BLUR_RADIUS_DP.dp
    val Style = GraphiumGlassBackdropStyle()

    @Composable
    fun style(
        blurRadius: Dp = Dp.Unspecified,
        cornerRadius: Dp = Dp.Unspecified,
        rim: GraphiumGlassRim = GraphiumGlassRim.None,
    ): GraphiumGlassBackdropStyle {
        LocalConfiguration.current
        val context = LocalContext.current
        val density = LocalDensity.current
        val settings = rememberGraphiumGlassBackdropSettingsModel(context)
        val tint = Color(GraphiumGlassColors.tint(context))
        return GraphiumGlassBackdropStyle(
            blurRadius = if (blurRadius.isSpecified) blurRadius else with(density) {
                settings.blurRadiusPx.toDp()
            },
            cornerRadius = cornerRadius,
            rim = rim,
            tint = tint,
            fallbackColor = Color(GraphiumGlassColors.fallback(context)),
        )
    }

    @Composable
    fun surfaceStyle(
        blurRadius: Dp = Dp.Unspecified,
        cornerRadius: Dp = Dp.Unspecified,
        level: Int = 0,
        rim: GraphiumGlassRim = GraphiumGlassRim.None,
    ): GraphiumGlassBackdropStyle {
        LocalConfiguration.current
        val context = LocalContext.current
        val density = LocalDensity.current
        val settings = rememberGraphiumGlassBackdropSettingsModel(context)
        return GraphiumGlassBackdropStyle(
            blurRadius = if (blurRadius.isSpecified) blurRadius else with(density) {
                settings.blurRadiusPx.toDp()
            },
            cornerRadius = cornerRadius,
            rim = rim,
            tint = Color(GraphiumGlassColors.surfaceEffect(context, level)),
            fallbackColor = Color(GraphiumGlassColors.fallback(context)),
        )
    }
}

@Composable
fun GraphiumGlassBackdropSource(
    state: GraphiumGlassBackdropState,
    modifier: Modifier = Modifier,
    zIndex: Float = 0f,
    contentAlignment: Alignment = Alignment.TopStart,
    propagateMinConstraints: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier.graphiumGlassSource(state, zIndex),
        contentAlignment = contentAlignment,
        propagateMinConstraints = propagateMinConstraints,
        content = content,
    )
}

@Composable
fun GraphiumGlassBackdrop(
    state: GraphiumGlassBackdropState,
    modifier: Modifier = Modifier,
    style: GraphiumGlassBackdropStyle = GraphiumGlassBackdropDefaults.Style,
    zIndex: Float = 1f,
    contentAlignment: Alignment = Alignment.TopStart,
    propagateMinConstraints: Boolean = false,
    content: @Composable BoxScope.() -> Unit = {},
) {
    Box(
        modifier = modifier.graphiumGlass(state, style, zIndex),
        contentAlignment = contentAlignment,
        propagateMinConstraints = propagateMinConstraints,
        content = content,
    )
}

@Stable
fun Modifier.graphiumGlassSource(
    state: GraphiumGlassBackdropState,
    zIndex: Float = 0f,
): Modifier = this then GraphiumGlassBackdropSourceElement(state, zIndex)

@Stable
fun Modifier.graphiumGlass(
    state: GraphiumGlassBackdropState,
    style: GraphiumGlassBackdropStyle = GraphiumGlassBackdropDefaults.Style,
    zIndex: Float = 1f,
): Modifier = (this then GraphiumGlassBackdropElement(state, style, zIndex))
    .graphiumGlassBlurRimWithSettings(style.rim, cornerRadius = style.cornerRadius)

@Stable
fun Modifier.graphiumGlassBlurSurface(
    state: GraphiumGlassBackdropState,
    style: GraphiumGlassBackdropStyle,
    shape: Shape,
    zIndex: Float = 1f,
): Modifier = (clip(shape) then GraphiumGlassBackdropElement(state, style, zIndex))
    .graphiumGlassBlurRimWithSettings(style.rim, shape = shape, cornerRadius = style.cornerRadius)

internal class GraphiumGlassBackdropArea {
    var position by mutableStateOf(Offset.Unspecified)
    var size by mutableStateOf(Size.Unspecified)
    var zIndex by mutableStateOf(0f)
    var windowId: Any? by mutableStateOf(null)
    var contentLayer: GraphicsLayer? by mutableStateOf(null)
    var drawingContent = false
    val preDrawListeners = mutableStateSetOf<() -> Unit>()

    val bounds: Rect?
        get() = if (position.isSpecified && size.isSpecified) Rect(position, size) else null

    fun reset() {
        position = Offset.Unspecified
        size = Size.Unspecified
        windowId = null
        drawingContent = false
        notifyChanged()
    }

    fun notifyChanged() {
        preDrawListeners.forEach { it() }
    }
}

private data class GraphiumGlassBackdropSourceGeometry(
    val position: Offset = Offset.Unspecified,
    val size: Size = Size.Unspecified,
    val windowId: Any? = null,
)

private data class GraphiumGlassBackdropNodeGeometry(
    val position: Offset = Offset.Unspecified,
    val size: Size = Size.Unspecified,
    val rootBounds: Rect = Rect.Zero,
    val windowId: Any? = null,
)

private fun resolvePositionStrategy(
    configured: GraphiumGlassBackdropPositionStrategy,
    areas: List<GraphiumGlassBackdropArea>,
    windowId: Any?,
): GraphiumGlassBackdropPositionStrategy = when (configured) {
    GraphiumGlassBackdropPositionStrategy.Auto -> {
        if (areas.any { it.windowId != null && it.windowId != windowId }) {
            GraphiumGlassBackdropPositionStrategy.Screen
        } else {
            GraphiumGlassBackdropPositionStrategy.Local
        }
    }
    else -> configured
}

private fun LayoutCoordinates.boundsForGraphiumGlass(
    strategy: GraphiumGlassBackdropPositionStrategy,
): Rect? = when (strategy) {
    GraphiumGlassBackdropPositionStrategy.Local,
    GraphiumGlassBackdropPositionStrategy.Auto -> boundsInRoot()
    GraphiumGlassBackdropPositionStrategy.Screen -> try {
        val rootPosition = findRootCoordinates().positionOnScreen()
        if (rootPosition.isSpecified) boundsInRoot().translate(rootPosition) else null
    } catch (_: Exception) {
        null
    }
}

private data class GraphiumGlassBackdropSourceElement(
    val state: GraphiumGlassBackdropState,
    val zIndex: Float,
) : ModifierNodeElement<GraphiumGlassBackdropSourceNode>() {
    override fun create() = GraphiumGlassBackdropSourceNode(state, zIndex)

    override fun update(node: GraphiumGlassBackdropSourceNode) {
        node.update(state, zIndex)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "graphiumGlassSource"
        properties["zIndex"] = zIndex
    }
}

private class GraphiumGlassBackdropSourceNode(
    private var state: GraphiumGlassBackdropState,
    zIndex: Float,
) : Modifier.Node(),
    CompositionLocalConsumerModifierNode,
    DrawModifierNode,
    GlobalPositionAwareModifierNode,
    LayoutAwareModifierNode,
    ObserverModifierNode {

    private val area = GraphiumGlassBackdropArea().apply { this.zIndex = zIndex }
    private var lastCoordinates: LayoutCoordinates? = null
    private var hostView: View? = null
    private var observingPreDraw = false
    private var geometry = GraphiumGlassBackdropSourceGeometry()
    private var skipNextHostDirty = false
    private val preDrawListener = ViewTreeObserver.OnPreDrawListener {
        if (isAttached) {
            val viewDirty = hostView?.isDirty == true
            lastCoordinates?.let { updateCoordinates(it, state.resolvedPositionStrategy) }
            if (viewDirty) {
                if (skipNextHostDirty) {
                    skipNextHostDirty = false
                } else {
                    skipNextHostDirty = true
                    invalidateDraw()
                }
            } else {
                skipNextHostDirty = false
            }
        }
        true
    }

    override val shouldAutoInvalidate = false

    fun update(state: GraphiumGlassBackdropState, zIndex: Float) {
        if (this.state !== state) {
            val attachedToState = area in this.state.areas
            if (attachedToState) this.state.removeArea(area)
            this.state = state
            if (attachedToState) this.state.addArea(area)
            if (isAttached) onObservedReadsChanged()
        }
        if (area.zIndex != zIndex) {
            area.zIndex = zIndex
            area.notifyChanged()
            invalidateDraw()
        }
    }

    override fun onAttach() {
        state.addArea(area)
        updatePreDrawObserver()
        onObservedReadsChanged()
    }

    override fun onDetach() {
        removePreDrawObserver()
        skipNextHostDirty = false
        area.reset()
        releaseLayer()
        state.removeArea(area)
    }

    override fun onObservedReadsChanged() {
        observeReads {
            val strategy = state.resolvedPositionStrategy
            lastCoordinates?.let { updateCoordinates(it, strategy) }
        }
    }

    override fun onPlaced(coordinates: LayoutCoordinates) {
        updateCoordinates(coordinates)
    }

    override fun onRemeasured(size: IntSize) {
        val newSize = size.toSize()
        val nextGeometry = geometry.copy(size = newSize)
        if (geometry != nextGeometry) {
            geometry = nextGeometry
            area.size = newSize
            area.notifyChanged()
        }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        updateCoordinates(coordinates)
    }

    override fun ContentDrawScope.draw() {
        try {
            area.drawingContent = true
            if (!isAttached) return
            lastCoordinates?.let { updateCoordinates(it, state.resolvedPositionStrategy) }
            val layer = if (size.width > 0f && size.height > 0f) {
                area.contentLayer?.takeUnless { it.isReleased }
                    ?: currentValueOf(LocalGraphicsContext).createGraphicsLayer().also {
                        area.contentLayer = it
                    }
            } else {
                null
            }

            if (layer != null) {
                val contentDrawScope = this
                layer.record(size.toIntSize()) { contentDrawScope.drawContent() }
                drawLayer(layer)
            } else {
                drawContent()
            }
        } finally {
            area.drawingContent = false
            area.notifyChanged()
        }
    }

    override fun onReset() {
        area.reset()
        removePreDrawObserver()
        geometry = GraphiumGlassBackdropSourceGeometry()
        skipNextHostDirty = false
    }

    private fun updateCoordinates(coordinates: LayoutCoordinates) {
        lastCoordinates = coordinates
        updateCoordinates(coordinates, state.resolvedPositionStrategy)
    }

    private fun updateCoordinates(
        coordinates: LayoutCoordinates,
        strategy: GraphiumGlassBackdropPositionStrategy,
    ) {
        val newBounds = coordinates.boundsForGraphiumGlass(strategy)
        val newPosition = newBounds?.topLeft ?: Offset.Unspecified
        val newSize = newBounds?.size ?: Size.Unspecified
        val newWindowId = currentWindowId()
        val nextGeometry = GraphiumGlassBackdropSourceGeometry(
            position = newPosition,
            size = newSize,
            windowId = newWindowId,
        )
        if (geometry != nextGeometry) {
            geometry = nextGeometry
            area.position = newPosition
            area.size = newSize
            area.windowId = newWindowId
            area.notifyChanged()
        }
    }

    private fun releaseLayer() {
        area.contentLayer?.let { currentValueOf(LocalGraphicsContext).releaseGraphicsLayer(it) }
        area.contentLayer = null
        area.notifyChanged()
    }

    private fun currentWindowId(): Any? {
        return hostView?.windowId ?: currentValueOf(LocalView).windowId
    }

    private fun updatePreDrawObserver() {
        val view = if (isAttached) currentValueOf(LocalView) else null
        if (hostView !== view) {
            removePreDrawObserver()
            hostView = view
            skipNextHostDirty = false
        }
        if (view != null && !observingPreDraw) {
            view.viewTreeObserver.addOnPreDrawListener(preDrawListener)
            observingPreDraw = true
        }
    }

    private fun removePreDrawObserver() {
        if (!observingPreDraw) return
        hostView?.viewTreeObserver?.takeIf { it.isAlive }?.removeOnPreDrawListener(preDrawListener)
        observingPreDraw = false
    }
}

private data class GraphiumGlassBackdropElement(
    val state: GraphiumGlassBackdropState,
    val style: GraphiumGlassBackdropStyle,
    val zIndex: Float,
) : ModifierNodeElement<GraphiumGlassBackdropNode>() {
    override fun create() = GraphiumGlassBackdropNode(state, style, zIndex)

    override fun update(node: GraphiumGlassBackdropNode) {
        node.update(state, style, zIndex)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "graphiumGlass"
        properties["style"] = style
        properties["zIndex"] = zIndex
    }
}

private class GraphiumGlassBackdropNode(
    private var state: GraphiumGlassBackdropState,
    private var style: GraphiumGlassBackdropStyle,
    private var zIndex: Float,
) : Modifier.Node(),
    CompositionLocalConsumerModifierNode,
    DrawModifierNode,
    GlobalPositionAwareModifierNode,
    LayoutAwareModifierNode,
    ObserverModifierNode {

    private var geometry = GraphiumGlassBackdropNodeGeometry()
    private var lastCoordinates: LayoutCoordinates? = null
    private var areas = emptyList<GraphiumGlassBackdropArea>()
    private var layer: GraphicsLayer? = null
    private var renderEffect: RenderEffect? = null
    private var renderEffectRadius = -1f
    private var nativeBackdropBlur: GraphiumGlassViewBackdrop? = null
    private var nativeBackdropBlurView: View? = null
    private val sourceMatrix = androidx.compose.ui.graphics.Matrix()
    private val sourceAndroidMatrix = android.graphics.Matrix()
    private var settingsValues: GraphiumGlassBackdropSettingsModel? = null
    private var settingsObserver: GraphiumGlassBackdropSettingsSubscription? = null
    private var needsSourceInvalidation = false
    private var hostView: View? = null
    private var observingPreDraw = false
    private var skipNextHostDirty = false
    private val sourceInvalidation: () -> Unit = {
        if (!needsSourceInvalidation) {
            needsSourceInvalidation = true
            invalidateDraw()
        }
    }
    private val preDrawListener = ViewTreeObserver.OnPreDrawListener {
        if (isAttached) {
            val viewDirty = hostView?.isDirty == true
            lastCoordinates?.let { updateCoordinates(it, state.resolvedPositionStrategy, true) }
            if (viewDirty) {
                if (skipNextHostDirty) {
                    skipNextHostDirty = false
                } else {
                    skipNextHostDirty = true
                    invalidateDraw()
                }
            } else {
                skipNextHostDirty = false
            }
        }
        true
    }

    override val shouldAutoInvalidate = false

    fun update(state: GraphiumGlassBackdropState, style: GraphiumGlassBackdropStyle, zIndex: Float) {
        if (this.state !== state) {
            clearAreaListeners()
            this.state = state
        }
        if (this.style != style || this.zIndex != zIndex) {
            this.style = style
            this.zIndex = zIndex
            invalidateDraw()
        }
        updateAreas()
    }

    override fun onAttach() {
        val context = currentValueOf(LocalContext)
        val interactor = GraphiumGlassBackdropInteractor(context)
        updateSettings(interactor)
        val handler = currentValueOf(LocalView).handler
            ?: Handler(Looper.myLooper() ?: Looper.getMainLooper())
        settingsObserver = interactor.createSubscription(handler = handler) {
            if (updateSettings(interactor)) invalidateDraw()
        }.also { it.start() }
        updatePreDrawObserver()
        updateAreas()
    }

    override fun onDetach() {
        removePreDrawObserver()
        settingsObserver?.stop()
        settingsObserver = null
        settingsValues = null
        nativeBackdropBlur?.onDetachedFromWindow()
        nativeBackdropBlur = null
        nativeBackdropBlurView = null
        clearAreaListeners()
        layer?.let { requireGraphicsContext().releaseGraphicsLayer(it) }
        layer = null
        geometry = GraphiumGlassBackdropNodeGeometry()
        skipNextHostDirty = false
    }

    override fun onReset() {
        geometry = GraphiumGlassBackdropNodeGeometry()
        needsSourceInvalidation = false
    }

    override fun onObservedReadsChanged() {
        updateAreas()
        updatePreDrawObserver()
    }

    override fun onPlaced(coordinates: LayoutCoordinates) {
        updateCoordinates(coordinates)
    }

    override fun onRemeasured(size: IntSize) {
        val newSize = size.toSize()
        val nextGeometry = geometry.copy(size = newSize)
        if (geometry != nextGeometry) {
            geometry = nextGeometry
            invalidateDraw()
        }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        updateCoordinates(coordinates)
    }

    override fun ContentDrawScope.draw() {
        try {
            lastCoordinates?.let { updateCoordinates(it, state.resolvedPositionStrategy, false) }
            val context = currentValueOf(LocalContext)
            val settings = settingsValues ?: GraphiumGlassBackdropInteractor(context).settings().also {
                settingsValues = it
            }
            val requestedBlurRadius = if (style.blurRadius.isSpecified) {
                style.blurRadius.toPx()
            } else {
                settings.blurRadiusPx
            }
            val blurRadius = if (settings.enabled) {
                settings.customization.resolveRadius(context, requestedBlurRadius)
            } else {
                0f
            }
            val effect = blurEffect(blurRadius)
            val originalTint = resolveColor(style.tint) { GraphiumGlassColors.tint(context) }
            val tint = if (settings.customization.tintEnabled) {
                Color(settings.customization.resolveTint(context, originalTint.toArgb()))
            } else {
                originalTint
            }
            val fallbackColor = resolveColor(style.fallbackColor) {
                GraphiumGlassColors.fallback(context)
            }
            val cornerRadius = if (style.cornerRadius.isSpecified) {
                style.cornerRadius.toPx()
            } else {
                0f
            }
            val sourceFirst = state.resolvedPositionStrategy == GraphiumGlassBackdropPositionStrategy.Local
            if (!sourceFirst && drawCrossWindowBackdrop(blurRadius, tint, cornerRadius)) {
                drawContent()
                return
            }
            val blurLayerGeometry = layerGeometry(blurRadius)
            if (canDrawBackdrop(effect, blurLayerGeometry)) {
                val targetLayer = layer?.takeUnless { it.isReleased }
                    ?: requireGraphicsContext().createGraphicsLayer().also { layer = it }
                targetLayer.record(blurLayerGeometry.size.toIntSize()) {
                    translate(-blurLayerGeometry.bounds.left, -blurLayerGeometry.bounds.top) {
                        areas.forEach { area ->
                            val areaPosition = Snapshot.withoutReadObservation {
                                area.position.takeOrElse { Offset.Zero }
                            }
                            val contentLayer = Snapshot.withoutReadObservation {
                                area.contentLayer?.takeUnless { it.isReleased }
                                    ?.takeUnless { it.size.width <= 0 || it.size.height <= 0 }
                            }
                            val areaSize = Snapshot.withoutReadObservation { area.size }
                            if (!area.drawingContent && contentLayer != null) {
                                translate(areaPosition.x, areaPosition.y) {
                                    if (areaSize.isSpecified) {
                                        val scaleX = areaSize.width / contentLayer.size.width
                                        val scaleY = areaSize.height / contentLayer.size.height
                                        if (
                                            scaleX.isFinite() &&
                                            scaleY.isFinite() &&
                                            scaleX > 0f &&
                                            scaleY > 0f &&
                                            (scaleX != 1f || scaleY != 1f)
                                        ) {
                                            scale(scaleX, scaleY, Offset.Zero) {
                                                drawLayer(contentLayer)
                                            }
                                        } else {
                                            drawLayer(contentLayer)
                                        }
                                    } else {
                                        drawLayer(contentLayer)
                                    }
                                }
                            }
                        }
                    }
                }
                targetLayer.renderEffect = effect
                clipRect {
                    translate(-blurLayerGeometry.offset.x, -blurLayerGeometry.offset.y) {
                        drawLayer(targetLayer)
                    }
                }
                drawOverlay(tint)
            } else {
                if (sourceFirst && drawCrossWindowBackdrop(blurRadius, tint, cornerRadius)) {
                    drawContent()
                    return
                }
                drawOverlay(
                    if (settings.enabled && settings.customization.tintEnabled) tint else fallbackColor,
                )
            }
            drawContent()
        } finally {
            needsSourceInvalidation = false
        }
    }

    private fun ContentDrawScope.drawCrossWindowBackdrop(
        blurRadius: Float,
        tint: Color,
        cornerRadius: Float,
    ): Boolean {
        val blur = nativeBackdropBlurFor(currentValueOf(LocalView))
        lastCoordinates?.takeIf { it.isAttached }?.let {
            sourceMatrix.reset()
            it.transformFrom(it.findRootCoordinates(), sourceMatrix)
            sourceAndroidMatrix.setFrom(sourceMatrix)
            blur.setSourceToLocalTransform(sourceAndroidMatrix, it.size.width, it.size.height)
        }
        blur.setBlurRadiusPx(blurRadius)
        val boundsLeft = 0
        val boundsTop = 0
        val boundsRight = size.width.roundToInt()
        val boundsBottom = size.height.roundToInt()
        var drawn = false
        drawIntoCanvas {
            drawn = blur.draw(
                it.nativeCanvas,
                boundsLeft,
                boundsTop,
                boundsRight,
                boundsBottom,
                if (cornerRadius.isFinite()) cornerRadius.coerceAtLeast(0f) else 0f,
            )
        }
        if (!drawn) return false
        drawOverlay(tint)
        return true
    }

    private fun nativeBackdropBlurFor(view: View): GraphiumGlassViewBackdrop {
        val current = nativeBackdropBlur
        if (current != null && nativeBackdropBlurView === view) return current
        current?.onDetachedFromWindow()
        nativeBackdropBlurView = view
        return GraphiumGlassViewBackdrop(view, observeSettings = false, applyGlobalCustomization = false).apply {
            setEnabled(true)
            onAttachedToWindow()
            nativeBackdropBlur = this
        }
    }

    private fun updateAreas() {
        if (!isAttached) return
        observeReads {
            state.positionStrategy
            state.resolvedPositionStrategy
            val nextAreas = state.areas
                .filter { it.zIndex < zIndex }
                .sortedBy { it.zIndex }
            if (areas != nextAreas) {
                clearAreaListeners()
                areas = nextAreas
                areas.forEach { it.preDrawListeners += sourceInvalidation }
                updatePreDrawObserver()
                invalidateDraw()
            }
            val resolved = resolvePositionStrategy(
                configured = state.positionStrategy,
                areas = areas,
                windowId = geometry.windowId,
            )
            if (state.resolvedPositionStrategy != resolved) {
                state.resolvedPositionStrategy = resolved
                lastCoordinates?.let { updateCoordinates(it, resolved, false) }
                invalidateDraw()
            }
        }
    }

    private fun updateCoordinates(coordinates: LayoutCoordinates) {
        lastCoordinates = coordinates
        updateCoordinates(coordinates, state.resolvedPositionStrategy, true)
    }

    private fun updateCoordinates(
        coordinates: LayoutCoordinates,
        strategy: GraphiumGlassBackdropPositionStrategy,
        refreshAreas: Boolean,
    ) {
        val newBounds = coordinates.boundsForGraphiumGlass(strategy)
        val newPosition = newBounds?.topLeft ?: Offset.Unspecified
        val newSize = newBounds?.size ?: Size.Unspecified
        val rootCoordinates = coordinates.findRootCoordinates()
        val newRootBounds = rootCoordinates.boundsForGraphiumGlass(strategy) ?: Rect.Zero
        val newWindowId = currentWindowId()
        val nextGeometry = GraphiumGlassBackdropNodeGeometry(
            position = newPosition,
            size = newSize,
            rootBounds = newRootBounds,
            windowId = newWindowId,
        )
        if (geometry != nextGeometry) {
            geometry = nextGeometry
            if (refreshAreas) updateAreas()
            invalidateDraw()
        }
    }

    private fun layerGeometry(blurRadius: Float): GraphiumGlassBackdropLayerGeometry {
        if (
            !geometry.position.isSpecified ||
            !geometry.size.isSpecified ||
            geometry.size.width <= 0f ||
            geometry.size.height <= 0f
        ) {
            return GraphiumGlassBackdropLayerGeometry(Rect.Zero, Offset.Zero)
        }
        val nodeBounds = Rect(geometry.position, geometry.size)
        val expandedBounds = if (blurRadius >= 1f) {
            nodeBounds.inflate(blurRadius)
        } else {
            nodeBounds
        }
        val bounds = expandedBounds.intersectOrEmpty(
            if (geometry.rootBounds.isEmpty) expandedBounds else geometry.rootBounds,
        )
        return GraphiumGlassBackdropLayerGeometry(
            bounds = bounds,
            offset = geometry.position - bounds.topLeft,
        )
    }

    private fun blurEffect(radius: Float): RenderEffect? {
        if (!radius.isFinite() || radius <= 0f) return null
        if (renderEffect == null || renderEffectRadius != radius) {
            renderEffect = BlurEffect(radius, radius, TileMode.Clamp)
            renderEffectRadius = radius
        }
        return renderEffect
    }

    private fun canDrawBackdrop(
        effect: RenderEffect?,
        blurLayerGeometry: GraphiumGlassBackdropLayerGeometry,
    ): Boolean {
        return effect?.isSupported() == true &&
            blurLayerGeometry.size.isSpecified &&
            blurLayerGeometry.size.width > 0f &&
            blurLayerGeometry.size.height > 0f &&
            hasDrawableArea()
    }

    private fun hasDrawableArea(): Boolean {
        return areas.any { area ->
            Snapshot.withoutReadObservation {
                area.position.isSpecified &&
                    !area.drawingContent &&
                    area.contentLayer?.takeUnless { it.isReleased }
                        ?.takeUnless { it.size.width <= 0 || it.size.height <= 0 } != null
            }
        }
    }

    private fun Rect.intersectOrEmpty(other: Rect): Rect {
        val intersection = intersect(other)
        return if (intersection.isEmpty) Rect.Zero else intersection
    }

    private data class GraphiumGlassBackdropLayerGeometry(
        val bounds: Rect,
        val offset: Offset,
    ) {
        val size: Size
            get() = bounds.size
    }

    private fun ContentDrawScope.drawOverlay(color: Color) {
        if (color.alpha > 0f) {
            drawRect(color)
        }
    }

    private inline fun resolveColor(color: Color, defaultColor: () -> Int): Color {
        return if (color.isSpecified) color else Color(defaultColor())
    }

    private fun updateSettings(interactor: GraphiumGlassBackdropInteractor): Boolean {
        val next = interactor.settings()
        if (settingsValues == next) return false
        settingsValues = next
        return true
    }

    private fun clearAreaListeners() {
        areas.forEach { it.preDrawListeners -= sourceInvalidation }
        areas = emptyList()
    }

    private fun currentWindowId(): Any? {
        return hostView?.windowId ?: currentValueOf(LocalView).windowId
    }

    private fun updatePreDrawObserver() {
        val view = if (isAttached) currentValueOf(LocalView) else null
        if (hostView !== view) {
            removePreDrawObserver()
            hostView = view
            skipNextHostDirty = false
        }
        if (view != null && !observingPreDraw) {
            view.viewTreeObserver.addOnPreDrawListener(preDrawListener)
            observingPreDraw = true
        }
    }

    private fun removePreDrawObserver() {
        if (!observingPreDraw) return
        hostView?.viewTreeObserver?.takeIf { it.isAlive }?.removeOnPreDrawListener(preDrawListener)
        observingPreDraw = false
    }
}

@Composable
private fun rememberGraphiumGlassBackdropSettingsModel(context: Context): GraphiumGlassBackdropSettingsModel {
    val interactor = remember(context) { GraphiumGlassBackdropInteractor(context) }
    var settings by remember(interactor) { mutableStateOf(interactor.settings()) }
    DisposableEffect(interactor) {
        val observer = interactor.createSubscription {
            settings = interactor.settings()
        }
        observer.start()
        onDispose { observer.stop() }
    }
    return settings
}
