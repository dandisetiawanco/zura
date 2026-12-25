package com.ngoprek.zura.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ngoprek.zura.ui.components.FloatingCard
import com.ngoprek.zura.ui.components.SheetButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun LicenseReader(close: () -> Unit) {
    val assets = LocalContext.current.assets
    val paragraphs by produceState<List<String>>(emptyList(), assets) {
        value = withContext(Dispatchers.IO) {
            listOf("LICENSE", "THIRD_PARTY_NOTICES.md").flatMap { name ->
                try {
                    listOf(name) + assets.open("licenses/$name").bufferedReader().use { it.readText() }
                        .split("\n\n").filter(String::isNotBlank)
                } catch (_: java.io.IOException) {
                    listOf("Unable to load $name")
                }
            }
        }
    }
    FloatingCard(onDismiss = close, title = "Open source licenses",
        subtitle = "ZURA by Ngoprek Digital · Based on NepTune",
        actions = { SheetButton("Close", close) }) {
        LazyColumn(Modifier.fillMaxWidth().heightIn(max = 480.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(paragraphs.size) { index ->
                Text(paragraphs[index], style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
