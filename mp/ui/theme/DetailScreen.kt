package com.example.mp.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mp.data.Equipment
import androidx.compose.ui.platform.LocalContext
import com.example.mp.data.PhotoHelper
import androidx.compose.foundation.verticalScroll

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    equipment: Equipment,
    onBack: () -> Unit,
    onShowMap: () -> Unit,
    onShowPhoto: () -> Unit

) {
    val context = LocalContext.current
    val hasPhoto =
        PhotoHelper.hasPhoto(context, equipment.svgId)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(equipment.kks.ifEmpty { equipment.extraCode }) },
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
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())  // ← вот здесь прокрутка
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DetailRow(label = "KKS код", value = equipment.kks)
                    HorizontalDivider()
                    DetailRow(label = "Доп. код", value = equipment.extraCode)
                    HorizontalDivider()
                    DetailRow(label = "Название", value = equipment.name)
                    HorizontalDivider()
                    DetailRow(label = "Управление", value = equipment.control)
                    HorizontalDivider()
                    DetailRow(label = "Запитано от", value = equipment.powerFrom)
                    HorizontalDivider()
                    DetailRow(label = "Двигатель (кВт)", value = equipment.motor)
                    HorizontalDivider()
                    DetailRow(label = "Местоположение", value = equipment.location)
                }
            }

            Button(
                onClick = { onShowMap() },
                modifier = Modifier.fillMaxWidth(),

                ) {
                Text("🗺️ Показать на карте")
            }
            if (hasPhoto) {
                Button(
                    onClick = { onShowPhoto() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text("📷 Фото задвижки")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

    }}
@Composable
fun DetailRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value.ifEmpty { "—" }.let { if (it == "nan") "—" else it },
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
    }
}