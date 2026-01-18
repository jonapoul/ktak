@file:Suppress(
  "MagicNumber",
  "TooManyFunctions",
)

package ktak.compose.slider

import android.annotation.SuppressLint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.TweenSpec
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.MutatorMutex
import androidx.compose.foundation.gestures.DragScope
import androidx.compose.foundation.gestures.DraggableState
import androidx.compose.foundation.gestures.GestureCancellationException
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.progressSemantics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.SuspendingPointerInputModifierNode
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.LayoutModifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.ViewConfiguration
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastFirst
import androidx.compose.ui.util.fastFirstOrNull
import androidx.compose.ui.util.lerp
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import ktak.compose.core.TakColors
import ktak.compose.core.TakFontFamily
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign

/**
 * Most of this file has been copypasted from private functions in [androidx.compose.material], since we need
 * access to them.
 */

internal val ThumbDefaultElevation = 1.dp

internal val ThumbPressedElevation = 6.dp

internal val ThumbRippleRadius = 24.dp

internal val DefaultTrackRange = 0f..1f

internal val ThumbTextStyle = TextStyle(TakColors.Cloud, 10.sp, FontWeight.Bold, fontFamily = TakFontFamily)

private val DefaultSliderHeight = 48.dp

private val DefaultSliderWidth = 144.dp

internal val DefaultSliderConstraints = Modifier
  .widthIn(min = DefaultSliderWidth)
  .heightIn(max = DefaultSliderHeight)

internal class SliderDraggableState(val onDelta: (Float) -> Unit) : DraggableState {
  var isDragging by mutableStateOf(false)
    private set

  private val dragScope: DragScope = object : DragScope {
    override fun dragBy(pixels: Float): Unit = onDelta(pixels)
  }

  private val scrollMutex = MutatorMutex()

  override suspend fun drag(dragPriority: MutatePriority, block: suspend DragScope.() -> Unit): Unit = coroutineScope {
    isDragging = true
    scrollMutex.mutateWith(dragScope, dragPriority, block)
    isDragging = false
  }

  override fun dispatchRawDelta(delta: Float) = onDelta(delta)
}

internal fun Modifier.sliderTapModifier(
  draggableState: DraggableState,
  interactionSource: MutableInteractionSource,
  maxPx: Float,
  isRtl: Boolean,
  rawOffset: Float,
  gestureEndAction: (Float) -> Unit,
  pressOffset: Float,
  onPressOffsetChange: (Float) -> Unit,
  enabled: Boolean,
): Modifier = this then SliderTapElement(
  draggableState = draggableState,
  interactionSource = interactionSource,
  maxPx = maxPx,
  isRtl = isRtl,
  rawOffset = rawOffset,
  gestureEndAction = gestureEndAction,
  pressOffset = pressOffset,
  onPressOffsetChange = onPressOffsetChange,
  enabled = enabled,
)

private data class SliderTapElement(
  private val draggableState: DraggableState,
  private val interactionSource: MutableInteractionSource,
  private val maxPx: Float,
  private val isRtl: Boolean,
  private val rawOffset: Float,
  private val gestureEndAction: (Float) -> Unit,
  private val pressOffset: Float,
  private val onPressOffsetChange: (Float) -> Unit,
  private val enabled: Boolean,
) : ModifierNodeElement<SliderTapNode>() {
  override fun create(): SliderTapNode = SliderTapNode(
    draggableState = draggableState,
    interactionSource = interactionSource,
    maxPx = maxPx,
    isRtl = isRtl,
    rawOffset = rawOffset,
    gestureEndAction = gestureEndAction,
    pressOffset = pressOffset,
    onPressOffsetChange = onPressOffsetChange,
    enabled = enabled,
  )

  override fun update(node: SliderTapNode) {
    node.update(
      draggableState = draggableState,
      interactionSource = interactionSource,
      maxPx = maxPx,
      isRtl = isRtl,
      rawOffset = rawOffset,
      gestureEndAction = gestureEndAction,
      pressOffset = pressOffset,
      onPressOffsetChange = onPressOffsetChange,
      enabled = enabled,
    )
  }

  override fun InspectorInfo.inspectableProperties() {
    name = "sliderTapModifier"
    properties["draggableState"] = draggableState
    properties["interactionSource"] = interactionSource
    properties["maxPx"] = maxPx
    properties["isRtl"] = isRtl
    properties["rawOffset"] = rawOffset
    properties["gestureEndAction"] = gestureEndAction
    properties["pressOffset"] = pressOffset
    properties["enabled"] = enabled
  }
}

private class SliderTapNode(
  var draggableState: DraggableState,
  var interactionSource: MutableInteractionSource,
  var maxPx: Float,
  var isRtl: Boolean,
  var rawOffset: Float,
  var gestureEndAction: (Float) -> Unit,
  var pressOffset: Float,
  var onPressOffsetChange: (Float) -> Unit,
  private var enabled: Boolean,
) : DelegatingNode() {
  private var pointerInputNode: PointerInputModifierNode? = null

  override fun onAttach() {
    if (enabled) {
      attachPointerInput()
    }
  }

  override fun onDetach() {
    detachPointerInput()
  }

  fun update(
    draggableState: DraggableState,
    interactionSource: MutableInteractionSource,
    maxPx: Float,
    isRtl: Boolean,
    rawOffset: Float,
    gestureEndAction: (Float) -> Unit,
    pressOffset: Float,
    onPressOffsetChange: (Float) -> Unit,
    enabled: Boolean,
  ) {
    val pointerInputParamsChanged =
      this.draggableState != draggableState ||
        this.interactionSource != interactionSource ||
        this.maxPx != maxPx ||
        this.isRtl != isRtl

    this.draggableState = draggableState
    this.interactionSource = interactionSource
    this.maxPx = maxPx
    this.isRtl = isRtl
    this.rawOffset = rawOffset
    this.gestureEndAction = gestureEndAction
    this.pressOffset = pressOffset
    this.onPressOffsetChange = onPressOffsetChange

    if (this.enabled != enabled) {
      this.enabled = enabled
      if (enabled && isAttached) {
        attachPointerInput()
      } else {
        detachPointerInput()
      }
    } else if (pointerInputParamsChanged && enabled && isAttached) {
      detachPointerInput()
      attachPointerInput()
    }
  }

  private fun attachPointerInput() {
    detachPointerInput()

    val node = SuspendingPointerInputModifierNode {
      detectTapGestures(
        onPress = { pos ->
          val to = if (isRtl) maxPx - pos.x else pos.x
          onPressOffsetChange(to - rawOffset)
          try {
            awaitRelease()
          } catch (_: GestureCancellationException) {
            onPressOffsetChange(0f)
          }
        },
        onTap = {
          coroutineScope.launch {
            draggableState.drag(MutatePriority.UserInput) {
              // just trigger animation, press offset will be applied
              dragBy(0f)
            }
            gestureEndAction(0f)
          }
        },
      )
    }

    pointerInputNode = delegate(node)
  }

  private fun detachPointerInput() {
    pointerInputNode?.let { undelegate(it) }
    pointerInputNode = null
  }
}

internal fun Modifier.sliderSemantics(
  value: Float,
  enabled: Boolean,
  onValueChange: (Float) -> Unit,
  onValueChangeFinished: (() -> Unit)? = null,
  valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
  steps: Int = 0,
): Modifier {
  val coerced = value.coerceIn(valueRange.start, valueRange.endInclusive)
  return semantics {
    if (!enabled) disabled()
    setProgress(
      action = { targetValue ->
        var newValue = targetValue.coerceIn(valueRange.start, valueRange.endInclusive)
        val originalVal = newValue
        val resolvedValue = if (steps > 0) {
          var distance: Float = newValue
          for (i in 0..steps + 1) {
            val stepValue = lerp(
              valueRange.start,
              valueRange.endInclusive,
              i.toFloat() / (steps + 1),
            )
            if (abs(stepValue - originalVal) <= distance) {
              distance = abs(stepValue - originalVal)
              newValue = stepValue
            }
          }
          newValue
        } else {
          newValue
        }
        // This is to keep it consistent with AbsSeekbar.java: return false if no
        // change from current.
        if (resolvedValue == coerced) {
          false
        } else {
          onValueChange(resolvedValue)
          onValueChangeFinished?.invoke()
          true
        }
      },
    )
  }.progressSemantics(value, valueRange, steps)
}

internal fun calcFraction(a: Float, b: Float, pos: Float) =
  (if (b - a == 0f) 0f else (pos - a) / (b - a)).coerceIn(0f, 1f)

internal fun scale(a1: Float, b1: Float, x1: Float, a2: Float, b2: Float) = lerp(a2, b2, calcFraction(a1, b1, x1))

internal fun scale(a1: Float, b1: Float, x: ClosedFloatingPointRange<Float>, a2: Float, b2: Float) =
  scale(a1, b1, x.start, a2, b2)..scale(a1, b1, x.endInclusive, a2, b2)

@Stable
internal fun Float.mapToNewRange(inRange: ClosedRange<Float>, outRange: ClosedRange<Float>): Float {
  val inSize = inRange.endInclusive - inRange.start
  val outSize = outRange.endInclusive - outRange.start
  return (this - inRange.start) * outSize / inSize + outRange.start
}

internal fun stepsToTickFractions(steps: Int): ImmutableList<Float> = if (steps == 0) {
  persistentListOf()
} else {
  List(steps + 2) { it.toFloat() / (steps + 1) }.toImmutableList()
}

@Composable
internal fun CorrectValueSideEffect(
  scaleToOffset: (Float) -> Float,
  valueRange: ClosedFloatingPointRange<Float>,
  trackRange: ClosedFloatingPointRange<Float>,
  offset: Float,
  onOffsetChange: (Float) -> Unit,
  value: Float,
) {
  SideEffect {
    val error = (valueRange.endInclusive - valueRange.start) / 1000
    val newOffset = scaleToOffset(value)
    if (abs(newOffset - offset) > error) {
      if (offset in trackRange) {
        onOffsetChange(newOffset)
      }
    }
  }
}

internal fun snapValueToTick(current: Float, tickFractions: ImmutableList<Float>, minPx: Float, maxPx: Float): Float {
  // target is a closest anchor to the `current`, if exists
  return tickFractions
    .minByOrNull { abs(lerp(minPx, maxPx, it) - current) }
    ?.run { lerp(minPx, maxPx, this) }
    ?: current
}

internal suspend fun animateToTarget(draggableState: DraggableState, current: Float, target: Float, velocity: Float) {
  draggableState.drag {
    var latestValue = current
    Animatable(initialValue = current).animateTo(target, SliderToTickAnimation, velocity) {
      dragBy(this.value - latestValue)
      latestValue = this.value
    }
  }
}

internal val SliderToTickAnimation = TweenSpec<Float>(durationMillis = 100)

private class MinimumInteractiveComponentSizeModifier(val size: DpSize) : LayoutModifier {
  override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
    val placeable = measurable.measure(constraints)

    // Be at least as big as the minimum dimension in both dimensions
    val width = maxOf(placeable.width, size.width.roundToPx())
    val height = maxOf(placeable.height, size.height.roundToPx())

    return layout(width, height) {
      val centerX = ((width - placeable.width) / 2f).roundToInt()
      val centerY = ((height - placeable.height) / 2f).roundToInt()
      placeable.place(centerX, centerY)
    }
  }

  override fun equals(other: Any?): Boolean {
    val otherModifier = other as? MinimumInteractiveComponentSizeModifier ?: return false
    return size == otherModifier.size
  }

  override fun hashCode(): Int = size.hashCode()
}

@SuppressLint("ReturnFromAwaitPointerEventScope")
internal fun Modifier.rangeSliderPressDragModifier(
  startInteractionSource: MutableInteractionSource,
  endInteractionSource: MutableInteractionSource,
  rawOffsetStart: Float,
  rawOffsetEnd: Float,
  enabled: Boolean,
  isRtl: Boolean,
  maxPx: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  gestureEndAction: (Boolean) -> Unit,
  onDrag: (Boolean, Float) -> Unit,
): Modifier = if (enabled) {
  pointerInput(startInteractionSource, endInteractionSource, maxPx, isRtl, valueRange) {
    val rangeSliderLogic = RangeSliderLogic(
      startInteractionSource,
      endInteractionSource,
      rawOffsetStart,
      rawOffsetEnd,
      onDrag,
    )
    coroutineScope {
      awaitEachGesture {
        val event = awaitFirstDown(requireUnconsumed = false)
        val interaction = DragInteraction.Start()
        var posX = if (isRtl) maxPx - event.position.x else event.position.x
        val compare = rangeSliderLogic.compareOffsets(posX)
        var draggingStart = if (compare != 0) {
          compare < 0
        } else {
          rawOffsetStart > posX
        }

        awaitSlop(event.id, event.type)?.let {
          val slop = viewConfiguration.pointerSlop(event.type)
          val shouldUpdateCapturedThumb = abs(rawOffsetEnd - posX) < slop &&
            abs(rawOffsetStart - posX) < slop
          if (shouldUpdateCapturedThumb) {
            val dir = it.second
            draggingStart = if (isRtl) dir >= 0f else dir < 0f
            posX += it.first.positionChange().x
          }
        }

        rangeSliderLogic.captureThumb(
          draggingStart,
          posX,
          interaction,
          this@coroutineScope,
        )

        val success = horizontalDrag(pointerId = event.id) {
          val deltaX = it.positionChange().x
          onDrag(draggingStart, if (isRtl) -deltaX else deltaX)
        }
        val finishInteraction = if (success) {
          DragInteraction.Stop(interaction)
        } else {
          DragInteraction.Cancel(interaction)
        }

        gestureEndAction(draggingStart)
        launch {
          rangeSliderLogic
            .activeInteraction(draggingStart)
            .emit(finishInteraction)
        }
      }
    }
  }
} else {
  this
}

private class RangeSliderLogic(
  val startInteractionSource: MutableInteractionSource,
  val endInteractionSource: MutableInteractionSource,
  val rawOffsetStart: Float,
  val rawOffsetEnd: Float,
  val onDrag: (Boolean, Float) -> Unit,
) {
  fun activeInteraction(draggingStart: Boolean): MutableInteractionSource =
    if (draggingStart) startInteractionSource else endInteractionSource

  fun compareOffsets(eventX: Float): Int {
    val diffStart = abs(rawOffsetStart - eventX)
    val diffEnd = abs(rawOffsetEnd - eventX)
    return diffStart.compareTo(diffEnd)
  }

  fun captureThumb(draggingStart: Boolean, posX: Float, interaction: Interaction, scope: CoroutineScope) {
    onDrag(
      draggingStart,
      posX - if (draggingStart) rawOffsetStart else rawOffsetEnd,
    )
    scope.launch {
      activeInteraction(draggingStart).emit(interaction)
    }
  }
}

private suspend fun AwaitPointerEventScope.awaitSlop(
  id: PointerId,
  type: PointerType,
): Pair<PointerInputChange, Float>? {
  var initialDelta = 0f
  val postPointerSlop = { pointerInput: PointerInputChange, offset: Float ->
    pointerInput.consume()
    initialDelta = offset
  }
  val afterSlopResult = awaitHorizontalPointerSlopOrCancellation(id, type, postPointerSlop)
  return if (afterSlopResult != null) afterSlopResult to initialDelta else null
}

private suspend fun AwaitPointerEventScope.awaitHorizontalPointerSlopOrCancellation(
  pointerId: PointerId,
  pointerType: PointerType,
  onPointerSlopReached: (change: PointerInputChange, overSlop: Float) -> Unit,
) = awaitPointerSlopOrCancellation(
  pointerId = pointerId,
  pointerType = pointerType,
  onPointerSlopReached = onPointerSlopReached,
  getDragDirectionValue = { it.x },
)

private suspend inline fun AwaitPointerEventScope.awaitPointerSlopOrCancellation(
  pointerId: PointerId,
  pointerType: PointerType,
  onPointerSlopReached: (PointerInputChange, Float) -> Unit,
  getDragDirectionValue: (Offset) -> Float,
): PointerInputChange? {
  if (currentEvent.isPointerUp(pointerId)) {
    return null // The pointer has already been lifted, so the gesture is canceled
  }
  val touchSlop = viewConfiguration.pointerSlop(pointerType)
  var pointer: PointerId = pointerId
  var totalPositionChange = 0f

  while (true) {
    val event = awaitPointerEvent()
    val dragEvent = event.changes.fastFirst { it.id == pointer }
    if (dragEvent.isConsumed) {
      return null
    } else if (dragEvent.changedToUpIgnoreConsumed()) {
      val otherDown = event.changes.fastFirstOrNull { it.pressed }
      if (otherDown == null) {
        // This is the last "up"
        return null
      } else {
        pointer = otherDown.id
      }
    } else {
      val currentPosition = dragEvent.position
      val previousPosition = dragEvent.previousPosition
      val positionChange = getDragDirectionValue(currentPosition) -
        getDragDirectionValue(previousPosition)
      totalPositionChange += positionChange

      val inDirection = abs(totalPositionChange)
      if (inDirection < touchSlop) {
        // verify that nothing else consumed the drag event
        awaitPointerEvent(PointerEventPass.Final)
        if (dragEvent.isConsumed) {
          return null
        }
      } else {
        onPointerSlopReached(
          dragEvent,
          totalPositionChange - (sign(totalPositionChange) * touchSlop),
        )
        if (dragEvent.isConsumed) {
          return dragEvent
        } else {
          totalPositionChange = 0f
        }
      }
    }
  }
}

private fun PointerEvent.isPointerUp(pointerId: PointerId): Boolean =
  changes.fastFirstOrNull { it.id == pointerId }?.pressed != true

private val mouseSlop = 0.125.dp
private val defaultTouchSlop = 18.dp // The default touch slop on Android devices
private val mouseToTouchSlopRatio = mouseSlop / defaultTouchSlop

private fun ViewConfiguration.pointerSlop(pointerType: PointerType): Float = when (pointerType) {
  PointerType.Mouse -> touchSlop * mouseToTouchSlopRatio
  else -> touchSlop
}
