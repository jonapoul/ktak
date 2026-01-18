package ktak.compose.slider

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.datasource.CollectionPreviewParameterProvider
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import ktak.compose.preview.DarkPreview
import ktak.compose.preview.TakPreview
import kotlin.math.roundToInt

@Composable
internal fun LinearThumb(
  rawOffset: Float,
  decimalPoints: Int,
  enabled: Boolean,
  interactionSource: InteractionSource,
  valueRange: ClosedFloatingPointRange<Float>,
  pixelRange: ClosedFloatingPointRange<Float>,
  textPosition: TakSliderTextPosition,
  modifier: Modifier = Modifier,
  dimensions: TakSliderDimensions = DefaultTakSliderDimensions(),
  colors: TakSliderColors = DefaultTakSliderColors(),
) {
  val thumbRadiusPx = with(LocalDensity.current) { dimensions.thumbRadius.toPx() }
  Box(modifier.offset { IntOffset(x = (rawOffset - thumbRadiusPx).roundToInt(), y = 0) }) {
    val thumbIsDragged by interactionSource.collectIsDraggedAsState()
    val thumbIsPressed by interactionSource.collectIsPressedAsState()
    val mappedValue = rawOffset.mapToNewRange(inRange = pixelRange, outRange = valueRange)
    val text = "%.${decimalPoints}f".format(mappedValue)
    if (thumbIsPressed || thumbIsDragged) {
      ActiveLinearThumb(text, colors, dimensions, textPosition)
    } else {
      InactiveLinearThumb(text, enabled, colors, dimensions, textPosition)
    }
  }
}

@Composable
internal fun ActiveLinearThumb(
  value: String,
  colors: TakSliderColors = DefaultTakSliderColors(),
  dimensions: TakSliderDimensions = DefaultTakSliderDimensions(),
  textPosition: TakSliderTextPosition = TakSliderTextPosition.AboveThumb,
) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    val textColor by colors.textColor(enabled = true, active = true)
    val thumbColor by colors.thumbColor(enabled = true)

    if (textPosition == TakSliderTextPosition.AboveThumb) {
      Text(value, style = ThumbTextStyle, color = textColor, fontSize = dimensions.activeThumbTextSize)
    }

    Box(
      modifier = Modifier
        .size(dimensions.thumbRadius * 2)
        .background(thumbColor, CircleShape)
        .border(width = dimensions.thumbRadius / 2f, color = colors.secondaryThumbColor, shape = CircleShape),
    )

    if (textPosition == TakSliderTextPosition.BelowThumb) {
      Text(
        text = value,
        style = ThumbTextStyle,
        color = textColor,
        fontSize = dimensions.activeThumbTextSize,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Stable
@Composable
internal fun InactiveLinearThumb(
  value: String,
  enabled: Boolean,
  colors: TakSliderColors = DefaultTakSliderColors(),
  dimensions: TakSliderDimensions = DefaultTakSliderDimensions(),
  textPosition: TakSliderTextPosition = TakSliderTextPosition.AboveThumb,
) {
  Column {
    // Placeholder text, just to take up vertical space
    if (textPosition == TakSliderTextPosition.AboveThumb) {
      Text(text = "", style = ThumbTextStyle, fontSize = dimensions.activeThumbTextSize)
    }

    val thumbColor by colors.thumbColor(enabled)
    Box(
      modifier = Modifier
        .size(dimensions.thumbRadius * 2)
        .background(thumbColor, CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      if (textPosition != TakSliderTextPosition.None) {
        val textColor by colors.textColor(enabled, active = false)
        Text(
          text = value,
          style = ThumbTextStyle,
          color = textColor,
          fontSize = dimensions.inactiveThumbTextSize,
          textAlign = TextAlign.Center,
        )
      }
    }

    if (textPosition == TakSliderTextPosition.BelowThumb) {
      Text(text = "", style = ThumbTextStyle, fontSize = dimensions.activeThumbTextSize)
    }
  }
}

@Composable
internal fun BoxScope.RangeThumb(
  offset: Dp,
  interactionSource: MutableInteractionSource,
  colors: TakSliderColors,
  enabled: Boolean,
  thumbSize: Dp,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier
      .padding(start = offset)
      .align(Alignment.CenterStart),
  ) {
    val interactions = remember { mutableStateListOf<Interaction>() }
    LaunchedEffect(interactionSource) {
      interactionSource.interactions.collect { interaction ->
        when (interaction) {
          is PressInteraction.Press -> interactions.add(interaction)
          is PressInteraction.Release -> interactions.remove(interaction.press)
          is PressInteraction.Cancel -> interactions.remove(interaction.press)
          is DragInteraction.Start -> interactions.add(interaction)
          is DragInteraction.Stop -> interactions.remove(interaction.start)
          is DragInteraction.Cancel -> interactions.remove(interaction.start)
        }
      }
    }

    val elevation = if (interactions.isNotEmpty()) {
      ThumbPressedElevation
    } else {
      ThumbDefaultElevation
    }
    val thumbColor by colors.thumbColor(enabled)
    Spacer(
      Modifier
        .size(thumbSize, thumbSize)
        .indication(
          interactionSource = interactionSource,
          indication = ripple(bounded = false, radius = ThumbRippleRadius),
        ).hoverable(interactionSource = interactionSource)
        .shadow(if (enabled) elevation else 0.dp, CircleShape, clip = false)
        .background(thumbColor, CircleShape),
    )
  }
}

@DarkPreview
@Composable
private fun InactiveLinearThumbPreview(
  @PreviewParameter(ThumbParameterProvider::class) params: ThumbParameters,
) = TakPreview {
  InactiveLinearThumb(
    value = params.value,
    textPosition = params.position,
    enabled = params.enabled,
  )
}

@DarkPreview
@Composable
private fun ActiveLinearThumbPreview(
  @PreviewParameter(ThumbParameterProvider::class) params: ThumbParameters,
) = TakPreview {
  ActiveLinearThumb(
    value = params.value,
    textPosition = params.position,
  )
}

private class ThumbParameters(
  val value: String,
  val position: TakSliderTextPosition = TakSliderTextPosition.AboveThumb,
  val enabled: Boolean = true,
)

private class ThumbParameterProvider : CollectionPreviewParameterProvider<ThumbParameters>(
  listOf(
    ThumbParameters(value = "123"),
    ThumbParameters(value = "12345678"),
    ThumbParameters(value = "123", position = TakSliderTextPosition.BelowThumb),
    ThumbParameters(value = "123", position = TakSliderTextPosition.None),
    ThumbParameters(value = "123", enabled = false),
  ),
)
