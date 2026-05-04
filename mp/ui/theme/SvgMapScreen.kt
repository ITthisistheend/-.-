package com.example.mp.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import android.webkit.WebView
import com.example.mp.data.Equipment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SvgMapScreen(
    equipment: Equipment? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var svgContent by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var found by remember { mutableStateOf(false) }

    val targetSvgId = equipment?.svgId?.trim()?.lowercase()

    // 1. Определяем имя файла карты
    val mapFile = equipment?.mapFile?.ifBlank { "floor_0m.svg" } ?: "floor_0m.svg"

    LaunchedEffect(mapFile, targetSvgId) {
        isLoading = true
        errorMessage = null
        try {
            val result = withContext(Dispatchers.IO) {
                val raw = context.assets.open(mapFile)
                    .bufferedReader(Charsets.UTF_8).readText()
                val idFound = !targetSvgId.isNullOrBlank() &&
                        targetSvgId != "nan" &&
                        raw.contains("id=\"$targetSvgId\"")
                Pair(raw, idFound)
            }
            val (raw, idFound) = result
            found = idFound
            svgContent = if (idFound) {
                withContext(Dispatchers.Default) {
                    highlightElement(raw, targetSvgId!!)
                }
            } else raw
        } catch (e: Exception) {
            errorMessage = e.message
        }
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        equipment?.location?.let { " $it" } // Надпись отметки
                            ?: "Схема расположения"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when {
                isLoading -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Загрузка карты...")
                    }
                }

                errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Ошибка:",
                            color = Color.Red,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            errorMessage ?: "",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                svgContent != null -> {
                    // WebView — самый надёжный способ показать SVG
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.apply {
                                    javaScriptEnabled = true
                                    builtInZoomControls = true
                                    displayZoomControls = false
                                    useWideViewPort = true
                                    loadWithOverviewMode = true
                                    setSupportZoom(true)
                                }
                                setBackgroundColor(
                                    android.graphics.Color.WHITE
                                )
                            }
                        },
                        update = { webView ->
                            val html = buildHtml(svgContent!!, targetSvgId)
                            webView.loadDataWithBaseURL(
                                null, html, "text/html", "UTF-8", null
                            )
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Статус найдено/не найдено
                    equipment?.let { eq ->
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(16.dp)
                                .fillMaxWidth(0.9f),
                            color = if (found) Color(0xFF2E7D32)
                            else Color(0xFFB71C1C),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text(
                                text = if (found)
                                    "✓ ${eq.extraCode} — найдена на карте"
                                else
                                    "⚠ ${eq.extraCode} — не на этой отметке",
                                modifier = Modifier.padding(16.dp, 10.dp),
                                color = Color.White,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

fun buildHtml(svgContent: String, targetId: String?): String {
    // JavaScript для авто-прокрутки к найденному элементу
    val scrollScript = if (targetId != null) """
        <script>
        window.onload = function() {
            var el = document.getElementById('$targetId');
            if (el) {
                el.scrollIntoView({behavior: 'smooth', block: 'center'});
            }
        };
        </script>
    """ else ""

    return """
        <!DOCTYPE html>
        <html>
        <head>
        <meta name="viewport" content="width=device-width, initial-scale=0.2, 
              minimum-scale=0.1, maximum-scale=10.0, user-scalable=yes">
        <style>
            * { margin: 0; padding: 0; box-sizing: border-box; }
            body { background: #ffffff; }
            svg { 
                width: 100%; 
                height: auto; 
                display: block;
            }
        </style>
        $scrollScript
        </head>
        <body>
        $svgContent
        </body>
        </html>
    """.trimIndent()
}

fun highlightElement(svgContent: String, targetId: String): String {
    // Ищем открывающий тег, который содержит id="targetId"
    // Учитываем, что id может быть в кавычках или без, и что вокруг могут быть другие атрибуты
    val regex = Regex("""(<[a-zA-Z][^>]*?\sid\s*=\s*['"]$targetId['"][^>]*?)(/?>)""", RegexOption.IGNORE_CASE)

    val result = regex.replace(svgContent) { match ->
        val openingTag = match.groupValues[1]
        val closing = match.groupValues[2]

        // Если внутри тега уже есть style, дополним его, иначе добавим новый
        val styleAttribute = """style="fill:#FFD700 !important; stroke:#FF4500 !important; stroke-width:3 !important; filter:drop-shadow(0 0 10px #FF4500)""""

        if (openingTag.contains("style=")) {
            // Заменяем существующий style на наш (упрощённо)
            openingTag.replace(Regex("""style\s*=\s*['"][^'"]*['"]"""), styleAttribute) + closing
        } else {
            // Добавляем style перед закрывающей скобкой
            "$openingTag $styleAttribute$closing"
        }
    }

    return if (result != svgContent) result else {
        // Если не нашли по атрибуту id, попробуем найти id внутри <g> с этим id и подсветить вложенные примитивы
        // Это страховочный вариант, если целевой элемент – группа
        val groupRegex = Regex("""(<g[^>]*?\sid\s*=\s*['"]$targetId['"][^>]*?>)""", RegexOption.IGNORE_CASE)
        groupRegex.replace(svgContent) { match ->
            match.value + """<style>#$targetId * { fill:#FF8C00 !important; stroke:#FF4500 !important; stroke-width:3 !important; filter:drop-shadow(0 0 10px #FF4500); }</style>"""
        }
    }
}