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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.example.textrenderbug.renderer.ROW_SIZE
import com.example.textrenderbug.renderer.Renderer
import com.example.textrenderbug.renderer.TextLayouter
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
  val textLayouter = remember { TextLayouter(context, density) }
  val renderer = remember { Renderer() }

  var bitmaps: List<List<ImageBitmap>> by remember { mutableStateOf(emptyList()) }
  var texts by remember { mutableStateOf(TEXTS) }
  var textLayoutResults: List<TextLayoutResult> by remember { mutableStateOf(emptyList()) }

  LaunchedEffect(texts) {
    textLayoutResults = texts.map { textLayouter.layoutText(AnnotatedString(it), ROW_SIZE.width) }
  }
  LaunchedEffect(textLayoutResults) { bitmaps = renderer.renderToBitmaps(this, textLayoutResults) }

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
        Button(onClick = { texts = listOf("Hello! ${texts.size}") + texts }) { Text("Add text") }
        Button(onClick = { texts = texts.shuffled() }) { Text("Shuffle") }
      }
      Text("First: ${texts.first().take(50)}")
    }
  }
}

private val TEXTS: List<String> =
  listOf(
    "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Nullam consequat, turpis sit amet ornare tristique, elit purus gravida massa, nec dignissim diam quam a augue. Vestibulum nec convallis magna. Interdum et malesuada fames ac ante ipsum primis in faucibus. Sed at magna id justo commodo luctus. Aliquam ac neque tortor. Vivamus in pellentesque velit. Curabitur ut nisi id quam pulvinar fermentum. Phasellus porttitor vitae odio ut commodo.",
    "Etiam vehicula eros eget ullamcorper pretium. Cras viverra enim sollicitudin erat feugiat, vitae iaculis est lobortis. Nulla sollicitudin orci id libero dapibus, non finibus quam interdum. Maecenas vitae ante tellus. Quisque non ex maximus, condimentum risus vel, vulputate leo. Mauris scelerisque molestie dolor in condimentum. Nullam purus ex, feugiat ac euismod nec, varius non sapien. Nunc et condimentum quam. Suspendisse ornare faucibus tincidunt. Nullam vel lectus lorem. Aliquam at risus id lectus rutrum semper.",
    "Duis pharetra urna quis dui mollis convallis. Integer elementum ex orci, et fermentum nunc pulvinar nec. Cras libero tellus, semper eu accumsan at, mollis eu odio. Phasellus dapibus consectetur dolor sit amet mollis. Donec convallis eleifend augue sit amet auctor. Vivamus molestie mattis dolor, at maximus est tincidunt at. Quisque consectetur gravida quam, ornare molestie nisi mollis quis. Vestibulum dolor dui, ullamcorper quis magna nec, semper mollis nulla. Sed mattis aliquet dui, eget pretium augue varius quis. Aenean vel dui sapien. Nam urna erat, iaculis ac interdum vitae, ultricies quis felis. Nam a lorem lacinia, blandit dui eget, tempus arcu.",
    "Ut et dictum arcu. Curabitur quis turpis in velit faucibus cursus nec nec arcu. Donec vel leo bibendum elit tincidunt eleifend. Sed eu auctor elit, consequat tristique ante. Curabitur tempus accumsan nibh. Aenean quis sollicitudin ante. Praesent vitae ligula vehicula, tempus sapien at, fermentum nunc. Donec viverra ultrices lectus, ut vulputate justo placerat vitae. Aliquam a commodo lacus, mollis aliquet erat. Sed risus tortor, condimentum ac auctor ut, scelerisque quis sem. Mauris non nisl quis diam aliquet sodales. Sed aliquet elit eu velit elementum consectetur. In cursus efficitur turpis. Duis tortor libero, egestas vel rutrum at, mollis sit amet mauris.",
    "Aenean eros est, varius dictum egestas eget, ornare at sem. Sed elementum semper lorem et ultricies. Ut feugiat iaculis felis, sit amet porttitor quam vulputate non. In mattis odio justo, id vulputate velit tristique id. Donec tristique, erat ut eleifend tempor, justo nunc convallis neque, in eleifend mi magna in tortor. Nam lectus metus, aliquet non sollicitudin eu, euismod a tortor. Pellentesque ut urna at metus cursus consequat. Vestibulum ante ipsum primis in faucibus orci luctus et ultrices posuere cubilia curae; Proin tristique pretium purus, ut rhoncus massa dapibus sed. Vivamus non ante at felis aliquam convallis eget a ante. Mauris porta felis ac risus malesuada porttitor. Nunc hendrerit ullamcorper semper. Etiam et felis sed purus feugiat faucibus eget nec mi. Fusce ornare eros nec commodo aliquet. Nam venenatis libero sed purus pellentesque, vel interdum nibh molestie.",
    "Aliquam nunc neque, dapibus sit amet sodales ut, malesuada eget eros. Cras sem diam, maximus sit amet nunc venenatis, fermentum hendrerit mi. Mauris pharetra nisl eu dui ornare ultrices. Quisque ut pharetra elit. Praesent faucibus id diam a pharetra. Etiam blandit ligula metus, eget congue enim lobortis in. Donec faucibus massa justo, et blandit dui tempus in. Fusce hendrerit finibus arcu, vel convallis diam pretium ut. Duis ut justo in felis maximus maximus vel nec dui. Sed laoreet velit nec sapien vestibulum scelerisque. Donec malesuada mi eu vestibulum tempor. Morbi tellus mauris, tincidunt ac neque mattis, lobortis pretium turpis. Vestibulum ante ipsum primis in faucibus orci luctus et ultrices posuere cubilia curae; Cras cursus, purus vitae scelerisque gravida, nibh magna lobortis lacus, non aliquet odio lectus malesuada turpis. Quisque tincidunt arcu elit, sit amet tempus lorem consectetur id.",
    "Praesent elementum, justo ut vehicula tristique, tellus magna varius nunc, non rhoncus est leo sit amet velit. Phasellus mattis lacus sed massa pharetra tempus. Proin non malesuada purus. Suspendisse elit ex, vestibulum nec velit ac, congue cursus felis. Sed suscipit nunc eget nisi hendrerit, eu sagittis quam egestas. Integer venenatis neque eget lectus facilisis interdum. Nulla convallis vulputate volutpat. In porta sit amet dolor vulputate vestibulum. Phasellus tincidunt orci in tempus dapibus.",
    "Integer in placerat lectus. Vestibulum cursus augue at congue tristique. Nullam congue luctus arcu, quis sodales nulla cursus sed. Integer placerat a felis id rutrum. Etiam ex purus, mollis et consectetur a, maximus sit amet arcu. Fusce mattis vehicula enim, id vehicula mi vulputate a. Aliquam erat volutpat. Aliquam eros lectus, volutpat sed nisl sed, ullamcorper sodales ante. Maecenas id fermentum lacus. Maecenas non tellus elementum, auctor urna et, molestie nisi. Integer porttitor dui non justo pharetra, rutrum ultrices ante ornare. Phasellus aliquet, lacus aliquet ultricies eleifend, magna elit ullamcorper urna, vel ultrices lorem elit ac est. Aenean vel risus efficitur, egestas odio et, viverra nisi. Duis suscipit sollicitudin libero.",
    "Cras vel lobortis purus. Suspendisse porttitor aliquam est, vel blandit felis luctus ut. Curabitur volutpat ante libero, eget dapibus magna ornare et. Aliquam at ligula dapibus, laoreet ante non, lacinia ligula. Vivamus aliquam velit urna, eu bibendum orci volutpat pharetra. Vestibulum enim nunc, sollicitudin vitae pellentesque eu, rhoncus sed dui. In quis quam in sem pellentesque efficitur et vel tellus.",
    "Nullam vestibulum sed urna sed faucibus. Cras at purus nec lacus pulvinar iaculis id ut eros. Suspendisse potenti. Aenean eu lectus vitae justo dignissim tristique quis ac velit. Vivamus quis dolor dui. Sed quis diam et sapien condimentum facilisis in eu est. Integer sit amet tellus placerat, aliquet eros ut, efficitur augue.",
    "Nam lacinia sapien erat, eget convallis nunc gravida a. Donec varius enim nec nunc posuere, ut posuere ex eleifend. Nullam condimentum vulputate facilisis. Sed condimentum, nunc eget faucibus malesuada, nisi velit congue mi, ut commodo nulla sem sed massa. Ut eleifend dignissim dignissim. Nam at ante sed sapien auctor pulvinar. Morbi rhoncus ante vitae velit tristique, sit amet tincidunt metus dapibus. Cras commodo, ipsum et laoreet viverra, massa quam aliquam arcu, at laoreet neque est hendrerit tellus. Fusce vel rhoncus felis. Etiam ultrices dui ac lacus eleifend, at elementum ex faucibus. Morbi laoreet sagittis urna pretium scelerisque.",
    "Vestibulum et ligula sed erat porttitor tincidunt. Proin convallis vestibulum venenatis. Nulla auctor lorem et felis faucibus, quis vulputate velit imperdiet. Maecenas convallis risus nunc, in commodo sem egestas id. Donec commodo id quam a rutrum. Fusce vel urna aliquet, blandit diam vitae, accumsan lectus. Integer accumsan congue leo, et dictum velit ornare id. Nam sit amet aliquam augue.",
    "Nunc bibendum laoreet tortor non fermentum. In bibendum ultricies consectetur. Etiam tempor lacus massa, vitae dictum metus iaculis ac. Vestibulum placerat semper quam sit amet vehicula. Fusce bibendum purus facilisis, consectetur dui ut, elementum nunc. Aliquam risus nisl, lobortis vitae molestie ut, tincidunt commodo tortor. Nam vel nibh ac sem bibendum aliquet eget ac augue. Proin ut venenatis nisl, vitae tempor nunc. Suspendisse ut vestibulum justo. Etiam finibus consectetur elit, non fringilla justo dapibus hendrerit. Suspendisse porta vestibulum purus, a elementum risus lobortis ut. Duis sit amet porttitor sem. Aenean malesuada mauris vitae sapien malesuada, nec volutpat nisl sodales. Pellentesque egestas rhoncus arcu. Quisque id volutpat odio.",
    "Phasellus tempor fringilla arcu, ornare rhoncus nulla. Maecenas pulvinar nec justo ultricies dignissim. Donec venenatis tincidunt libero, eu fringilla magna consectetur ac. Nunc massa dolor, posuere in arcu sit amet, rhoncus porta elit. Sed ac lectus sed tortor gravida rutrum vitae nec eros. Nullam eget tellus turpis. Pellentesque habitant morbi tristique senectus et netus et malesuada fames ac turpis egestas. Phasellus felis est, dapibus et massa quis, molestie fringilla diam. Maecenas dapibus odio ut leo pulvinar sollicitudin. Nunc varius dolor quis nulla rhoncus interdum. Sed ut ante eu justo lacinia semper vel vitae sem. Cras at vulputate metus.",
    "Curabitur vitae lectus varius, faucibus enim non, auctor ex. Praesent eu pretium mi. Duis nec eros condimentum nulla dictum venenatis. Sed accumsan mi ac odio maximus, sit amet aliquet odio sagittis. Aliquam lectus sem, tristique a elementum sit amet, aliquam ultricies arcu. Maecenas felis enim, rhoncus id nibh at, condimentum facilisis tortor. Nulla nibh neque, imperdiet vitae varius finibus, feugiat sed ligula. Ut non nisl sit amet tortor luctus pretium in sit amet diam. Morbi rhoncus et sapien non mattis. Phasellus sed diam at leo venenatis sagittis id vitae nisi. Sed eu erat facilisis, malesuada sapien id, imperdiet nisi. Cras elit lacus, auctor et placerat nec, pretium ut urna.",
    "Sed placerat pretium suscipit. Donec sed elit massa. Sed commodo feugiat felis, sit amet sodales tellus accumsan quis. Morbi massa tellus, dignissim ac est sed, vulputate tincidunt eros. Aliquam et egestas velit. Aenean elit lorem, elementum vitae pharetra ac, laoreet nec ante. Sed id tellus congue, euismod diam nec, vestibulum dui. Ut a congue turpis. Nam vestibulum semper pretium. Donec nunc augue, porta eget sagittis iaculis, malesuada nec sapien. Cras vitae purus eros. Nunc et augue aliquet, accumsan dolor nec, lobortis ligula. Fusce tristique leo feugiat, iaculis orci in, hendrerit risus.",
    "Donec rhoncus facilisis ante, sit amet pellentesque leo maximus non. Pellentesque id risus lorem. Praesent quis felis pellentesque, ullamcorper metus eu, hendrerit est. Nam non augue viverra, scelerisque erat non, venenatis nulla. Phasellus blandit felis ac lacus faucibus, vel faucibus nisl tempor. Morbi eu lobortis odio. Integer bibendum, ligula non ornare tempus, nisi risus commodo ex, quis interdum augue lacus vitae nulla. Nullam et ligula fermentum, auctor odio a, vestibulum justo. Curabitur sodales augue in velit finibus, consectetur mollis ligula viverra. Proin vel pharetra diam, ac sollicitudin leo. Sed sit amet odio massa. Etiam pulvinar at mauris at consectetur.",
    "Cras pellentesque condimentum dolor id feugiat. Nam eu euismod diam, id faucibus elit. Integer mattis ex tincidunt, dignissim sapien sed, molestie ex. Nulla facilisi. Pellentesque nec tempus massa. Nulla consequat lacus lectus, a molestie eros faucibus nec. Nullam dapibus nibh mi, sit amet vehicula metus posuere nec. Nam iaculis augue sit amet mattis auctor. Praesent lobortis sapien vel erat dignissim ultrices. Etiam eget nunc bibendum, dictum mauris non, fermentum mauris. Proin lobortis tempor pharetra.",
    "Morbi vehicula ut ex vitae lobortis. Nulla commodo eleifend ligula eu consequat. Etiam egestas sed tortor vitae pretium. Aliquam efficitur commodo tortor, ac consectetur justo bibendum eu. Maecenas ligula justo, fermentum ut lectus id, malesuada vulputate dolor. Duis maximus vulputate augue vitae pharetra. Aliquam eget pharetra metus, id laoreet augue. Duis sed felis in ipsum sagittis egestas. Etiam congue orci sit amet metus imperdiet blandit. Nam in risus cursus, vestibulum est in, pharetra augue.",
    "Nunc et nisi non neque vestibulum rutrum. Nullam ullamcorper nulla nec nulla aliquam tempor. Vivamus in lacus molestie, faucibus urna id, vehicula tortor. Vivamus id ultricies mi. Pellentesque lorem odio, euismod eu orci vitae, hendrerit placerat nibh. Ut a arcu mi. Sed aliquam tincidunt molestie. Curabitur ultrices consequat massa, nec pulvinar est varius eget. Ut egestas bibendum mi, in feugiat lacus faucibus nec. Ut et rutrum lorem, id ullamcorper urna. Curabitur sagittis tincidunt felis eu ullamcorper. Mauris sed vestibulum tortor.",
    "Morbi vulputate felis sem, id fringilla risus gravida vitae. Cras vel massa et est sodales eleifend. Mauris sit amet lobortis nibh, at rhoncus quam. Suspendisse quis est id mauris blandit luctus. Donec vestibulum, turpis id vestibulum aliquet, sem nulla viverra arcu, et mollis nisi neque vel risus. Mauris sagittis neque eros, non porta magna tempus a. Proin scelerisque orci eget tortor dictum commodo. In elit risus, euismod vel diam eu, venenatis consequat felis. Etiam hendrerit efficitur elit, ac dignissim elit vehicula non. Sed gravida tortor eu sapien consequat, at tincidunt nisl blandit. Nunc ac mauris ullamcorper, feugiat leo id, iaculis orci. Maecenas efficitur ac enim vitae ultricies. Nunc facilisis, nulla eget varius pharetra, odio magna interdum orci, a tempus quam ligula ut augue. Sed finibus mauris vel augue scelerisque aliquam.",
    "Curabitur blandit, ipsum in finibus fermentum, diam turpis sollicitudin purus, et lacinia ante eros sit amet arcu. Sed eu mi quis mauris tincidunt lobortis. Sed ante nisl, eleifend at neque ut, vehicula viverra nunc. Praesent vestibulum sagittis dolor nec auctor. Phasellus tempor ante vitae velit consectetur, eu eleifend neque faucibus. Morbi nisi purus, dictum vel velit non, semper laoreet ex. Curabitur vel ante orci.",
    "Etiam scelerisque velit sed congue aliquet. Curabitur accumsan lacinia ultrices. In tincidunt elit eu cursus posuere. Donec et porta sapien. Donec at sapien non neque egestas lacinia. Maecenas ultrices mauris nibh. Morbi scelerisque eget ligula vitae vulputate. Cras condimentum ultricies est, vel dignissim mauris varius ut. Vestibulum venenatis vitae sapien a pharetra. Ut a pharetra sem.",
    "Donec nisi tellus, feugiat eu finibus non, auctor laoreet mi. Donec ante felis, commodo ac libero id, fermentum egestas lectus. Fusce fermentum sapien non tellus sollicitudin, vitae mattis libero eleifend. Proin euismod eget nunc quis congue. In commodo purus ac mi vulputate gravida. Fusce at ligula ultrices, sollicitudin urna a, congue odio. Curabitur id erat non metus sagittis facilisis sed nec odio. Nunc ullamcorper nibh quis suscipit congue. Integer bibendum justo eleifend ex varius vehicula. Nulla luctus dui ut ex consectetur commodo. Sed at nulla lacinia, vestibulum elit sed, viverra enim. Mauris eget odio odio.",
    "Vivamus id pulvinar libero. Mauris blandit pretium massa, in eleifend nisl tempus ac. Proin et risus et nisl egestas volutpat id id orci. Proin nisi diam, tempor vel quam eu, eleifend semper lacus. Aliquam erat volutpat. Nam placerat lectus urna, nec venenatis nulla molestie eget. In sodales lacus eget tristique iaculis. Vivamus consectetur, nisl id faucibus mattis, orci diam convallis ipsum, ac mattis tellus urna non diam. Donec a ligula vehicula, porttitor magna ut, scelerisque risus. Etiam pellentesque tincidunt quam vitae iaculis. Class aptent taciti sociosqu ad litora torquent per conubia nostra, per inceptos himenaeos. Integer eu massa ultrices magna ultricies mattis. Maecenas euismod, diam sed auctor sagittis, elit libero tincidunt lectus, in vestibulum massa ex non orci. Suspendisse ex erat, mattis ac libero vitae, pulvinar venenatis turpis.",
    "Ut vestibulum rutrum commodo. Vestibulum elementum justo erat. Donec vitae erat ullamcorper, tincidunt augue ut, sollicitudin dolor. Donec maximus eros sed erat consectetur posuere. Aliquam tristique, metus eu sodales congue, nisl nibh ullamcorper sapien, eget volutpat tortor ex eu justo. Pellentesque at ornare tortor, et vestibulum purus. Praesent sit amet eros nibh. Pellentesque quis dictum dui. Nam volutpat enim ut augue rutrum, vitae dictum metus finibus. Cras eleifend neque tellus, et feugiat velit semper sed. Nam purus tellus, auctor eget dui non, mollis ullamcorper libero. Ut enim erat, accumsan quis condimentum aliquet, dictum id lectus. Nunc suscipit ac sem sit amet bibendum. Aenean venenatis, nisi in interdum ultrices, diam ligula aliquam diam, id tincidunt lectus quam quis nulla. Quisque magna lectus, efficitur sed arcu sit amet, elementum hendrerit metus. Suspendisse potenti.",
    "Integer imperdiet luctus fermentum. Proin venenatis, urna faucibus consectetur porttitor, eros velit dictum sem, ut fringilla purus urna in turpis. Integer suscipit, odio ac tempor porttitor, quam ante bibendum orci, eu tincidunt nisl nunc at nulla. Phasellus semper sollicitudin nibh nec consequat. Integer id neque et arcu ultrices faucibus non condimentum elit. Ut imperdiet ante ac accumsan vestibulum. Morbi posuere tincidunt felis vitae sodales. Donec a pretium libero. Duis mauris libero, mollis a dignissim ac, hendrerit vitae metus. Aenean nec libero at augue consectetur lobortis hendrerit eu magna. Curabitur porta faucibus consequat. Praesent maximus suscipit leo, sit amet eleifend ex porta a. Vivamus lacinia tellus ultrices, dictum eros ut, tempor metus. Mauris in massa arcu. Nullam non mi nibh. Integer ullamcorper et elit sed venenatis.",
    "Suspendisse consectetur, neque sit amet consequat pulvinar, justo ex ultrices eros, sed fermentum libero lacus eu nunc. Donec sed purus nulla. Sed consectetur urna eu posuere varius. Vestibulum dignissim accumsan fermentum. Duis dapibus, nisi quis euismod sagittis, lorem dui dapibus nisi, non lacinia nisl purus vel tellus. Fusce et ex condimentum, porttitor odio ac, commodo erat. Curabitur eu aliquam magna, sed sodales nulla. Praesent at molestie tortor, convallis finibus felis. Vivamus vehicula varius tellus, ut laoreet nisl feugiat eget. Cras volutpat odio in nulla scelerisque sodales. Curabitur at tincidunt mi. Mauris tincidunt neque elit, quis imperdiet mauris pulvinar ac. Integer aliquet viverra est, eu ornare ante. Vestibulum sagittis aliquet risus, ut porta ipsum euismod vitae. Suspendisse ultrices nisl sed orci hendrerit pulvinar. Pellentesque malesuada lobortis erat at maximus.",
    "Nulla facilisi. Cras rhoncus odio purus, nec suscipit velit luctus nec. Mauris porta tellus malesuada sem finibus suscipit. Maecenas in consequat dui. Nam vitae nunc eu enim vehicula consequat. Cras dignissim eget purus accumsan dictum. Nam posuere mattis malesuada. Phasellus pulvinar mauris eget feugiat pretium. Suspendisse potenti. Duis congue erat ut sodales consectetur. Duis porta sem sed mi ullamcorper, in congue nibh ullamcorper. Phasellus condimentum erat turpis, sed faucibus mauris interdum vitae.",
    "Fusce sit amet gravida quam. Pellentesque placerat dictum tristique. Aliquam eros libero, porta et tortor eget, interdum consequat quam. Nunc ac hendrerit orci. Cras semper convallis leo rutrum lacinia. Vivamus auctor ex quis semper sagittis. Etiam at turpis vulputate felis iaculis sagittis. Aliquam vel fermentum dui.",
  )
