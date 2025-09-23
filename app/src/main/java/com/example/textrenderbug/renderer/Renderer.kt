package com.example.textrenderbug.renderer

import android.graphics.Bitmap
import android.graphics.Picture
import android.util.Log
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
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

val TILE_SIZE = IntSize(1200, 800)

class Renderer {
  suspend fun renderToBitmaps(
    coroutineScope: CoroutineScope,
    texts: List<TextLayoutResult>,
  ): List<ImageBitmap> =
    withContext(Dispatchers.Default) {
      texts
        .map {
          coroutineScope.async {
            drawOnBitmap(TileDrawCommands(TILE_SIZE) { drawText(it, Color.Black) })
          }
        }
        .map { it.await() }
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
        drawCommands.draw
      }
    }
    return Bitmap.createBitmap(picture).asImageBitmap()

    //    val bitmap = ImageBitmap(drawCommands.tileSize.width, drawCommands.tileSize.height)
    //    CanvasDrawScope().draw(
    //      Density(1f),
    //      LayoutDirection.Ltr,
    //      Canvas(bitmap),
    //      drawCommands.tileSize.toSize(),
    //    ) {
    //      drawCommands.draw(this)
    //    }
    //    return bitmap
  }
}

data class TileDrawCommands(val tileSize: IntSize, val draw: DrawScope.() -> Unit)
