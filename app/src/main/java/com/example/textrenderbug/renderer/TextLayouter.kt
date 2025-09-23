package com.example.textrenderbug.renderer

import android.content.Context
import android.view.View
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.text.TextUtilsCompat
import java.util.Locale

class TextLayouter(context: Context, density: Density) {
  private val textMeasurer: TextMeasurer = standaloneTextMeasurer(context, density)

  fun layoutText(text: AnnotatedString, layoutWidth: Int): TextLayoutResult {
    return measureText(text, textMeasurer, layoutWidth)
  }
}

private fun measureText(
  text: AnnotatedString,
  textMeasurer: TextMeasurer,
  layoutWidth: Int,
): TextLayoutResult =
  textMeasurer.measure(
    text = text,
    constraints =
      Constraints(maxWidth = layoutWidth, minHeight = 0, maxHeight = Constraints.Infinity),
  )

fun standaloneFontResolver(context: Context): FontFamily.Resolver {
  return createFontFamilyResolver(context)
}

fun standaloneTextMeasurer(context: Context, density: Density): TextMeasurer {
  // The text editor uses document for all positioning and measurement. No scaling is applied at
  // this level, so we use a pixel density and font scale of 1. Scaling for screen density and zoom
  // is applied only when it is time to render.
  val layoutDirection =
    when (TextUtilsCompat.getLayoutDirectionFromLocale(Locale.getDefault())) {
      View.LAYOUT_DIRECTION_LTR -> LayoutDirection.Ltr
      View.LAYOUT_DIRECTION_RTL -> LayoutDirection.Rtl
      else -> LayoutDirection.Ltr
    }
  val resolver: FontFamily.Resolver = standaloneFontResolver(context)
  val defaultCacheSize = 8

  return TextMeasurer(resolver, density, layoutDirection, defaultCacheSize)
}
