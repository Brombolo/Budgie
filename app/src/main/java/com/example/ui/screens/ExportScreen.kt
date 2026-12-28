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
fun ExportScreen(
    viewModel: WalletViewModel,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()

    // Default Start Date: first day of current month
    val defaultStartDate = remember {
        java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.DAY_OF_MONTH, 1)
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    
    // Default End Date: last day of current month
    val defaultEndDate = remember {
        java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.DAY_OF_MONTH, getActualMaximum(java.util.Calendar.DAY_OF_MONTH))
            set(java.util.Calendar.HOUR_OF_DAY, 23)
            set(java.util.Calendar.MINUTE, 59)
            set(java.util.Calendar.SECOND, 59)
            set(java.util.Calendar.MILLISECOND, 999)
        }.timeInMillis
    }

    var startDate by remember { mutableStateOf(defaultStartDate) }
    var endDate by remember { mutableStateOf(defaultEndDate) }
    var backupStatusMsg by remember { mutableStateOf<String?>(null) }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val jsonStr = inputStream?.bufferedReader()?.use { it.readText() } ?: ""
                inputStream?.close()
                if (jsonStr.isNotBlank()) {
                    viewModel.importDatabaseFromJson(context, jsonStr) { success, msg ->
                        backupStatusMsg = msg
                    }
                }
            } catch (e: Exception) {
                backupStatusMsg = "Errore lettura file: ${e.localizedMessage}"
            }
        }
    }

    val sdfDisplay = remember { java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.ITALIAN) }

    // Count matching transactions
    val matchingRealTxs = remember(transactions, startDate, endDate) {
        transactions.filter {
            it.timestamp in startDate..endDate &&
            it.type != "VirtualSaving" &&
            it.type != "VirtualWithdrawal"
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Complete App Backup Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.2f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("💾", fontSize = 28.sp)
                    Column {
                        Text("Backup Completo Applicazione".t(language), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                        Text("Esporta un file di backup JSON contenente conti, categorie, transazioni, budget e obiettivi.".t(language), style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                }
                Button(
                    onClick = {
                        viewModel.exportFullDatabaseBackup(context) { success, msg ->
                            backupStatusMsg = msg
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Crea Backup Completo (JSON)".t(language))
                }
                OutlinedButton(
                    onClick = { importJsonLauncher.launch("application/json") },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.tertiary),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ripristina Backup da JSON".t(language))
                }
                backupStatusMsg?.let { msg ->
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Card header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("📤", fontSize = 32.sp)
                Column {
                    Text(
                        text = "Esporta Transazioni".t(language),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Genera un report in formato CSV compatibile con Excel e software di contabilità.".t(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
        }

        Text(
            text = "PERIODO DI ESPORTAZIONE".t(language),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.outline
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Start Date picker button
            OutlinedButton(
                onClick = {
                    val calTemp = java.util.Calendar.getInstance().apply { timeInMillis = startDate }
                    android.app.DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            calTemp.set(java.util.Calendar.YEAR, year)
                            calTemp.set(java.util.Calendar.MONTH, month)
                            calTemp.set(java.util.Calendar.DAY_OF_MONTH, dayOfMonth)
                            calTemp.set(java.util.Calendar.HOUR_OF_DAY, 0)
                            calTemp.set(java.util.Calendar.MINUTE, 0)
                            calTemp.set(java.util.Calendar.SECOND, 0)
                            startDate = calTemp.timeInMillis
                        },
                        calTemp.get(java.util.Calendar.YEAR),
                        calTemp.get(java.util.Calendar.MONTH),
                        calTemp.get(java.util.Calendar.DAY_OF_MONTH)
                    ).show()
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Da:".t(language), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text(sdfDisplay.format(java.util.Date(startDate)), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                }
            }

            // End Date picker button
            OutlinedButton(
                onClick = {
                    val calTemp = java.util.Calendar.getInstance().apply { timeInMillis = endDate }
                    android.app.DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            calTemp.set(java.util.Calendar.YEAR, year)
                            calTemp.set(java.util.Calendar.MONTH, month)
                            calTemp.set(java.util.Calendar.DAY_OF_MONTH, dayOfMonth)
                            calTemp.set(java.util.Calendar.HOUR_OF_DAY, 23)
                            calTemp.set(java.util.Calendar.MINUTE, 59)
                            calTemp.set(java.util.Calendar.SECOND, 59)
                            endDate = calTemp.timeInMillis
                        },
                        calTemp.get(java.util.Calendar.YEAR),
                        calTemp.get(java.util.Calendar.MONTH),
                        calTemp.get(java.util.Calendar.DAY_OF_MONTH)
                    ).show()
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("A:".t(language), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text(sdfDisplay.format(java.util.Date(endDate)), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Preview count
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${matchingRealTxs.size}",
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Transazioni reali trovate nel periodo".t(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "(I risparmi e gli accantonamenti virtuali degli obiettivi sono automaticamente esclusi dall'esportazione)".t(language),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Export Actions
        Button(
            onClick = {
                exportTransactionsToCSV(
                    context = context,
                    transactionsList = transactions,
                    categoriesList = categories,
                    accountsList = accounts,
                    startDate = startDate,
                    endDate = endDate,
                    shareAsEmail = false,
                    language = language
                )
            },
            enabled = matchingRealTxs.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Icon(Icons.Default.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Esporta e Salva su Disco".t(language))
        }

        Button(
            onClick = {
                exportTransactionsToCSV(
                    context = context,
                    transactionsList = transactions,
                    categoriesList = categories,
                    accountsList = accounts,
                    startDate = startDate,
                    endDate = endDate,
                    shareAsEmail = true,
                    language = language
                )
            },
            enabled = matchingRealTxs.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
        ) {
            Icon(Icons.Default.Email, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Invia via Email come Allegato".t(language))
        }
    }
}

fun escapeCsvCell(raw: String): String {
    val sanitized = raw.replace("\r", " ").replace("\n", " ")
    val neutralized = if (sanitized.isNotEmpty() && sanitized[0] in charArrayOf('=', '+', '-', '@', '\t')) {
        "'$sanitized"
    } else {
        sanitized
    }
    return "\"${neutralized.replace("\"", "\"\"")}\""
}

fun exportTransactionsToCSV(
    context: android.content.Context,
    transactionsList: List<Transaction>,
    categoriesList: List<Category>,
    accountsList: List<Account>,
    startDate: Long,
    endDate: Long,
    shareAsEmail: Boolean,
    language: String = "Italiano"
) {
    val realTxs = transactionsList.filter {
        it.timestamp in startDate..endDate &&
        it.type != "VirtualSaving" &&
        it.type != "VirtualWithdrawal"
    }.sortedByDescending { it.timestamp }

    val sdfDate = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.ITALIAN)
    val csvHeader = when (language) {
        "Italiano", "it" -> "Data,Tipo,Importo,Titolo/Nota,Categoria,Sottocategoria,Conto sorgente,Conto destinazione\n"
        "Español", "es" -> "Fecha,Tipo,Importe,Título/Nota,Categoría,Subcategoría,Cuenta origen,Cuenta destino\n"
        "Català", "ca" -> "Data,Tipus,Import,Títol/Nota,Categoria,Subcategoria,Compte origen,Compte destí\n"
        "Français", "fr" -> "Date,Type,Montant,Titre/Note,Catégorie,Sous-catégorie,Compte source,Compte destination\n"
        "Deutsch", "de" -> "Datum,Typ,Betrag,Titel/Notiz,Kategorie,Unterkategorie,Herkunftskonto,Zielkonto\n"
        else -> "Date,Type,Amount,Title/Note,Category,Subcategory,Source Account,Destination Account\n"
    }
    val csvBody = StringBuilder()

    realTxs.forEach { tx ->
        val dateStr = sdfDate.format(java.util.Date(tx.timestamp))
        val typeStr = when (tx.type) {
            "Expense" -> when (language) {
                "Italiano", "it" -> "Spesa"
                "Español", "es" -> "Gasto"
                "Català", "ca" -> "Despesa"
                "Français", "fr" -> "Dépense"
                "Deutsch", "de" -> "Ausgabe"
                else -> "Expense"
            }
            "Income" -> when (language) {
                "Italiano", "it" -> "Entrata"
                "Español", "es" -> "Ingreso"
                "Català", "ca" -> "Ingrés"
                "Français", "fr" -> "Revenu"
                "Deutsch", "de" -> "Einnahme"
                else -> "Income"
            }
            "Transfer" -> when (language) {
                "Italiano", "it" -> "Giroconto"
                "Español", "es" -> "Transferencia"
                "Català", "ca" -> "Transferència"
                "Français", "fr" -> "Transfert"
                "Deutsch", "de" -> "Überweisung"
                else -> "Transfer"
            }
            else -> tx.type
        }
        val amountStr = tx.amount.toString()

        val catObj = categoriesList.find { it.id == tx.categoryId }
        var catName = ""
        var subCatName = ""
        if (catObj != null) {
            if (catObj.parentCategoryId != null) {
                subCatName = catObj.name
                val parentCat = categoriesList.find { it.id == catObj.parentCategoryId }
                catName = parentCat?.name ?: ""
            } else {
                catName = catObj.name
            }
        }

        val sourceAcc = accountsList.find { it.id == tx.sourceAccountId }?.name ?: ""
        val destAcc = if (tx.type == "Transfer" && tx.destinationAccountId != null) {
            accountsList.find { it.id == tx.destinationAccountId }?.name ?: ""
        } else ""

        csvBody.append(
            listOf(
                escapeCsvCell(dateStr),
                escapeCsvCell(typeStr),
                amountStr,
                escapeCsvCell(tx.title),
                escapeCsvCell(catName),
                escapeCsvCell(subCatName),
                escapeCsvCell(sourceAcc),
                escapeCsvCell(destAcc)
            ).joinToString(",")
        ).append('\n')
    }

    val csvContent = csvHeader + csvBody.toString()

    val exportsDir = java.io.File(context.cacheDir, "exports").apply { mkdirs() }
    val sdfRange = java.text.SimpleDateFormat("dd-MM-yyyy", java.util.Locale.ITALIAN)
    val fromStr = sdfRange.format(java.util.Date(startDate))
    val toStr = sdfRange.format(java.util.Date(endDate))
    val fileName = "budgie_export_${fromStr}_to_${toStr}.csv"
    val file = java.io.File(exportsDir, fileName)
    file.writeText(csvContent, Charsets.UTF_8)

    val uri = try {
        androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    } catch (_: Exception) {
        null
    }

    if (uri == null) return

    try {
        if (shareAsEmail) {
            val subjectStr = when (language) {
                "Italiano", "it" -> "Budgie - Esportazione transazioni dal $fromStr al $toStr"
                "Español", "es" -> "Budgie - Exportación de transacciones de $fromStr a $toStr"
                "Català", "ca" -> "Budgie - Exportació de transaccions de $fromStr a $toStr"
                "Français", "fr" -> "Budgie - Exportation des transactions de $fromStr à $toStr"
                "Deutsch", "de" -> "Budgie - Transaktionsexport von $fromStr bis $toStr"
                else -> "Budgie - Transaction export from $fromStr to $toStr"
            }
            val bodyStr = when (language) {
                "Italiano", "it" -> "In allegato trovi il report delle transazioni dal $fromStr al $toStr esportato dall'app Budgie."
                "Español", "es" -> "Adjunto encontrarás el informe de transacciones desde $fromStr hasta $toStr exportado de la aplicación Budgie."
                "Català", "ca" -> "Adjunt trobaràs l'informe de transaccions des de $fromStr fins a $toStr exportat de l'aplicació Budgie."
                "Français", "fr" -> "Veuillez trouver ci-joint le rapport des transactions du $fromStr au $toStr exporté de l'application Budgie."
                "Deutsch", "de" -> "Anbei finden Sie den Transaktionsbericht vom $fromStr bis $toStr, der aus der Budgie-App exportiert wurde."
                else -> "Attached you will find the transaction report from $fromStr to $toStr exported from the Budgie app."
            }
            val chooserTitle = when (language) {
                "Italiano", "it" -> "Invia email con esportazione"
                "Español", "es" -> "Enviar correo con exportación"
                "Català", "ca" -> "Enviar correu amb exportació"
                "Français", "fr" -> "Envoyer l'e-mail avec l'exportation"
                "Deutsch", "de" -> "E-Mail mit Export senden"
                else -> "Send Email with Export"
            }

            val emailIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(android.content.Intent.EXTRA_SUBJECT, subjectStr)
                putExtra(android.content.Intent.EXTRA_TEXT, bodyStr)
                putExtra(android.content.Intent.EXTRA_STREAM, uri)
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(android.content.Intent.createChooser(emailIntent, chooserTitle))
        } else {
            val chooserTitle = when (language) {
                "Italiano", "it" -> "Esporta e salva transazioni"
                "Español", "es" -> "Exportar y guardar transacciones"
                "Català", "ca" -> "Exportar i desar transaccions"
                "Français", "fr" -> "Exporter et sauvegarder les transactions"
                "Deutsch", "de" -> "Transaktionen exportieren und speichern"
                else -> "Export and Save Transactions"
            }

            val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(android.content.Intent.EXTRA_STREAM, uri)
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(android.content.Intent.createChooser(shareIntent, chooserTitle))
        }
    } catch (_: android.content.ActivityNotFoundException) {
        // No app installed to share CSV
    }
}

