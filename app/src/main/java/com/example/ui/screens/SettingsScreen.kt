package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.*
import com.example.ui.translations.TranslationProvider
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*


@Composable
fun SettingsScreen(
    viewModel: WalletViewModel,
    modifier: Modifier = Modifier
) {
    val startOfWeek by viewModel.startOfWeek.collectAsStateWithLifecycle()
    val finMonthDay by viewModel.financialMonthStartDay.collectAsStateWithLifecycle()
    val pushNotif by viewModel.pushNotificationsEnabled.collectAsStateWithLifecycle()
    val budgetOn by viewModel.budgetModuleEnabled.collectAsStateWithLifecycle()
    val goalsOn by viewModel.goalsModuleEnabled.collectAsStateWithLifecycle()
    val reportsOn by viewModel.reportsModuleEnabled.collectAsStateWithLifecycle()
    val catOn by viewModel.categoriesModuleEnabled.collectAsStateWithLifecycle()
    val planningOn by viewModel.planningModuleEnabled.collectAsStateWithLifecycle()
    val exportOn by viewModel.exportModuleEnabled.collectAsStateWithLifecycle()
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()
    val theme by viewModel.appTheme.collectAsStateWithLifecycle()
    val showBudgieTip by viewModel.showBudgieTip.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // A. CALENDARIO E PERIODI
        Text(
            text = "CALENDARIO E PERIODI".t(language),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = Color.Gray
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Inizio settimana
                Column {
                    Text("Inizio Settimana".t(language), fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val daysList = listOf("Lunedì", "Martedì", "Mercoledì", "Giovedì", "Venerdì", "Sabato", "Domenica")
                        daysList.forEach { fullName ->
                            val initial = when (fullName) {
                                "Lunedì" -> when (language) {
                                    "English" -> "M"
                                    "Español" -> "L"
                                    "Català" -> "Dl"
                                    "Français" -> "L"
                                    "Deutsch" -> "M"
                                    else -> "L"
                                }
                                "Martedì" -> when (language) {
                                    "English" -> "T"
                                    "Español" -> "M"
                                    "Català" -> "Dt"
                                    "Français" -> "M"
                                    "Deutsch" -> "D"
                                    else -> "M"
                                }
                                "Mercoledì" -> when (language) {
                                    "English" -> "W"
                                    "Español" -> "X"
                                    "Català" -> "Dc"
                                    "Français" -> "M"
                                    "Deutsch" -> "M"
                                    else -> "M"
                                }
                                "Giovedì" -> when (language) {
                                    "English" -> "T"
                                    "Español" -> "J"
                                    "Català" -> "Dj"
                                    "Français" -> "J"
                                    "Deutsch" -> "D"
                                    else -> "G"
                                }
                                "Venerdì" -> when (language) {
                                    "English" -> "F"
                                    "Español" -> "V"
                                    "Català" -> "Dv"
                                    "Français" -> "V"
                                    "Deutsch" -> "F"
                                    else -> "V"
                                }
                                "Sabato" -> when (language) {
                                    "English" -> "S"
                                    "Español" -> "S"
                                    "Català" -> "Ds"
                                    "Français" -> "S"
                                    "Deutsch" -> "S"
                                    else -> "S"
                                }
                                "Domenica" -> when (language) {
                                    "English" -> "S"
                                    "Español" -> "D"
                                    "Català" -> "Dg"
                                    "Français" -> "D"
                                    "Deutsch" -> "S"
                                    else -> "D"
                                }
                                else -> ""
                            }
                            val isSelected = startOfWeek == fullName
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary 
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .clickable { viewModel.setStartOfWeek(fullName) }
                                    .testTag("day_button_" + fullName),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initial,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }

                HorizontalDivider()

                // Mese Finanziario
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Mese Finanziario (Giorno Inizio)".t(language), fontWeight = FontWeight.Bold)
                        Text(finMonthDay.toString(), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = finMonthDay.toFloat(),
                        onValueChange = { viewModel.setFinancialMonthStartDay(it.toInt()) },
                        valueRange = 1f..31f,
                        steps = 30
                    )
                    Text(
                        "Il ciclo mensile terminerà automaticamente il giorno precedente a quello selezionato.".t(language),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.Gray
                    )
                }
            }
        }

        // B. COMUNICAZIONE
        Text(
            text = "COMUNICAZIONE".t(language),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = Color.Gray
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Notifiche Push".t(language), fontWeight = FontWeight.Bold)
                    Text("Rimani aggiornato sulle tue spese in tempo reale.".t(language), style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                }
                Switch(checked = pushNotif, onCheckedChange = { viewModel.setPushNotificationsEnabled(it) })
            }
        }

        // C. PERSONALIZZAZIONE FUNZIONI
        Text(
            text = "PERSONALIZZAZIONE FUNZIONI".t(language),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FunctionSettingRow("Modulo Budget".t(language), budgetOn) { viewModel.toggleBudgetModule(it) }
                HorizontalDivider()
                FunctionSettingRow("Modulo Obiettivi".t(language), goalsOn) { viewModel.toggleGoalsModule(it) }
                HorizontalDivider()
                FunctionSettingRow("Modulo Report".t(language), reportsOn) { viewModel.toggleReportsModule(it) }
                HorizontalDivider()
                FunctionSettingRow("Modulo Pianificazione".t(language), planningOn) { viewModel.togglePlanningModule(it) }
                HorizontalDivider()
                FunctionSettingRow("Modulo Esportazione".t(language), exportOn) { viewModel.toggleExportModule(it) }
                HorizontalDivider()
                FunctionSettingRow("Andamento Finanziario".t(language), showBudgieTip) { viewModel.setShowBudgieTip(it) }
            }
        }

        // D. GENERALE
        Text(
            text = "GENERALE".t(language),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Lingua
                var showLanguageDialog by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showLanguageDialog = true },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Lingua".t(language), fontWeight = FontWeight.Bold)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (language == "Català") {
                            Image(
                                painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.img_flag_catalonia),
                                contentDescription = "Catalonia Flag",
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )
                        } else {
                            val flag = when (language) {
                                "Italiano" -> "🇮🇹"
                                "English" -> "🇬🇧"
                                "Español" -> "🇪🇸"
                                "Français" -> "🇫🇷"
                                "Deutsch" -> "🇩🇪"
                                else -> ""
                            }
                            if (flag.isNotEmpty()) Text(flag, fontSize = 16.sp)
                        }
                        Text(language, color = Color.Gray)
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                    }
                }

                if (showLanguageDialog) {
                    AlertDialog(
                        onDismissRequest = { showLanguageDialog = false },
                        title = { Text("Seleziona la lingua dell'applicazione:".t(language)) },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Italiano", "English", "Español", "Català", "Français", "Deutsch").forEach { lang ->
                                    val isSelected = language == lang
                                    TextButton(
                                        onClick = {
                                            viewModel.setAppLanguage(lang)
                                            showLanguageDialog = false
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.textButtonColors(
                                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f) else Color.Transparent
                                        )
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            if (lang == "Català") {
                                                Image(
                                                    painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.img_flag_catalonia),
                                                    contentDescription = "Catalonia Flag",
                                                    modifier = Modifier
                                                        .size(22.dp)
                                                        .clip(RoundedCornerShape(3.dp)),
                                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                                )
                                            } else {
                                                val flag = when(lang) {
                                                    "Italiano" -> "🇮🇹"
                                                    "English" -> "🇬🇧"
                                                    "Español" -> "🇪🇸"
                                                    "Français" -> "🇫🇷"
                                                    "Deutsch" -> "🇩🇪"
                                                    else -> ""
                                                }
                                                Text(flag, fontSize = 18.sp)
                                            }
                                            Text(
                                                text = lang,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showLanguageDialog = false }) {
                                Text("Chiudi".t(language))
                            }
                        }
                    )
                }

                HorizontalDivider()

                // Valuta
                val currencyCode by viewModel.currencyCode.collectAsStateWithLifecycle()
                val currencySymbol by viewModel.currencySymbol.collectAsStateWithLifecycle()
                var showCurrencyDialog by remember { mutableStateOf(false) }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCurrencyDialog = true },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Valuta".t(language), fontWeight = FontWeight.Bold)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val currentCurr = supportedCurrencies.find { it.code == currencyCode }
                        if (currentCurr != null) {
                            Text(currentCurr.flag, fontSize = 16.sp)
                            Text("${currentCurr.symbol} (${currentCurr.code})", color = Color.Gray)
                        } else {
                            Text("$currencySymbol ($currencyCode)", color = Color.Gray)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                    }
                }

                if (showCurrencyDialog) {
                    AlertDialog(
                        onDismissRequest = { showCurrencyDialog = false },
                        title = { Text("Seleziona la valuta dell'applicazione:".t(language)) },
                        text = {
                            Column(
                                modifier = Modifier
                                    .heightIn(max = 360.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                supportedCurrencies.forEach { curr ->
                                    val isSelected = currencyCode == curr.code
                                    TextButton(
                                        onClick = {
                                            viewModel.setCurrency(curr.code, curr.symbol)
                                            showCurrencyDialog = false
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.textButtonColors(
                                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f) else Color.Transparent
                                        )
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(curr.flag, fontSize = 18.sp)
                                            Text(
                                                text = "${curr.symbol} - ${curr.name} (${curr.code})",
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showCurrencyDialog = false }) {
                                Text("Chiudi".t(language))
                            }
                        }
                    )
                }

                HorizontalDivider()

                // Tema
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.setAppTheme(if (theme == "Chiaro") "Scuro" else "Chiaro")
                        },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Tema".t(language), fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val themeLabel = if (theme == "Chiaro") "Chiaro".t(language) else "Scuro".t(language)
                        Text(themeLabel, color = Color.Gray)
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // E. ZONA DI PERICOLO
        var showResetConfirmationDialog by remember { mutableStateOf(false) }

        Text(
            text = "ZONA DI PERICOLO".t(language),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.error
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showResetConfirmationDialog = true }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ripristina Dati".t(language),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "Cancella tutti i dati salvati e riavvia l'onboarding.".t(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.DeleteForever,
                        contentDescription = "Reset",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        if (showResetConfirmationDialog) {
            AlertDialog(
                onDismissRequest = { showResetConfirmationDialog = false },
                title = { Text("Sei sicuro di voler resettare?".t(language)) },
                text = { Text("Questa operazione cancellerà tutti i conti, transazioni, budget e impostazioni. Non è possibile annullare questa azione.".t(language)) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showResetConfirmationDialog = false
                            viewModel.resetAllUserData()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Sì, Resetta".t(language))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetConfirmationDialog = false }) {
                        Text("Annulla".t(language))
                    }
                }
            )
        }

        // Footer version representation and developer credits
        val context = LocalContext.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("BUDGIE v${com.example.BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.Gray)
            Text("Progettato per la tua serenità finanziaria".t(language), style = MaterialTheme.typography.labelSmall, color = Color.Gray)

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${"Sviluppatore:".t(language)} Brombolo",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        try {
                            val intent = android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse("https://github.com/Brombolo/Budgie")
                            )
                            context.startActivity(intent)
                        } catch (_: android.content.ActivityNotFoundException) {
                            // No browser installed to handle the link
                        }
                    }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Code,
                    contentDescription = "GitHub",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "https://github.com/Brombolo/Budgie",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.primary,
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                )
            }

            Text(
                text = "${"Licenza:".t(language)} GNU General Public License v3.0 (GPL-3.0)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}

@Composable
fun FunctionSettingRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontWeight = FontWeight.SemiBold)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}


// --- SCREEN DIALOGS IMPLEMENTATIONS ---


