package com.abt.academy.ui

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.abt.academy.data.AppDatabase
import com.abt.academy.data.WordEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class MainActivity : ComponentActivity() {
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
            }
        }

        val db = AppDatabase.get(this)
        val dao = db.wordDao()

        lifecycleScope.launch(Dispatchers.IO) {
            if (dao.count() == 0) {
                dao.insertAll(
                    listOf(
                        WordEntity(eng = "Letter", ara = "رسالة / حرف", level = "سهل"),
                        WordEntity(eng = "Compile", ara = "يترجم الكود", level = "متوسط"),
                        WordEntity(eng = "Reliable", ara = "موثوق", level = "صعب")
                    )
                )
            }
        }

        setContent {
            val words by dao.observeAll().collectAsState(initial = emptyList())
            MaterialTheme {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    Text("Abt Academy Pro", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(12.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(words, key = { it.id }) { word ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(word.eng, style = MaterialTheme.typography.titleMedium)
                                        Text(word.ara, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    Row {
                                        Button(onClick = {
                                            tts?.speak(word.eng, TextToSpeech.QUEUE_FLUSH, null, "w_${word.id}")
                                        }) { Text("نطق") }
                                        Spacer(Modifier.width(6.dp))
                                        Button(onClick = {
                                            lifecycleScope.launch(Dispatchers.IO) {
                                                withContext(Dispatchers.IO) {
                                                    dao.update(word.copy(isFavorite = !word.isFavorite))
                                                }
                                            }
                                        }) { Text(if (word.isFavorite) "★" else "☆") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
