package com.example.textrenderbug

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.textrenderbug.renderer.RenderViewModel
import com.example.textrenderbug.ui.theme.TextRenderBugTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      TextRenderBugTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
          RenderText(modifier = Modifier.padding(padding))
        }
      }
    }
  }
}

@Composable
fun RenderText(modifier: Modifier) {
  val context = LocalContext.current
  val density = LocalDensity.current
  val scope = rememberCoroutineScope()
  val viewModel = remember { RenderViewModel(scope, context.applicationContext, density) }

  val texts: List<String> by viewModel.inputFlow.collectAsState()
  val bitmaps: List<List<ImageBitmap>> by viewModel.renderResultFlow.collectAsState()

  Box(modifier = modifier) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
      items(bitmaps) { rowBitmaps ->
        Row {
          rowBitmaps.forEach { bitmap ->
            Image(
              bitmap = bitmap,
              contentDescription = null,
              modifier =
                Modifier.border(0.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = .3f)),
            )
          }
        }
      }
    }

    Column(
      modifier = Modifier.padding(16.dp).align(Alignment.TopEnd),
      horizontalAlignment = Alignment.End,
    ) {
      Text("Text rendering test", style = MaterialTheme.typography.displayMedium)
      Text("Paragraphs: ${texts.size}")
      Row {
        Button(onClick = { viewModel.inputFlow.value = listOf("Hello! ${texts.size}") + texts }) {
          Text("Add text")
        }
        Button(onClick = { viewModel.inputFlow.value = texts.shuffled() }) { Text("Shuffle") }
      }
      Text("First: ${texts.first().take(50)}")
    }
  }
}
