package com.example.textrenderbug.renderer

import android.graphics.Bitmap
import android.graphics.Picture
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
import androidx.core.graphics.record
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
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
            coroutineScope.async(Dispatchers.Main) { drawOnBitmap(drawCommands) }
          }
        }
        .map { row -> row.map { it.await() } }
    }

  private fun drawOnBitmap(drawCommands: TileDrawCommands): ImageBitmap {
    val picture = Picture()
    picture.record(drawCommands.tileSize.width, drawCommands.tileSize.height) {
      CanvasDrawScope().draw(
        Density(1f),
        LayoutDirection.Ltr,
        Canvas(this),
        drawCommands.tileSize.toSize(),
      ) {
        drawCommands.draw(this)
      }
    }
    return Bitmap.createBitmap(picture).asImageBitmap()
  }
}

data class TileDrawCommands(val tileSize: IntSize, val draw: DrawScope.() -> Unit)
