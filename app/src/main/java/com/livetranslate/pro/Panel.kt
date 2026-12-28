package com.livetranslate.pro

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation

@Composable
fun Panel(running: Boolean) {
    val context = LocalContext.current
    val cfg = remember { Cfg(context) }
    var version by remember { mutableIntStateOf(0) }
    val lines by Captions.lines.collectAsState()
    val status by Captions.status.collectAsState()
    fun put(k: String, v: Any) { cfg.put(k, v); version++ }
    key(version) {
        Column {
            Text(status)
            var apiKey by remember { mutableStateOf(cfg.s("key")) }
            var result by remember { mutableStateOf("") }
            OutlinedTextField(apiKey, { apiKey = it.trim(); cfg.put("key", apiKey); result = "" },
                Modifier.fillMaxWidth(), label = { Text("مفتاح Gemini API") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(), enabled = !running)
            Button({ result = "جارٍ الفحص…"; checkKey(cfg) { result = it } }, enabled = !running) {
                Text("فحص المفتاح")
            }
            Text(result)
            listOf("model" to "النموذج / Model", "lang" to "لغة الترجمة / Target (ar, en, tr…)",
                "context" to "السياق / Context", "glossary" to "المصطلحات / Glossary", "style" to "الأسلوب / Style"
            ).forEach { (k, label) ->
                val d = when (k) { "model" -> "gemini-4-live-translate"; "lang" -> "ar"; else -> "" }
                var text by remember { mutableStateOf(cfg.s(k, d)) }
                OutlinedTextField(text, { text = it; cfg.put(k, it.trim()) }, Modifier.fillMaxWidth(),
                    label = { Text(label) }, enabled = !running)
            }
            listOf(Triple("dub", "دبلجة صوتية / Dubbing", false),
                Triple("echoLang", "ترديد اللغة الهدف / Echo target", false)
            ).forEach { (k, label, d) ->
                Row {
                    Text(label, Modifier.weight(1f))
                    Switch(cfg.b(k, d), { put(k, it) }, enabled = !running)
                }
            }
            listOf(Triple("size", "الخط / Font", 12f..32f), Triple("alpha", "الخلفية / Opacity", 0f..1f)
            ).forEach { (k, label, range) ->
                var value by remember { mutableFloatStateOf(cfg.f(k, mapOf("size" to 18f, "alpha" to .7f, "lines" to 2f)[k]!!)) }
                Text("$label: ${"%.1f".format(value)}")
                Slider(value, { value = it; cfg.put(k, it) }, valueRange = range, enabled = !running)
            }
            Row {
                TextButton({
                    val text = Captions.lines.value.joinToString("\n\n") { "${it.original}\n${it.translated}" }
                    context.startActivity(Intent.createChooser(
                        Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), null))
                }) { Text("تصدير / Export") }
                TextButton({ Captions.lines.value = emptyList() }) { Text("مسح / Clear") }
            }
            lines.takeLast(20).forEach { Text("${it.original}\n${it.translated}\n") }
        }
    }
}
