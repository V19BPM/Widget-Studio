package com.example.widgetstudio

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color

enum class Kind { TEXT, RECT, CIRCLE }

// Posisi dan ukuran dalam satuan dp
class El(val kind: Kind) {
    var x by mutableStateOf(20f)
    var y by mutableStateOf(20f)
    var size by mutableStateOf(48f)
    var color by mutableStateOf(Color.White)
    var text by mutableStateOf("Teks")
}

class Doc(name: String) {
    var name by mutableStateOf(name)
    var bg by mutableStateOf(Color(0xFF1E1E2E))
    val els = mutableStateListOf<El>()
}
