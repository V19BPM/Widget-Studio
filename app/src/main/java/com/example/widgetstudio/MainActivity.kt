package com.example.widgetstudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(Modifier.fillMaxSize()) { App() }
            }
        }
    }
}

@Composable
fun App() {
    val docs = remember { mutableStateListOf<Doc>() }
    var open by remember { mutableStateOf<Doc?>(null) }
    val cur = open
    if (cur == null) {
        Home(
            docs = docs,
            onOpen = { open = it },
            onNew = { val d = Doc("Widget ${docs.size + 1}"); docs.add(d); open = d }
        )
    } else {
        BackHandler { open = null }
        Editor(cur) { open = null }
    }
}

@Composable
fun Home(docs: MutableList<Doc>, onOpen: (Doc) -> Unit, onNew: () -> Unit) {
    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onNew) { Text("+ Widget baru") }
        }
    ) { pad ->
        Column(Modifier.padding(pad).statusBarsPadding().padding(16.dp)) {
            Text("Widget Studio", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))
            if (docs.isEmpty()) {
                Text("Belum ada widget. Ketuk tombol di bawah untuk membuat.")
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(docs) { d ->
                    Card(onClick = { onOpen(d) }, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.padding(16.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(d.name, style = MaterialTheme.typography.titleMedium)
                                Text("${d.els.size} elemen")
                            }
                            TextButton(onClick = { docs.remove(d) }) { Text("Hapus") }
                        }
                    }
                }
            }
        }
    }
}
