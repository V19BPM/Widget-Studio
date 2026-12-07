package com.example.widgetstudio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val palette = listOf(
    Color.White, Color(0xFFFF6B6B), Color(0xFFFFD93D),
    Color(0xFF6BCB77), Color(0xFF4D96FF), Color(0xFFB983FF), Color.Black
)

@Composable
fun Editor(doc: Doc, onBack: () -> Unit) {
    var sel by remember { mutableStateOf<El?>(null) }
    val d = LocalDensity.current.density

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("‹ Kembali") }
            Text(doc.name, style = MaterialTheme.typography.titleMedium)
        }

        // Kanvas
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                Modifier.size(320.dp, 160.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(doc.bg)
                    .pointerInput(Unit) { detectTapGestures { sel = null } }
            ) {
                doc.els.forEach { e -> ElView(e, e === sel, d) { sel = e } }
            }
        }

        // Panel properti
        Surface(tonalElevation = 3.dp, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = { val e = El(Kind.TEXT); doc.els.add(e); sel = e }) { Text("Teks") }
                    FilledTonalButton(onClick = { val e = El(Kind.RECT); doc.els.add(e); sel = e }) { Text("Kotak") }
                    FilledTonalButton(onClick = { val e = El(Kind.CIRCLE); doc.els.add(e); sel = e }) { Text("Lingkaran") }
                }
                val s = sel
                if (s == null) {
                    Text("Ketuk elemen untuk mengedit, seret untuk memindah.")
                } else {
                    if (s.kind == Kind.TEXT) {
                        OutlinedTextField(
                            value = s.text, onValueChange = { s.text = it },
                            label = { Text("Isi teks") }, singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Text("Ukuran")
                    Slider(value = s.size, onValueChange = { s.size = it }, valueRange = 12f..140f)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        palette.forEach { c ->
                            Box(
                                Modifier.size(32.dp).clip(CircleShape).background(c)
                                    .border(if (s.color == c) 3.dp else 1.dp, Color.Gray, CircleShape)
                                    .clickable { s.color = c }
                            )
                        }
                    }
                    TextButton(onClick = { doc.els.remove(s); sel = null }) { Text("Hapus elemen") }
                }
            }
        }
    }
}

@Composable
fun ElView(e: El, selected: Boolean, d: Float, onSelect: () -> Unit) {
    val m = Modifier
        .offset { IntOffset((e.x * d).roundToInt(), (e.y * d).roundToInt()) }
        .pointerInput(e) {
            detectDragGestures(onDragStart = { onSelect() }) { change, drag ->
                change.consume()
                e.x += drag.x / d
                e.y += drag.y / d
            }
        }
        .pointerInput(e) { detectTapGestures { onSelect() } }
        .then(if (selected) Modifier.border(1.dp, Color.Cyan) else Modifier)
    when (e.kind) {
        Kind.TEXT -> Text(e.text, color = e.color, fontSize = e.size.sp, modifier = m)
        Kind.RECT -> Box(m.size(e.size.dp).background(e.color, RoundedCornerShape(10.dp)))
        Kind.CIRCLE -> Box(m.size(e.size.dp).background(e.color, CircleShape))
    }
}
