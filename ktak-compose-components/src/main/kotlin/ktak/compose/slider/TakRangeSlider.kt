@file:Suppress("LongMethod")

package ktak.compose.slider

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.datasource.CollectionPreviewParameterProvider
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.launch
import ktak.compose.core.TakTypography
import ktak.compose.preview.DarkPreview
import ktak.compose.preview.TakPreview
import kotlin.math.floor

@Composable
public fun TakRangeSlider(
  value: ClosedFloatingPointRange<Float>,
  onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  valueRange: ClosedFloatingPointRange<Float> = DefaultTrackRange,
  steps: Int = 0,
  colors: TakSliderColors = DefaultTakSliderColors(),
  dimensions: TakSliderDimensions = DefaultTakRangeSliderDimensions,
  startInteractionSource: MutableInteractionSource = remember { MutableInteractionSource() },
  endInteractionSource: MutableInteractionSource = remember { MutableInteractionSource() },
  onValueChangeFinished: (() -> Unit)? = null,
) {
  require(steps >= 0) { "steps should be >= 0" }
  val onValueChangeState by rememberUpdatedState(onValueChange)
  val tickFractions = remember(steps) { stepsToTickFractions(steps) }
  val thumbRadius = dimensions.thumbRadius

  BoxWithConstraints(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .requiredSizeIn(minWidth = thumbRadius * 4, minHeight = thumbRadius * 2),
  ) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val widthPx = constraints.maxWidth.toFloat()
    val maxPx: Float
    val minPx: Float

    with(LocalDensity.current) {
      maxPx = widthPx - thumbRadius.toPx()
      minPx = thumbRadius.toPx()
    }

    fun scaleToUserValue(offset: ClosedFloatingPointRange<Float>) =
      scale(minPx, maxPx, offset, valueRange.start, valueRange.endInclusive)

    fun scaleToOffset(userValue: Float) = scale(valueRange.start, valueRange.endInclusive, userValue, minPx, maxPx)

    var rawOffsetStart by remember { mutableFloatStateOf(scaleToOffset(value.start)) }
    var rawOffsetEnd by remember { mutableFloatStateOf(scaleToOffset(value.endInclusive)) }

    CorrectValueSideEffect(
      scaleToOffset = ::scaleToOffset,
      valueRange = valueRange,
      trackRange = minPx..maxPx,
      offset = rawOffsetStart,
      onOffsetChange = { rawOffsetStart = it },
      value = value.start,
    )
    CorrectValueSideEffect(
      scaleToOffset = ::scaleToOffset,
      valueRange = valueRange,
      trackRange = minPx..maxPx,
      offset = rawOffsetEnd,
      onOffsetChange = { rawOffsetEnd = it },
      value = value.endInclusive,
    )

    val scope = rememberCoroutineScope()
    val gestureEndAction by rememberUpdatedState<(Boolean) -> Unit> { isStart ->
      val current = if (isStart) rawOffsetStart else rawOffsetEnd
      // target is the closest anchor to the `current`, if exists
      val target = snapValueToTick(current, tickFractions, minPx, maxPx)
      if (current == target) {
        onValueChangeFinished?.invoke()
        return@rememberUpdatedState
      }

      scope.launch {
        Animatable(initialValue = current).animateTo(target, SliderToTickAnimation, 0f) {
          if (isStart) {
            rawOffsetStart = this.value
          } else {
            rawOffsetEnd = this.value
          }
          onValueChangeState(scaleToUserValue(rawOffsetStart..rawOffsetEnd))
        }

        onValueChangeFinished?.invoke()
      }
    }

    val onDrag by rememberUpdatedState<(Boolean, Float) -> Unit> { isStart, offset ->
      val offsetRange = if (isStart) {
        rawOffsetStart = (rawOffsetStart + offset)
        rawOffsetEnd = scaleToOffset(value.endInclusive)
        val offsetEnd = rawOffsetEnd
        val offsetStart = rawOffsetStart.coerceIn(minPx, offsetEnd)
        offsetStart..offsetEnd
      } else {
        rawOffsetEnd = (rawOffsetEnd + offset)
        rawOffsetStart = scaleToOffset(value.start)
        val offsetStart = rawOffsetStart
        val offsetEnd = rawOffsetEnd.coerceIn(offsetStart, maxPx)
        offsetStart..offsetEnd
      }

      onValueChangeState(scaleToUserValue(offsetRange))
    }

    val pressDrag = Modifier.rangeSliderPressDragModifier(
      startInteractionSource = startInteractionSource,
      endInteractionSource = endInteractionSource,
      rawOffsetStart = rawOffsetStart,
      rawOffsetEnd = rawOffsetEnd,
      enabled = enabled,
      isRtl = isRtl,
      maxPx = widthPx,
      valueRange = valueRange,
      gestureEndAction = gestureEndAction,
      onDrag = onDrag,
    )

    // The positions of the thumbs are dependent on each other.
    val coercedStart = value.start.coerceIn(valueRange.start, value.endInclusive)
    val coercedEnd = value.endInclusive.coerceIn(value.start, valueRange.endInclusive)
    val fractionStart = calcFraction(valueRange.start, valueRange.endInclusive, coercedStart)
    val fractionEnd = calcFraction(valueRange.start, valueRange.endInclusive, coercedEnd)
    val startSteps = floor(steps * fractionEnd).toInt()
    val endSteps = floor(steps * (1f - fractionStart)).toInt()

    val startThumbSemantics = Modifier.sliderSemantics(
      coercedStart,
      enabled,
      onValueChange = { newValue -> onValueChangeState(newValue..coercedEnd) },
      onValueChangeFinished,
      valueRange = valueRange.start..coercedEnd,
      startSteps,
    )
    val endThumbSemantics = Modifier.sliderSemantics(
      coercedEnd,
      enabled,
      onValueChange = { newValue -> onValueChangeState(coercedStart..newValue) },
      onValueChangeFinished,
      valueRange = coercedStart..valueRange.endInclusive,
      endSteps,
    )

    RangeSliderImpl(
      enabled = enabled,
      positionFractionStart = fractionStart,
      positionFractionEnd = fractionEnd,
      tickFractions = tickFractions,
      width = maxPx - minPx,
      startInteractionSource = startInteractionSource,
      endInteractionSource = endInteractionSource,
      modifier = pressDrag,
      startThumbModifier = startThumbSemantics,
      endThumbModifier = endThumbSemantics,
      dimensions = dimensions,
      colors = colors,
    )
  }
}

@Composable
private fun RangeSliderImpl(
  enabled: Boolean,
  positionFractionStart: Float,
  positionFractionEnd: Float,
  tickFractions: ImmutableList<Float>,
  width: Float,
  startInteractionSource: MutableInteractionSource,
  endInteractionSource: MutableInteractionSource,
  modifier: Modifier = Modifier,
  startThumbModifier: Modifier = Modifier,
  endThumbModifier: Modifier = Modifier,
  dimensions: TakSliderDimensions = DefaultTakRangeSliderDimensions,
  colors: TakSliderColors = DefaultTakSliderColors(),
) {
  Box(modifier.then(DefaultSliderConstraints)) {
    val widthDp = with(LocalDensity.current) { width.toDp() }
    val thumbSize = dimensions.thumbRadius * 2
    val offsetStart = widthDp * positionFractionStart
    val offsetEnd = widthDp * positionFractionEnd

    RangeTrack(
      modifier = Modifier
        .align(Alignment.CenterStart)
        .fillMaxSize(),
      fractionStart = positionFractionStart,
      fractionEnd = positionFractionEnd,
      enabled = enabled,
      tickFractions = tickFractions,
      dimensions = dimensions,
      colors = colors,
    )

    RangeThumb(
      modifier = Modifier
        .semantics(mergeDescendants = true) { /* No-op */ }
        .focusable(true, startInteractionSource)
        .then(startThumbModifier),
      offset = offsetStart,
      interactionSource = startInteractionSource,
      colors = colors,
      enabled = enabled,
      thumbSize = thumbSize,
    )
    RangeThumb(
      modifier = Modifier
        .semantics(mergeDescendants = true) { /* No-op */ }
        .focusable(true, endInteractionSource)
        .then(endThumbModifier),
      offset = offsetEnd,
      interactionSource = endInteractionSource,
      colors = colors,
      enabled = enabled,
      thumbSize = thumbSize,
    )
  }
}

@DarkPreview
@Composable
private fun TakRangeSliderPreview(
  @PreviewParameter(SliderParameterProvider::class) params: SliderParameters,
) = TakPreview {
  Column(modifier = Modifier.width(500.dp)) {
    var value by remember { mutableStateOf(params.value) }
    Text("State = $value", style = TakTypography.bodyMedium)
    TakRangeSlider(
      value = value,
      onValueChange = { value = it },
      valueRange = params.valueRange,
      steps = params.steps,
    )
  }
}

private class SliderParameters(
  val value: ClosedFloatingPointRange<Float>,
  val valueRange: ClosedFloatingPointRange<Float> = DefaultTrackRange,
  val steps: Int = 0,
)

private class SliderParameterProvider : CollectionPreviewParameterProvider<SliderParameters>(
  listOf(
    SliderParameters(value = 0f..0f),
    SliderParameters(value = 0f..0.5f),
    SliderParameters(value = 0f..1f),
    SliderParameters(value = 0.2f..0.8f, steps = 4),
  ),
)
