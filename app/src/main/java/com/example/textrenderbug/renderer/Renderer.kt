package com.example.textrenderbug.renderer

import android.graphics.Bitmap
import android.graphics.ColorSpace
import android.graphics.RecordingCanvas
import android.graphics.RenderNode
import android.hardware.HardwareBuffer
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.toSize
import androidx.graphics.CanvasBufferedRenderer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext

val ROW_SIZE = IntSize(1200, 300)
const val TILES_PER_ROW = 6
val TILE_SIZE = IntSize(ROW_SIZE.width / TILES_PER_ROW, ROW_SIZE.height)

class Renderer {
  suspend fun renderToBitmaps(
    coroutineScope: CoroutineScope,
    texts: List<TextLayoutResult>,
  ): List<List<ImageBitmap>> =
    withContext(Dispatchers.Default) {
      texts
        .map { layoutResult ->
          (0 until TILES_PER_ROW).map { index ->
            TileDrawCommands(TILE_SIZE) {
              translate(left = -index * TILE_SIZE.width.toFloat()) {
                drawText(layoutResult, Color.Black)
              }
            }
          }
        }
        .map { row ->
          row.map { drawCommands ->
            coroutineScope.async {
              drawOnHardwareBuffer(drawCommands)
              // drawOnBitmap(drawCommands)
            }
          }
        }
        .map { row -> row.awaitAll() }
    }

  private suspend fun drawOnHardwareBuffer(drawCommands: TileDrawCommands): ImageBitmap {
    val width = drawCommands.tileSize.width
    val height = drawCommands.tileSize.height
    val canvasBufferedRenderer = createCanvasBufferedRenderer(width, height)
    val renderNode = RenderNode("RenderTile")
    renderNode.setPosition(0, 0, width, height)
    canvasBufferedRenderer.setContentRoot(renderNode)

    renderNode.record { canvas ->
      CanvasDrawScope().draw(
        Density(1f),
        LayoutDirection.Ltr,
        Canvas(canvas),
        drawCommands.tileSize.toSize(),
      ) {
        drawCommands.draw(this)
      }
    }
    val renderRequest = canvasBufferedRenderer.obtainRenderRequest()
    val renderResult = renderRequest.draw()
    if (renderResult.status != CanvasBufferedRenderer.RenderResult.SUCCESS) {
      throw IllegalStateException("Failed to render tile")
    }
    return Bitmap.wrapHardwareBuffer(
        renderResult.hardwareBuffer,
        ColorSpace.get(ColorSpace.Named.SRGB),
      )
      ?.asImageBitmap() ?: throw IllegalStateException("Failed to get bitmap from hardware buffer")
  }

  private fun drawOnBitmap(drawCommands: TileDrawCommands): ImageBitmap {
    val bitmap = ImageBitmap(drawCommands.tileSize.width, drawCommands.tileSize.height)
    CanvasDrawScope().draw(
      Density(1f),
      LayoutDirection.Ltr,
      Canvas(bitmap),
      drawCommands.tileSize.toSize(),
    ) {
      drawCommands.draw(this)
    }
    return bitmap
  }

  private fun RenderNode.record(action: (RecordingCanvas) -> Unit) {
    try {
      action(beginRecording())
    } finally {
      endRecording()
    }
  }

  private fun createCanvasBufferedRenderer(width: Int, height: Int): CanvasBufferedRenderer {
    val usageFlags = USAGE_FLAGS
    return CanvasBufferedRenderer.Builder(width, height)
      // Single buffer for now, we'll manage the double-buffered approach ourselves for now
      .setMaxBuffers(1)
      .setBufferFormat(HardwareBuffer.RGBA_8888)
      .setUsageFlags(usageFlags)
      .build()
  }

  // Modified for our needs from
  // https://cs.android.com/androidx/platform/frameworks/support/+/androidx-main:ink/ink-authoring/src/androidMain/kotlin/androidx/ink/authoring/internal/CanvasInProgressStrokesRenderHelperV33.kt;l=1024;drc=17946cc6549e6074a80075f61c92253398c1349a
  // We should double-check these. I guessed based on descriptions but don't know what's happening
  // under the hood.
  private companion object {

    val USAGE_FLAGS =
      HardwareBuffer.USAGE_GPU_SAMPLED_IMAGE or
        HardwareBuffer.USAGE_GPU_COLOR_OUTPUT or
        HardwareBuffer.USAGE_CPU_WRITE_RARELY or
        HardwareBuffer.USAGE_CPU_READ_RARELY

    //  val usageFlags =
    //    if (HardwareBuffer.isSupported(1, 1, HardwareBuffer.RGBA_8888, 1, DESIRED_USAGE_FLAGS)) {
    //      DESIRED_USAGE_FLAGS
    //    } else {
    //      ALTERNATE_USAGE_FLAGS
    //    }

    //    const val BASE_USAGE_FLAGS =
    //      HardwareBuffer.USAGE_GPU_SAMPLED_IMAGE or
    //        HardwareBuffer.USAGE_GPU_COLOR_OUTPUT or
    //        HardwareBuffer.USAGE_COMPOSER_OVERLAY

    /**
     * The preferred flags to pass to [HardwareBuffer.create] for best performance. If not
     * supported, use [ALTERNATE_USAGE_FLAGS] instead.
     */
    //    const val DESIRED_USAGE_FLAGS = HardwareBuffer.USAGE_FRONT_BUFFER or BASE_USAGE_FLAGS

    /**
     * The flags passed to [HardwareBuffer.create] if [DESIRED_USAGE_FLAGS] are not supported.
     *
     * This fallback prevents ARM frame buffer compression from causing visual artifacts on certain
     * devices like Samsung Galaxy Tab S6 Lite. See b/365131024 for more information.
     */
    //    const val ALTERNATE_USAGE_FLAGS = HardwareBuffer.USAGE_CPU_WRITE_OFTEN or BASE_USAGE_FLAGS
  }
}

data class TileDrawCommands(val tileSize: IntSize, val draw: DrawScope.() -> Unit)
