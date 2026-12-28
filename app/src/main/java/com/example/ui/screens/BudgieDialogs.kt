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


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionDialog(
    type: String,
    viewModel: WalletViewModel,
    onDismiss: () -> Unit
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()

    var title by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Int?>(null) }
    var selectedSubCategoryId by remember { mutableStateOf<Int?>(null) }
    var sourceAccountId by remember { mutableStateOf(accounts.firstOrNull()?.id ?: 0) }
    var destinationAccountId by remember { mutableStateOf(accounts.getOrNull(1)?.id ?: 0) }

    LaunchedEffect(type, categories) {
        val mainCats = categories.filter { it.parentCategoryId == null && it.type == type }
        if (selectedCategoryId == null || !mainCats.any { it.id == selectedCategoryId }) {
            selectedCategoryId = mainCats.firstOrNull()?.id
            selectedSubCategoryId = null
        }
    }

    var selectedTimestamp by remember { mutableStateOf(System.currentTimeMillis()) }
    val calendar = remember { java.util.Calendar.getInstance() }
    val sdf = remember { java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.ITALIAN) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            val titleText = when (type) {
                "Expense" -> "Nuova Spesa".t(language)
                "Income" -> "Nuova Entrata".t(language)
                else -> "Nuovo Giroconto".t(language)
            }
            Text(text = titleText)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { 
                        amountStr = it 
                        errorMessage = null
                    },
                    label = { Text("Importo (€)".t(language).replace("€", LocalCurrencySymbol.current)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                // Data e Ora Corrente (Modificabile dall'utente)
                val formattedDateTime = sdf.format(selectedTimestamp)
                OutlinedTextField(
                    value = formattedDateTime,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Data e Ora".t(language)) },
                    trailingIcon = {
                        IconButton(onClick = {
                            val datePickerDialog = android.app.DatePickerDialog(
                                context,
                                { _, year, month, dayOfMonth ->
                                    calendar.set(java.util.Calendar.YEAR, year)
                                    calendar.set(java.util.Calendar.MONTH, month)
                                    calendar.set(java.util.Calendar.DAY_OF_MONTH, dayOfMonth)
                                    
                                    android.app.TimePickerDialog(
                                        context,
                                        { _, hourOfDay, minute ->
                                            calendar.set(java.util.Calendar.HOUR_OF_DAY, hourOfDay)
                                            calendar.set(java.util.Calendar.MINUTE, minute)
                                            calendar.set(java.util.Calendar.SECOND, 0)
                                            calendar.set(java.util.Calendar.MILLISECOND, 0)
                                            selectedTimestamp = calendar.timeInMillis
                                        },
                                        calendar.get(java.util.Calendar.HOUR_OF_DAY),
                                        calendar.get(java.util.Calendar.MINUTE),
                                        true
                                    ).show()
                                },
                                calendar.get(java.util.Calendar.YEAR),
                                calendar.get(java.util.Calendar.MONTH),
                                calendar.get(java.util.Calendar.DAY_OF_MONTH)
                            )
                            datePickerDialog.show()
                        }) {
                            Icon(Icons.Default.DateRange, contentDescription = "Seleziona Data e Ora".t(language))
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val datePickerDialog = android.app.DatePickerDialog(
                                context,
                                { _, year, month, dayOfMonth ->
                                    calendar.set(java.util.Calendar.YEAR, year)
                                    calendar.set(java.util.Calendar.MONTH, month)
                                    calendar.set(java.util.Calendar.DAY_OF_MONTH, dayOfMonth)
                                    
                                    android.app.TimePickerDialog(
                                        context,
                                        { _, hourOfDay, minute ->
                                            calendar.set(java.util.Calendar.HOUR_OF_DAY, hourOfDay)
                                            calendar.set(java.util.Calendar.MINUTE, minute)
                                            calendar.set(java.util.Calendar.SECOND, 0)
                                            calendar.set(java.util.Calendar.MILLISECOND, 0)
                                            selectedTimestamp = calendar.timeInMillis
                                        },
                                        calendar.get(java.util.Calendar.HOUR_OF_DAY),
                                        calendar.get(java.util.Calendar.MINUTE),
                                        true
                                    ).show()
                                },
                                calendar.get(java.util.Calendar.YEAR),
                                calendar.get(java.util.Calendar.MONTH),
                                calendar.get(java.util.Calendar.DAY_OF_MONTH)
                            )
                            datePickerDialog.show()
                        }
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 22) title = it },
                    label = { Text("Nota (massimo 22 caratteri)".t(language)) },
                    modifier = Modifier.fillMaxWidth()
                )

                // Account sorgente
                Text("Seleziona Conto:".t(language))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    accounts.forEach { acc ->
                        FilterChip(
                            selected = sourceAccountId == acc.id,
                            onClick = { sourceAccountId = acc.id },
                            label = { Text(acc.name) },
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }

                // Account destinazione (Solo per Giroconto)
                if (type == "Transfer") {
                    Text("A quale conto destinare:".t(language))
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        accounts.filter { it.id != sourceAccountId }.forEach { acc ->
                            FilterChip(
                                selected = destinationAccountId == acc.id,
                                onClick = { destinationAccountId = acc.id },
                                label = { Text(acc.name) },
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }
                }

                // Categoria (Solo per Spesa o Entrata)
                if (type != "Transfer") {
                    val mainCats = categories.filter { it.parentCategoryId == null && it.type == type }
                    val currentCatId = selectedCategoryId ?: mainCats.firstOrNull()?.id
                    
                    Text("Categoria".t(language) + ":", style = MaterialTheme.typography.labelLarge)
                    BudgieDropdown(
                        label = "Seleziona Categoria".t(language),
                        options = mainCats,
                        selectedOption = categories.find { it.id == currentCatId } ?: mainCats.firstOrNull(),
                        optionToString = { it?.let { "${it.iconEmoji} ${it.name}" } ?: "Nessuna Categoria".t(language) },
                        onOptionSelected = { cat ->
                            selectedCategoryId = cat?.id
                            selectedSubCategoryId = null
                        }
                    )

                    if (currentCatId != null) {
                        val subCats = categories.filter { it.parentCategoryId == currentCatId }
                        if (subCats.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Sottocategoria (Opzionale):".t(language), style = MaterialTheme.typography.labelLarge)
                            val subOptions = listOf(null) + subCats
                            BudgieDropdown(
                                label = "Seleziona Sottocategoria".t(language),
                                options = subOptions,
                                selectedOption = categories.find { it.id == selectedSubCategoryId },
                                optionToString = { it?.let { "${it.iconEmoji} ${it.name}" } ?: "Tutte (Intera Categoria)".t(language) },
                                onOptionSelected = { subCat ->
                                    selectedSubCategoryId = subCat?.id
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountStr.replace(',', '.').toDoubleOrNull() ?: 0.0
                    val mainCats = categories.filter { it.parentCategoryId == null && it.type == type }
                    val effectiveCatId = if (type == "Transfer") null else (selectedSubCategoryId ?: selectedCategoryId ?: mainCats.firstOrNull()?.id)
                    val effectiveSourceAccountId = if (accounts.any { it.id == sourceAccountId }) sourceAccountId else (accounts.firstOrNull()?.id ?: 0)

                    when {
                        amount <= 0.0 -> {
                            errorMessage = "Inserisci un importo valido maggiore di zero.".t(language)
                        }
                        effectiveSourceAccountId == 0 -> {
                            errorMessage = "Nessun conto selezionato. Crea o seleziona un conto.".t(language)
                        }
                        type == "Transfer" && destinationAccountId == effectiveSourceAccountId -> {
                            errorMessage = "Seleziona un conto di destinazione diverso dal conto di origine.".t(language)
                        }
                        type != "Transfer" && effectiveCatId == null -> {
                            errorMessage = "Seleziona una categoria.".t(language)
                        }
                        else -> {
                            try {
                                viewModel.addTransaction(
                                    title = title,
                                    amount = amount,
                                    type = type,
                                    categoryId = effectiveCatId,
                                    sourceAccountId = effectiveSourceAccountId,
                                    destinationAccountId = if (type == "Transfer") destinationAccountId else null,
                                    customTimestamp = selectedTimestamp
                                )
                                onDismiss()
                            } catch (e: Exception) {
                                errorMessage = "Errore durante il salvataggio: ${e.localizedMessage}".t(language)
                            }
                        }
                    }
                }
            ) {
                Text("Salva".t(language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annulla".t(language))
            }
        }
    )
}

@Composable
fun AddAccountDialog(
    viewModel: WalletViewModel,
    onDismiss: () -> Unit
) {
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf("") }
    var balanceStr by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("💳") } // Holds the chosen emoji
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuovo Conto".t(language)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { 
                        name = it
                        errorMessage = null
                    },
                    label = { Text("Nome Conto".t(language)) },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = balanceStr,
                    onValueChange = { 
                        balanceStr = it
                        errorMessage = null
                    },
                    label = { Text("Saldo Iniziale (€)".t(language).replace("€", LocalCurrencySymbol.current)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Scegli l'icona:".t(language), style = MaterialTheme.typography.labelLarge)
                EmojiSelector(
                    selectedEmoji = type,
                    onEmojiSelected = { type = it }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val balance = balanceStr.replace(',', '.').toDoubleOrNull() ?: 0.0
                    when {
                        name.isBlank() -> {
                            errorMessage = "Inserisci un nome per il conto.".t(language)
                        }
                        else -> {
                            try {
                                viewModel.addAccount(name, type, balance)
                                onDismiss()
                            } catch (e: Exception) {
                                errorMessage = "Errore durante la creazione: ${e.localizedMessage}".t(language)
                            }
                        }
                    }
                }
            ) {
                Text("Crea".t(language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annulla".t(language))
            }
        }
    )
}

@Composable
fun AddCategoryDialog(
    type: String,
    viewModel: WalletViewModel,
    onDismiss: () -> Unit
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf("") }
    var emoji by remember { mutableStateOf("🍕") }
    var parentId by remember { mutableStateOf<Int?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val mainCategories = categories.filter { it.parentCategoryId == null && it.type == type }
    val isEmojiValid = isValidSingleEmoji(emoji)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text((if (type == "Expense") "Nuova Categoria Spesa" else "Nuova Categoria Entrata").t(language)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { 
                        name = it
                        errorMessage = null
                        val suggested = suggestEmoji(it)
                        if (suggested != "🌍" || emoji == "🍕") {
                            emoji = suggested
                        }
                    },
                    label = { Text("Nome Categoria".t(language)) },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = emoji,
                    onValueChange = { 
                        emoji = it
                        errorMessage = null
                    },
                    label = { Text("Emoji Icona".t(language)) },
                    isError = !isEmojiValid,
                    supportingText = {
                        if (!isEmojiValid) {
                            Text("Inserisci un singolo carattere emoji valido".t(language), color = MaterialTheme.colorScheme.error)
                        } else {
                            Text("Carattere emoji valido".t(language))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Sottocategoria di (Opzionale):".t(language), style = MaterialTheme.typography.labelLarge)
                val parentOptions = listOf(null) + mainCategories
                BudgieDropdown(
                    label = "Sottocategoria di".t(language),
                    options = parentOptions,
                    selectedOption = mainCategories.find { it.id == parentId },
                    optionToString = { it?.let { "${it.iconEmoji} ${it.name}" } ?: "Nessuna (Principale)".t(language) },
                    onOptionSelected = { parentId = it?.id }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        name.isBlank() -> errorMessage = "Inserisci un nome per la categoria.".t(language)
                        !isEmojiValid -> errorMessage = "Inserisci un'emoji valida.".t(language)
                        else -> {
                            try {
                                viewModel.addCategory(name, emoji, parentId, type)
                                onDismiss()
                            } catch (e: Exception) {
                                errorMessage = "Errore durante la creazione: ${e.localizedMessage}".t(language)
                            }
                        }
                    }
                }
            ) {
                Text("Aggiungi".t(language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annulla".t(language))
            }
        }
    )
}

@Composable
fun AddSavingsGoalDialog(
    viewModel: WalletViewModel,
    onDismiss: () -> Unit
) {
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf("") }
    var targetStr by remember { mutableStateOf("") }
    var deadline by remember { mutableStateOf("") }
    var iconEmoji by remember { mutableStateOf("🎯") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val isEmojiValid = isValidSingleEmoji(iconEmoji)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuovo Obiettivo".t(language)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { 
                        if (it.length <= 22 && !it.contains("\n")) name = it
                        errorMessage = null
                    },
                    label = { Text("Nome Obiettivo".t(language)) },
                    singleLine = true,
                    maxLines = 1,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = targetStr,
                    onValueChange = { 
                        targetStr = it
                        errorMessage = null
                    },
                    label = { Text("Cifra Target (€)".t(language).replace("€", LocalCurrencySymbol.current)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = deadline,
                    onValueChange = { deadline = it },
                    label = { Text("Scadenza (es: Estate 2024)".t(language)) },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = iconEmoji,
                    onValueChange = { 
                        iconEmoji = it
                        errorMessage = null
                    },
                    label = { Text("Emoji Icona".t(language)) },
                    isError = !isEmojiValid,
                    supportingText = {
                        if (!isEmojiValid) {
                            Text("Inserisci un singolo carattere emoji valido".t(language), color = MaterialTheme.colorScheme.error)
                        } else {
                            Text("Carattere emoji valido".t(language))
                        }
                    },
                    singleLine = true,
                    maxLines = 1,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val target = targetStr.replace(',', '.').toDoubleOrNull() ?: 0.0
                    when {
                        name.isBlank() -> errorMessage = "Inserisci il nome dell'obiettivo.".t(language)
                        target <= 0.0 -> errorMessage = "Inserisci una cifra target valida maggiore di zero.".t(language)
                        !isEmojiValid -> errorMessage = "Inserisci un'emoji valida.".t(language)
                        else -> {
                            try {
                                viewModel.addSavingsGoal(name, target, deadline, iconEmoji)
                                onDismiss()
                            } catch (e: Exception) {
                                errorMessage = "Errore durante la creazione: ${e.localizedMessage}".t(language)
                            }
                        }
                    }
                },
                enabled = name.isNotBlank() && targetStr.isNotBlank() && isEmojiValid
            ) {
                Text("Salva".t(language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annulla".t(language))
            }
        }
    )
}

@Composable
fun AccantonaFondiDialog(
    accounts: List<Account>,
    viewModel: WalletViewModel,
    onDismiss: () -> Unit
) {
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()
    var amountStr by remember { mutableStateOf("") }
    var selectedAccountId by remember { mutableStateOf(accounts.firstOrNull()?.id ?: 0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Accantona Fondi".t(language)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Text("Preleva fittiziamente del denaro da un tuo conto per metterlo nel Salvadanaio Virtuale.".t(language))

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { 
                        amountStr = it 
                        errorMessage = null
                    },
                    label = { Text("Quota da accantonare (€)".t(language).replace("€", LocalCurrencySymbol.current)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Seleziona conto di origine:".t(language))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    accounts.forEach { acc ->
                        FilterChip(
                            selected = selectedAccountId == acc.id,
                            onClick = { selectedAccountId = acc.id },
                            label = { Text("${acc.name} (${acc.balance.formatEuro()})") },
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountStr.replace(',', '.').toDoubleOrNull() ?: 0.0
                    val activeAccId = if (accounts.any { it.id == selectedAccountId }) selectedAccountId else (accounts.firstOrNull()?.id ?: 0)
                    when {
                        amount <= 0.0 -> errorMessage = "Inserisci una quota valida maggiore di zero.".t(language)
                        activeAccId <= 0 -> errorMessage = "Seleziona un conto valido.".t(language)
                        else -> {
                            try {
                                viewModel.addVirtualSaving(amount, activeAccId)
                                onDismiss()
                            } catch (e: Exception) {
                                errorMessage = "Errore durante l'accantonamento: ${e.localizedMessage}".t(language)
                            }
                        }
                    }
                }
            ) {
                Text("Accantona".t(language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annulla".t(language))
            }
        }
    )
}

@Composable
fun RilasciaFondiDialog(
    accounts: List<Account>,
    savedForGoalsMap: Map<Int, Double>,
    unallocatedAmount: Double,
    viewModel: WalletViewModel,
    onDismiss: () -> Unit
) {
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()
    var amountStr by remember { mutableStateOf("") }
    var selectedAccountId by remember { mutableStateOf(accounts.firstOrNull()?.id ?: 0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    val savedInSelectedAcc = savedForGoalsMap[selectedAccountId] ?: 0.0
    val maxReleaseLimit = minOf(savedInSelectedAcc, unallocatedAmount)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rilascia Fondi".t(language)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Text("Preleva fondi dal Salvadanaio Virtuale per riallinearli come disponibili nel tuo conto.".t(language))

                if (maxReleaseLimit < savedInSelectedAcc) {
                    Text(
                        text = "Nota: hai dei fondi vincolati ad obiettivi individuali. Per rilasciare più di".t(language) + " ${maxReleaseLimit.formatEuro()}, " + "rimuovi prima i fondi dagli obiettivi.".t(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                val parsedAmount = amountStr.replace(',', '.').toDoubleOrNull() ?: 0.0
                val isError = parsedAmount > maxReleaseLimit

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { 
                        amountStr = it 
                        errorMessage = null
                    },
                    label = { Text("Quota da rilasciare (€) - max".t(language).replace("€", LocalCurrencySymbol.current) + " ${maxReleaseLimit.formatEuro()}") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = isError,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Seleziona conto di destinazione:".t(language))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    accounts.forEach { acc ->
                        val savedAmount = savedForGoalsMap[acc.id] ?: 0.0
                        FilterChip(
                            selected = selectedAccountId == acc.id,
                            onClick = { selectedAccountId = acc.id },
                            label = { Text("${acc.name} (${"Accantonato:".t(language)} ${savedAmount.formatEuro()})") },
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountStr.replace(',', '.').toDoubleOrNull() ?: 0.0
                    val activeAccId = if (accounts.any { it.id == selectedAccountId }) selectedAccountId else (accounts.firstOrNull()?.id ?: 0)
                    when {
                        amount <= 0.0 -> errorMessage = "Inserisci una quota valida maggiore di zero.".t(language)
                        activeAccId <= 0 -> errorMessage = "Seleziona un conto valido.".t(language)
                        amount > maxReleaseLimit -> errorMessage = "L'importo supera il limite massimo rilasciabile.".t(language)
                        else -> {
                            try {
                                viewModel.addVirtualWithdrawal(amount, activeAccId)
                                onDismiss()
                            } catch (e: Exception) {
                                errorMessage = "Errore durante il rilascio: ${e.localizedMessage}".t(language)
                            }
                        }
                    }
                }
            ) {
                Text("Rilascia".t(language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annulla".t(language))
            }
        }
    )
}

@Composable
fun AssegnaFondiAObiettivoDialog(
    goal: SavingsGoal,
    unallocatedAmount: Double,
    viewModel: WalletViewModel,
    onDismiss: () -> Unit
) {
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()
    var amountStr by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val remainingTarget = (goal.targetAmount - goal.currentAmount).coerceAtLeast(0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Assegna Fondi a Obiettivo".t(language)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Text("Destina parte dei risparmi non assegnati del Salvadanaio all'obiettivo:".t(language) + " ${goal.name}")
                Text("${"Disponibili non assegnati:".t(language)} ${unallocatedAmount.formatEuro()}", fontWeight = FontWeight.Bold)
                Text("${"Target rimanente:".t(language)} ${remainingTarget.formatEuro()}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { 
                        amountStr = it 
                        errorMessage = null
                    },
                    label = { Text("Importo da vincolare (€)".t(language).replace("€", LocalCurrencySymbol.current)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                if (remainingTarget > 0.0) {
                    TextButton(
                        onClick = { amountStr = remainingTarget.toString() },
                        enabled = unallocatedAmount > 0.0,
                        modifier = Modifier.align(Alignment.End),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("${"Imposta intero importo previsto".t(language)} (${remainingTarget.formatEuro()})")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountStr.replace(',', '.').toDoubleOrNull() ?: 0.0
                    when {
                        amount <= 0.0 -> errorMessage = "Inserisci un importo valido maggiore di zero.".t(language)
                        amount > unallocatedAmount -> errorMessage = "L'importo supera i fondi non assegnati disponibili.".t(language)
                        else -> {
                            try {
                                viewModel.allocateSavingsToGoal(goal, amount)
                                onDismiss()
                            } catch (e: Exception) {
                                errorMessage = "Errore durante l'assegnazione: ${e.localizedMessage}".t(language)
                            }
                        }
                    }
                }
            ) {
                Text("Assegna".t(language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annulla".t(language))
            }
        }
    )
}

@Composable
fun RimuoviFondiDaObiettivoDialog(
    goal: SavingsGoal,
    viewModel: WalletViewModel,
    onDismiss: () -> Unit
) {
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()
    var amountStr by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rimuovi Fondi da Obiettivo".t(language)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Text("Rilascia parte dei fondi vincolati a questo obiettivo e riportali nello stato non assegnato del Salvadanaio.".t(language))
                Text("${"Attualmente vincolati:".t(language)} ${goal.currentAmount.formatEuro()}", fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { 
                        amountStr = it 
                        errorMessage = null
                    },
                    label = { Text("Importo da svincolare (€)".t(language).replace("€", LocalCurrencySymbol.current)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                if (goal.currentAmount > 0.0) {
                    TextButton(
                        onClick = { amountStr = goal.currentAmount.toString() },
                        modifier = Modifier.align(Alignment.End),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("${"Rimuovi tutto".t(language)} (${goal.currentAmount.formatEuro()})")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountStr.replace(',', '.').toDoubleOrNull() ?: 0.0
                    when {
                        amount <= 0.0 -> errorMessage = "Inserisci un importo valido maggiore di zero.".t(language)
                        amount > goal.currentAmount -> errorMessage = "L'importo supera i fondi attualmente vincolati.".t(language)
                        else -> {
                            try {
                                viewModel.deallocateSavingsFromGoal(goal, amount)
                                onDismiss()
                            } catch (e: Exception) {
                                errorMessage = "Errore durante il rilascio: ${e.localizedMessage}".t(language)
                            }
                        }
                    }
                }
            ) {
                Text("Rimuovi".t(language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annulla".t(language))
            }
        }
    )
}

@Composable
fun CompletaObiettivoDialog(
    goal: SavingsGoal,
    accounts: List<Account>,
    viewModel: WalletViewModel,
    onDismiss: () -> Unit
) {
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current

    var recordAsExpense by remember { mutableStateOf(false) }
    var selectedAccountId by remember { mutableStateOf(accounts.firstOrNull()?.id ?: 0) }
    var selectedCategoryId by remember { mutableStateOf<Int?>(null) }
    var selectedSubCategoryId by remember { mutableStateOf<Int?>(null) }
    var note by remember { mutableStateOf(goal.name) }
    var selectedTimestamp by remember { mutableStateOf(System.currentTimeMillis()) }

    val calendar = remember { java.util.Calendar.getInstance() }
    val sdf = remember { java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.ITALIAN) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Completa Obiettivo".t(language)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("${"Congratulazioni per aver completato l'obiettivo:".t(language)} ${goal.name}!", fontWeight = FontWeight.Bold)
                Text("L'obiettivo verrà chiuso. Vuoi registrare l'acquisto reale come una spesa reale in contabilità?".t(language))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.clickable { recordAsExpense = !recordAsExpense }
                ) {
                    Checkbox(checked = recordAsExpense, onCheckedChange = { recordAsExpense = it })
                    Text("Registra come spesa reale".t(language))
                }

                if (recordAsExpense) {
                    HorizontalDivider()
                    Text("Dettagli Spesa Reale:".t(language), fontWeight = FontWeight.Bold)

                    Text("Conto di addebito reale:".t(language))
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        accounts.forEach { acc ->
                            FilterChip(
                                selected = selectedAccountId == acc.id,
                                onClick = { selectedAccountId = acc.id },
                                label = { Text("${acc.name} (${acc.balance.formatEuro()})") },
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Nota/Titolo Spesa".t(language)) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Date selector
                    val formattedDateTime = sdf.format(selectedTimestamp)
                    OutlinedTextField(
                        value = formattedDateTime,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Data e Ora".t(language)) },
                        trailingIcon = {
                            IconButton(onClick = {
                                android.app.DatePickerDialog(
                                    context,
                                    { _, year, month, dayOfMonth ->
                                        calendar.set(java.util.Calendar.YEAR, year)
                                        calendar.set(java.util.Calendar.MONTH, month)
                                        calendar.set(java.util.Calendar.DAY_OF_MONTH, dayOfMonth)
                                        
                                        android.app.TimePickerDialog(
                                            context,
                                            { _, hourOfDay, minute ->
                                                calendar.set(java.util.Calendar.HOUR_OF_DAY, hourOfDay)
                                                calendar.set(java.util.Calendar.MINUTE, minute)
                                                selectedTimestamp = calendar.timeInMillis
                                            },
                                            calendar.get(java.util.Calendar.HOUR_OF_DAY),
                                            calendar.get(java.util.Calendar.MINUTE),
                                            true
                                        ).show()
                                    },
                                    calendar.get(java.util.Calendar.YEAR),
                                    calendar.get(java.util.Calendar.MONTH),
                                    calendar.get(java.util.Calendar.DAY_OF_MONTH)
                                ).show()
                            }) {
                                Icon(Icons.Default.DateRange, contentDescription = null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Categories selection
                    val expenseCats = categories.filter { it.parentCategoryId == null && it.type == "Expense" }
                    Text("Categoria:".t(language))
                    BudgieDropdown(
                        label = "Seleziona Categoria".t(language),
                        options = expenseCats,
                        selectedOption = categories.find { it.id == selectedCategoryId } ?: expenseCats.firstOrNull(),
                        optionToString = { it?.let { "${it.iconEmoji} ${it.name}" } ?: "Nessuna".t(language) },
                        onOptionSelected = { cat ->
                            selectedCategoryId = cat?.id
                            selectedSubCategoryId = null
                        }
                    )

                    if (selectedCategoryId != null) {
                        val subCats = categories.filter { it.parentCategoryId == selectedCategoryId }
                        if (subCats.isNotEmpty()) {
                            Text("Sottocategoria (Opzionale):".t(language))
                            val subOptions = listOf(null) + subCats
                            BudgieDropdown(
                                label = "Seleziona Sottocategoria".t(language),
                                options = subOptions,
                                selectedOption = categories.find { it.id == selectedSubCategoryId },
                                optionToString = { it?.let { "${it.iconEmoji} ${it.name}" } ?: "Nessuna".t(language) },
                                onOptionSelected = { subCat ->
                                    selectedSubCategoryId = subCat?.id
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.completeSavingsGoal(
                        goal = goal,
                        recordAsExpense = recordAsExpense,
                        amount = goal.currentAmount,
                        fromAccountId = selectedAccountId,
                        categoryId = selectedCategoryId ?: categories.filter { it.parentCategoryId == null && it.type == "Expense" }.firstOrNull()?.id,
                        subCategoryId = selectedSubCategoryId,
                        note = note,
                        timestamp = selectedTimestamp
                    )
                    onDismiss()
                }
            ) {
                Text("Completa".t(language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annulla".t(language))
            }
        }
    )
}

// --- SCREEN 8: ACCOUNTS SCREEN (GESTIONE CONTI) ---

@Composable
fun EditAccountDialog(
    account: Account,
    viewModel: WalletViewModel,
    onDismiss: () -> Unit
) {
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf(account.name) }
    var balanceStr by remember { mutableStateOf(account.balance.toString()) }
    var type by remember {
        mutableStateOf(
            when (account.type) {
                "Bank" -> "🏦"
                "Card" -> "💳"
                "Cash" -> "💵"
                else -> if (account.type.isNotEmpty()) account.type else "💰"
            }
        )
    }
    var isIncluded by remember { mutableStateOf(account.isIncludedInTotal) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Modifica Conto".t(language)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { 
                        name = it
                        errorMessage = null
                    },
                    label = { Text("Nome Conto".t(language)) },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = balanceStr,
                    onValueChange = { 
                        balanceStr = it
                        errorMessage = null
                    },
                    label = { Text("Saldo (€)".t(language).replace("€", LocalCurrencySymbol.current)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Scegli l'icona:".t(language), style = MaterialTheme.typography.labelLarge)
                EmojiSelector(
                    selectedEmoji = type,
                    onEmojiSelected = { type = it }
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(
                        checked = isIncluded,
                        onCheckedChange = { isIncluded = it }
                    )
                    Text("Includi nei calcoli totali".t(language))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val balance = balanceStr.replace(',', '.').toDoubleOrNull() ?: account.balance
                    when {
                        name.isBlank() -> {
                            errorMessage = "Inserisci un nome per il conto.".t(language)
                        }
                        else -> {
                            try {
                                viewModel.updateAccount(account.copy(name = name, type = type, balance = balance, isIncludedInTotal = isIncluded))
                                onDismiss()
                            } catch (e: Exception) {
                                errorMessage = "Errore durante il salvataggio: ${e.localizedMessage}".t(language)
                            }
                        }
                    }
                }
            ) {
                Text("Salva".t(language))
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                TextButton(
                    onClick = {
                        viewModel.deleteAccount(account)
                        onDismiss()
                    }
                ) {
                    Text("Elimina".t(language), color = Color.Red)
                }
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = onDismiss) {
                    Text("Annulla".t(language))
                }
            }
        }
    )
}

// --- EDIT TRANSACTION DIALOG (PER CRONOLOGIA RECORD) ---
@Composable
fun EditTransactionDialog(
    transaction: Transaction,
    viewModel: WalletViewModel,
    onDismiss: () -> Unit
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()

    var title by remember { mutableStateOf(transaction.title) }
    var amountStr by remember { mutableStateOf(transaction.amount.toString()) }
    var selectedCategoryId by remember { mutableStateOf(transaction.categoryId) }
    var selectedSourceAccountId by remember { mutableStateOf(transaction.sourceAccountId) }
    var selectedDestinationAccountId by remember { mutableStateOf(transaction.destinationAccountId) }
    
    // Formatting timestamp
    val sdf = remember { java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.ITALY) }
    var dateStr by remember { mutableStateOf(sdf.format(java.util.Date(transaction.timestamp))) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Modifica Record".t(language)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { 
                        amountStr = it 
                        errorMessage = null
                    },
                    label = { Text("Importo (€)".t(language).replace("€", LocalCurrencySymbol.current)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = dateStr,
                    onValueChange = { dateStr = it },
                    label = { Text("Data e Ora (gg/mm/aaaa oo:mm)".t(language)) },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 22) title = it },
                    label = { Text("Nota (massimo 22 caratteri)".t(language)) },
                    modifier = Modifier.fillMaxWidth()
                )

                // Select account
                Text("Conto Origine:".t(language), style = MaterialTheme.typography.labelLarge)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    accounts.forEach { acc ->
                        FilterChip(
                            selected = selectedSourceAccountId == acc.id,
                            onClick = { selectedSourceAccountId = acc.id },
                            label = { Text(acc.name) },
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }

                if (transaction.type == "Transfer") {
                    Text("Conto Destinazione:".t(language), style = MaterialTheme.typography.labelLarge)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        accounts.forEach { acc ->
                            FilterChip(
                                selected = selectedDestinationAccountId == acc.id,
                                onClick = { selectedDestinationAccountId = acc.id },
                                label = { Text(acc.name) },
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }
                } else {
                    // Category dropdown
                    Text("Categoria:".t(language), style = MaterialTheme.typography.labelLarge)
                    val relevantCategories = categories.filter { it.type == transaction.type }
                    BudgieDropdown(
                        label = "Seleziona Categoria".t(language),
                        options = relevantCategories,
                        selectedOption = categories.find { it.id == selectedCategoryId } ?: relevantCategories.firstOrNull(),
                        optionToString = { cat ->
                            if (cat != null) {
                                if (cat.parentCategoryId != null) {
                                    val parentName = categories.find { it.id == cat.parentCategoryId }?.name ?: ""
                                    "${cat.iconEmoji} $parentName > ${cat.name}"
                                } else {
                                    "${cat.iconEmoji} ${cat.name}"
                                }
                            } else {
                                "Nessuna Categoria".t(language)
                            }
                        },
                        onOptionSelected = { cat ->
                            selectedCategoryId = cat?.id
                        }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountStr.replace(',', '.').toDoubleOrNull() ?: 0.0
                    val parsedDate = try {
                        sdf.parse(dateStr)?.time
                    } catch (e: Exception) {
                        null
                    }

                    when {
                        amount <= 0.0 -> {
                            errorMessage = "Inserisci un importo valido maggiore di zero.".t(language)
                        }
                        parsedDate == null -> {
                            errorMessage = "Formato data non valido. Usa il formato gg/mm/aaaa oo:mm".t(language)
                        }
                        transaction.type == "Transfer" && selectedDestinationAccountId == selectedSourceAccountId -> {
                            errorMessage = "Seleziona un conto di destinazione diverso dal conto di origine.".t(language)
                        }
                        else -> {
                            try {
                                val updatedTx = transaction.copy(
                                    title = title,
                                    amount = amount,
                                    timestamp = parsedDate,
                                    categoryId = selectedCategoryId,
                                    sourceAccountId = selectedSourceAccountId,
                                    destinationAccountId = selectedDestinationAccountId
                                )
                                viewModel.updateTransaction(updatedTx, transaction)
                                onDismiss()
                            } catch (e: Exception) {
                                errorMessage = "Errore durante il salvataggio: ${e.localizedMessage}".t(language)
                            }
                        }
                    }
                }
            ) {
                Text("Salva".t(language))
            }
        },
        dismissButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        viewModel.deleteTransaction(transaction)
                        onDismiss()
                    }
                ) {
                    Text("Elimina".t(language), color = Color.Red)
                }
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = onDismiss) {
                    Text("Annulla".t(language))
                }
            }
        }
    )
}

// --- ADD CATEGORY BUDGET DIALOG ---
@Composable
fun AddCategoryBudgetDialog(
    viewModel: WalletViewModel,
    onDismiss: () -> Unit
) {
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val primaryCategories = categories.filter { it.parentCategoryId == null }

    var selectedCategoryId by remember { mutableStateOf(primaryCategories.firstOrNull()?.id) }
    var selectedSubCategoryId by remember { mutableStateOf<Int?>(null) }
    var amountStr by remember { mutableStateOf("") }
    var notifyOnOverflow by remember { mutableStateOf(true) }
    var autoRenew by remember { mutableStateOf(true) }
    var isPinnedToHome by remember { mutableStateOf(false) }
    var period by remember { mutableStateOf("Monthly") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuovo Budget di Categoria".t(language)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Text("Seleziona Categoria:".t(language), style = MaterialTheme.typography.labelLarge)
                if (primaryCategories.isNotEmpty()) {
                    val selectedCategory = categories.find { it.id == selectedCategoryId } ?: primaryCategories.first()
                    BudgieDropdown(
                        label = "Categoria".t(language),
                        options = primaryCategories,
                        selectedOption = selectedCategory,
                        optionToString = { "${it.iconEmoji} ${it.name}" },
                        onOptionSelected = {
                            selectedCategoryId = it.id
                            selectedSubCategoryId = null
                        }
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text("Seleziona Sottocategoria:".t(language), style = MaterialTheme.typography.labelLarge)
                val subCategories = categories.filter { it.parentCategoryId == selectedCategoryId }
                val subOptions = listOf(null) + subCategories
                BudgieDropdown(
                    label = "Sottocategoria".t(language),
                    options = subOptions,
                    selectedOption = categories.find { it.id == selectedSubCategoryId },
                    optionToString = { it?.name ?: "Tutte (Intera Categoria)".t(language) },
                    onOptionSelected = { selectedSubCategoryId = it?.id }
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text("Periodo di Validità:".t(language), style = MaterialTheme.typography.labelLarge)
                val periodOptions = listOf("Daily", "Weekly", "Monthly")
                BudgieDropdown(
                    label = "Periodo".t(language),
                    options = periodOptions,
                    selectedOption = period,
                    optionToString = {
                        when (it) {
                            "Daily" -> "Giornaliero".t(language)
                            "Weekly" -> "Settimanale".t(language)
                            "Monthly" -> "Mensile".t(language)
                            else -> "Mensile".t(language)
                        }
                    },
                    onOptionSelected = { period = it }
                )

                Spacer(modifier = Modifier.height(4.dp))

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { 
                        amountStr = it 
                        errorMessage = null
                    },
                    label = { Text("Limite di Spesa (€)".t(language).replace("€", LocalCurrencySymbol.current)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { notifyOnOverflow = !notifyOnOverflow }
                        .padding(vertical = 6.dp)
                ) {
                    Checkbox(checked = notifyOnOverflow, onCheckedChange = null)
                    Text("Notifica allo sforamento".t(language), style = MaterialTheme.typography.bodyMedium)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { autoRenew = !autoRenew }
                        .padding(vertical = 6.dp)
                ) {
                    Checkbox(checked = autoRenew, onCheckedChange = null)
                    Text("Rinnova automaticamente".t(language), style = MaterialTheme.typography.bodyMedium)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isPinnedToHome = !isPinnedToHome }
                        .padding(vertical = 6.dp)
                ) {
                    Checkbox(checked = isPinnedToHome, onCheckedChange = null)
                    Text("Mostra nella Home".t(language), style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountStr.replace(',', '.').toDoubleOrNull() ?: 0.0
                    val effectiveCategoryId = selectedCategoryId ?: primaryCategories.firstOrNull()?.id
                    when {
                        effectiveCategoryId == null -> errorMessage = "Seleziona una categoria.".t(language)
                        amount <= 0.0 -> errorMessage = "Inserisci un limite di spesa valido maggiore di zero.".t(language)
                        else -> {
                            try {
                                viewModel.addOrUpdateBudget(
                                    categoryId = effectiveCategoryId,
                                    subCategoryId = selectedSubCategoryId,
                                    accountId = null,
                                    amountLimit = amount,
                                    period = period,
                                    notifyOnOverflow = notifyOnOverflow,
                                    autoRenew = autoRenew,
                                    isPinnedToHome = isPinnedToHome
                                )
                                onDismiss()
                            } catch (e: Exception) {
                                errorMessage = "Errore durante il salvataggio: ${e.localizedMessage}".t(language)
                            }
                        }
                    }
                }
            ) {
                Text("Salva".t(language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annulla".t(language))
            }
        }
    )
}

// --- ADD TOTAL BUDGET DIALOG ---
@Composable
fun AddTotalBudgetDialog(
    viewModel: WalletViewModel,
    onDismiss: () -> Unit
) {
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()

    var selectedAccountId by remember { mutableStateOf<Int?>(null) }
    var amountStr by remember { mutableStateOf("") }
    var notifyOnOverflow by remember { mutableStateOf(true) }
    var autoRenew by remember { mutableStateOf(true) }
    var isPinnedToHome by remember { mutableStateOf(false) }
    var period by remember { mutableStateOf("Monthly") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuovo Budget Complessivo".t(language)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Text("Seleziona Ambito:".t(language), style = MaterialTheme.typography.labelLarge)
                val scopeOptions = listOf(null) + accounts
                BudgieDropdown(
                    label = "Ambito".t(language),
                    options = scopeOptions,
                    selectedOption = accounts.find { it.id == selectedAccountId },
                    optionToString = { it?.let { "${it.type.toAccountEmoji()} ${it.name}" } ?: "🌍 ${"Tutti i Conti Insieme".t(language)}" },
                    onOptionSelected = { selectedAccountId = it?.id }
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text("Periodo di Validità:".t(language), style = MaterialTheme.typography.labelLarge)
                val periodOptions = listOf("Daily", "Weekly", "Monthly")
                BudgieDropdown(
                    label = "Periodo".t(language),
                    options = periodOptions,
                    selectedOption = period,
                    optionToString = {
                        when (it) {
                            "Daily" -> "Giornaliero".t(language)
                            "Weekly" -> "Settimanale".t(language)
                            "Monthly" -> "Mensile".t(language)
                            else -> "Mensile".t(language)
                        }
                    },
                    onOptionSelected = { period = it }
                )

                Spacer(modifier = Modifier.height(4.dp))

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { 
                        amountStr = it 
                        errorMessage = null
                    },
                    label = { Text("Limite di Spesa (€)".t(language).replace("€", LocalCurrencySymbol.current)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { notifyOnOverflow = !notifyOnOverflow }
                        .padding(vertical = 6.dp)
                ) {
                    Checkbox(checked = notifyOnOverflow, onCheckedChange = null)
                    Text("Notifica allo sforamento".t(language), style = MaterialTheme.typography.bodyMedium)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { autoRenew = !autoRenew }
                        .padding(vertical = 6.dp)
                ) {
                    Checkbox(checked = autoRenew, onCheckedChange = null)
                    Text("Rinnova automaticamente".t(language), style = MaterialTheme.typography.bodyMedium)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isPinnedToHome = !isPinnedToHome }
                        .padding(vertical = 6.dp)
                ) {
                    Checkbox(checked = isPinnedToHome, onCheckedChange = null)
                    Text("Mostra nella Home".t(language), style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountStr.replace(',', '.').toDoubleOrNull() ?: 0.0
                    when {
                        amount <= 0.0 -> errorMessage = "Inserisci un limite di spesa valido maggiore di zero.".t(language)
                        else -> {
                            try {
                                viewModel.addOrUpdateBudget(
                                    categoryId = null,
                                    subCategoryId = null,
                                    accountId = selectedAccountId,
                                    amountLimit = amount,
                                    period = period,
                                    notifyOnOverflow = notifyOnOverflow,
                                    autoRenew = autoRenew,
                                    isPinnedToHome = isPinnedToHome
                                )
                                onDismiss()
                            } catch (e: Exception) {
                                errorMessage = "Errore durante il salvataggio: ${e.localizedMessage}".t(language)
                            }
                        }
                    }
                }
            ) {
                Text("Salva".t(language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annulla".t(language))
            }
        }
    )
}

// --- EDIT BUDGET DIALOG ---
@Composable
fun EditBudgetDialog(
    budget: Budget,
    viewModel: WalletViewModel,
    onDismiss: () -> Unit
) {
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()

    var amountStr by remember { mutableStateOf(budget.amountLimit.toString()) }
    var notifyOnOverflow by remember { mutableStateOf(budget.notifyOnOverflow) }
    var autoRenew by remember { mutableStateOf(budget.autoRenew) }
    var isPinnedToHome by remember { mutableStateOf(budget.isPinnedToHome) }
    var period by remember { mutableStateOf(budget.period) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Category specific
    val parentCategories = categories.filter { it.parentCategoryId == null }
    var selectedCategoryId by remember { mutableStateOf(budget.categoryId) }
    var selectedSubCategoryId by remember { mutableStateOf(budget.subCategoryId) }

    // Account specific
    var selectedAccountId by remember { mutableStateOf(budget.accountId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Modifica Budget".t(language)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                // If Category Budget
                if (budget.categoryId != null) {
                    Text("Categoria".t(language), style = MaterialTheme.typography.labelLarge)
                    if (parentCategories.isNotEmpty()) {
                        BudgieDropdown(
                            label = "Categoria".t(language),
                            options = parentCategories,
                            selectedOption = categories.find { it.id == selectedCategoryId } ?: parentCategories.first(),
                            optionToString = { "${it.iconEmoji} ${it.name}" },
                            onOptionSelected = {
                                selectedCategoryId = it.id
                                selectedSubCategoryId = null
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text("Sottocategoria".t(language), style = MaterialTheme.typography.labelLarge)
                    val subCategories = categories.filter { it.parentCategoryId == selectedCategoryId }
                    val subOptions = listOf(null) + subCategories
                    BudgieDropdown(
                        label = "Sottocategoria".t(language),
                        options = subOptions,
                        selectedOption = categories.find { it.id == selectedSubCategoryId },
                        optionToString = { it?.name ?: "Tutte (Intera Categoria)".t(language) },
                        onOptionSelected = { selectedSubCategoryId = it?.id }
                    )
                } else {
                    val scopeOptions = listOf(null) + accounts
                    Text("Ambito (Conto)".t(language), style = MaterialTheme.typography.labelLarge)
                    BudgieDropdown(
                        label = "Ambito".t(language),
                        options = scopeOptions,
                        selectedOption = accounts.find { it.id == selectedAccountId },
                        optionToString = { it?.let { "${it.type.toAccountEmoji()} ${it.name}" } ?: "🌍 ${"Tutti i Conti Insieme".t(language)}" },
                        onOptionSelected = { selectedAccountId = it?.id }
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                val periodOptions = listOf("Daily", "Weekly", "Monthly")
                Text("Periodo di Validità".t(language), style = MaterialTheme.typography.labelLarge)
                BudgieDropdown(
                    label = "Periodo".t(language),
                    options = periodOptions,
                    selectedOption = period,
                    optionToString = {
                        when (it) {
                            "Daily" -> "Giornaliero".t(language)
                            "Weekly" -> "Settimanale".t(language)
                            "Monthly" -> "Mensile".t(language)
                            else -> "Mensile".t(language)
                        }
                    },
                    onOptionSelected = { period = it }
                )

                Spacer(modifier = Modifier.height(4.dp))

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { 
                        amountStr = it 
                        errorMessage = null
                    },
                    label = { Text("Limite di Spesa (€)".t(language).replace("€", LocalCurrencySymbol.current)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(checked = notifyOnOverflow, onCheckedChange = { notifyOnOverflow = it })
                    Text("Notifica allo sforamento".t(language))
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(checked = autoRenew, onCheckedChange = { autoRenew = it })
                    Text("Rinnova automaticamente".t(language))
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(checked = isPinnedToHome, onCheckedChange = { isPinnedToHome = it })
                    Text("Mostra nella Home".t(language))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountStr.replace(',', '.').toDoubleOrNull() ?: budget.amountLimit
                    when {
                        amount <= 0.0 -> errorMessage = "Inserisci un limite di spesa valido maggiore di zero.".t(language)
                        else -> {
                            try {
                                viewModel.updateBudget(
                                    budget.copy(
                                        categoryId = selectedCategoryId,
                                        subCategoryId = selectedSubCategoryId,
                                        accountId = selectedAccountId,
                                        amountLimit = amount,
                                        period = period,
                                        notifyOnOverflow = notifyOnOverflow,
                                        autoRenew = autoRenew,
                                        isPinnedToHome = isPinnedToHome
                                    )
                                )
                                onDismiss()
                            } catch (e: Exception) {
                                errorMessage = "Errore durante il salvataggio: ${e.localizedMessage}".t(language)
                            }
                        }
                    }
                }
            ) {
                Text("Salva Modifiche".t(language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annulla".t(language))
            }
        }
    )
}


@Composable
fun AddCategorySubcategoryDialog(
    parentCategory: Category,
    viewModel: WalletViewModel,
    onDismiss: () -> Unit
) {
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf("") }
    var emoji by remember { mutableStateOf("🔹") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val isEmojiValid = isValidSingleEmoji(emoji)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${"Nuova Sottocategoria per".t(language)} ${parentCategory.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { 
                        name = it
                        errorMessage = null
                    },
                    label = { Text("Nome Sottocategoria".t(language)) },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = emoji,
                    onValueChange = { 
                        emoji = it
                        errorMessage = null
                    },
                    label = { Text("Emoji Icona".t(language)) },
                    isError = !isEmojiValid,
                    supportingText = {
                        if (!isEmojiValid) {
                            Text("Inserisci un singolo carattere emoji valido".t(language), color = MaterialTheme.colorScheme.error)
                        } else {
                            Text("Carattere emoji valido".t(language))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        name.isBlank() -> errorMessage = "Inserisci un nome per la sottocategoria.".t(language)
                        !isEmojiValid -> errorMessage = "Inserisci un'emoji valida.".t(language)
                        else -> {
                            try {
                                viewModel.addCategory(name, emoji, parentCategory.id, parentCategory.type)
                                onDismiss()
                            } catch (e: Exception) {
                                errorMessage = "Errore durante la creazione: ${e.localizedMessage}".t(language)
                            }
                        }
                    }
                },
                enabled = name.isNotBlank() && isEmojiValid
            ) {
                Text("Crea".t(language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annulla".t(language))
            }
        }
    )
}

// --- EDIT CATEGORY DIALOG ---
@Composable
fun EditCategoryDialog(
    category: Category,
    viewModel: WalletViewModel,
    onDismiss: () -> Unit
) {
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf(category.name) }
    var emoji by remember { mutableStateOf(category.iconEmoji) }

    val isEmojiValid = isValidSingleEmoji(emoji)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (category.parentCategoryId == null) "Modifica Categoria".t(language) else "Modifica Sottocategoria".t(language)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome".t(language)) },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = emoji,
                    onValueChange = { emoji = it },
                    label = { Text("Emoji".t(language)) },
                    isError = !isEmojiValid,
                    supportingText = {
                        if (!isEmojiValid) {
                            Text("Inserisci un singolo carattere emoji valido".t(language), color = MaterialTheme.colorScheme.error)
                        } else {
                            Text("Carattere emoji valido".t(language))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotEmpty() && isEmojiValid) {
                        viewModel.updateCategory(category.copy(name = name, iconEmoji = emoji))
                        onDismiss()
                    }
                },
                enabled = name.isNotEmpty() && isEmojiValid
            ) {
                Text("Salva".t(language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annulla".t(language))
            }
        }
    )
}



@Composable
fun AddPlannedTransactionDialog(
    viewModel: WalletViewModel,
    onDismiss: () -> Unit
) {
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current

    var step by remember { mutableStateOf(1) } // Step 1 or Step 2
    var title by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Expense") } // "Expense", "Income", "Transfer"
    var mode by remember { mutableStateOf("Ricorrente") } // "Ricorrente", "Programmato"
    var frequencyIntervalStr by remember { mutableStateOf("1") }
    var frequencyUnit by remember { mutableStateOf("giorni") } // "giorni", "settimane", "mesi"
    
    // Default to tomorrow at the beginning of the day (00:00:00.000)
    val todayCal = java.util.Calendar.getInstance().apply {
        set(java.util.Calendar.HOUR_OF_DAY, 0)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
    }
    val tomorrowTime = todayCal.timeInMillis + 24 * 60 * 60 * 1000
    
    val defaultCalendar = java.util.Calendar.getInstance().apply {
        timeInMillis = tomorrowTime
    }
    var startDate by remember { mutableStateOf(defaultCalendar.timeInMillis) }
    var amountStr by remember { mutableStateOf("") }
    
    var sourceAccountId by remember { mutableStateOf(accounts.firstOrNull()?.id ?: 0) }
    var destinationAccountId by remember { 
        mutableStateOf(accounts.filter { it.id != sourceAccountId }.firstOrNull()?.id) 
    }
    
    var selectedCategoryId by remember { mutableStateOf<Int?>(null) }
    var selectedSubCategoryId by remember { mutableStateOf<Int?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }

    // If destination is same as source, change it
    LaunchedEffect(sourceAccountId) {
        if (destinationAccountId == sourceAccountId) {
            destinationAccountId = accounts.filter { it.id != sourceAccountId }.firstOrNull()?.id
        }
    }

    // Set default category when type or category changes
    LaunchedEffect(type) {
        val mainCats = categories.filter { it.parentCategoryId == null && it.type == type }
        selectedCategoryId = mainCats.firstOrNull()?.id
        selectedSubCategoryId = null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Pianifica".t(language), fontWeight = FontWeight.Bold)
                Text(
                    text = if (step == 1) "Step 1 di 2".t(language) else "Step 2 di 2".t(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (validationError != null) {
                    Text(
                        text = validationError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                if (step == 1) {
                    // STEP 1 CONTENT:
                    // 1. Nome della pianificazione
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 22 && !it.contains("\n")) title = it },
                        label = { Text("Nome Pianificazione".t(language)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        maxLines = 1
                    )

                    // 2. Tipo Trasferimento (Spesa / Entrata / Giroconto)
                    Text("Tipo:".t(language), style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Expense" to "Spesa", "Income" to "Entrata", "Transfer" to "Giroconto").forEach { (tCode, tLabel) ->
                            if (tCode != "Transfer" || accounts.size > 1) {
                                val isSelected = type == tCode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary 
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        )
                                        .clickable { type = tCode }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tLabel.t(language),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // 3. Modalità (Ricorrente / Programmato)
                    Text("Modalità:".t(language), style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Ricorrente", "Programmato").forEach { mLabel ->
                            val isSelected = mode == mLabel
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary 
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    )
                                    .clickable { mode = mLabel }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mLabel.t(language),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Se Ricorrente, chiedi frequenza
                    if (mode == "Ricorrente") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Ogni".t(language), style = MaterialTheme.typography.bodyMedium)
                            OutlinedTextField(
                                value = frequencyIntervalStr,
                                onValueChange = { frequencyIntervalStr = it },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(60.dp),
                                singleLine = true
                            )
                            Box(modifier = Modifier.weight(1f)) {
                                BudgieDropdown(
                                    label = "Unità".t(language),
                                    options = listOf("giorni", "settimane", "mesi"),
                                    selectedOption = frequencyUnit,
                                    optionToString = { it.t(language) },
                                    onOptionSelected = { frequencyUnit = it }
                                )
                            }
                        }
                    }

                    // Data d'inizio / programmata
                    val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.ITALIAN)
                    val dateLabel = if (mode == "Ricorrente") "Da quale data iniziare".t(language) else "Data transazione".t(language)
                    
                    OutlinedTextField(
                        value = sdf.format(startDate),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(dateLabel) },
                        trailingIcon = {
                            IconButton(onClick = {
                                val picker = android.app.DatePickerDialog(
                                    context,
                                    { _, year, month, dayOfMonth ->
                                        val calendarPick = java.util.Calendar.getInstance().apply {
                                            set(java.util.Calendar.YEAR, year)
                                            set(java.util.Calendar.MONTH, month)
                                            set(java.util.Calendar.DAY_OF_MONTH, dayOfMonth)
                                            set(java.util.Calendar.HOUR_OF_DAY, 0)
                                            set(java.util.Calendar.MINUTE, 0)
                                            set(java.util.Calendar.SECOND, 0)
                                            set(java.util.Calendar.MILLISECOND, 0)
                                        }
                                        startDate = calendarPick.timeInMillis
                                    },
                                    defaultCalendar.get(java.util.Calendar.YEAR),
                                    defaultCalendar.get(java.util.Calendar.MONTH),
                                    defaultCalendar.get(java.util.Calendar.DAY_OF_MONTH)
                                )
                                picker.datePicker.minDate = tomorrowTime
                                picker.show()
                            }) {
                                Icon(Icons.Default.DateRange, contentDescription = null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                } else {
                    // STEP 2 CONTENT:
                    // 1. Importo
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("Importo (€)".t(language).replace("€", LocalCurrencySymbol.current)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // 2. Account Sorgente
                    Text("Conto sorgente:".t(language), style = MaterialTheme.typography.labelLarge)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        accounts.forEach { acc ->
                            FilterChip(
                                selected = sourceAccountId == acc.id,
                                onClick = { sourceAccountId = acc.id },
                                label = { Text(acc.name) },
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }

                    // 3. Account Destinazione (Solo per Giroconto)
                    if (type == "Transfer") {
                        Text("Conto destinazione:".t(language), style = MaterialTheme.typography.labelLarge)
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            accounts.filter { it.id != sourceAccountId }.forEach { acc ->
                                FilterChip(
                                    selected = destinationAccountId == acc.id,
                                    onClick = { destinationAccountId = acc.id },
                                    label = { Text(acc.name) },
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        }
                    }

                    // 4. Categoria e Sottocategoria (Solo per Spesa e Entrata)
                    if (type != "Transfer") {
                        val mainCats = categories.filter { it.parentCategoryId == null && it.type == type }
                        if (mainCats.isNotEmpty()) {
                            Text("Categoria:".t(language), style = MaterialTheme.typography.labelLarge)
                            BudgieDropdown(
                                label = "Seleziona Categoria".t(language),
                                options = mainCats,
                                selectedOption = categories.find { it.id == selectedCategoryId } ?: mainCats.first(),
                                optionToString = { "${it.iconEmoji} ${it.name}" },
                                onOptionSelected = { cat ->
                                    selectedCategoryId = cat.id
                                    selectedSubCategoryId = null
                                }
                            )

                            val currentCatId = selectedCategoryId ?: mainCats.first().id
                            val subCats = categories.filter { it.parentCategoryId == currentCatId }
                            if (subCats.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Sottocategoria (Opzionale):".t(language), style = MaterialTheme.typography.labelLarge)
                                val subOptions = listOf(null) + subCats
                                BudgieDropdown(
                                    label = "Seleziona Sottocategoria".t(language),
                                    options = subOptions,
                                    selectedOption = categories.find { it.id == selectedSubCategoryId },
                                    optionToString = { it?.let { "${it.iconEmoji} ${it.name}" } ?: "Nessuna sottocategoria".t(language) },
                                    onOptionSelected = { subCat ->
                                        selectedSubCategoryId = subCat?.id
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (step == 1) {
                Button(
                    onClick = {
                        val interval = frequencyIntervalStr.toIntOrNull() ?: 0
                        
                        if (title.isBlank()) {
                            validationError = "Errore: inserisci un nome per la pianificazione.".t(language)
                        } else if (startDate < tomorrowTime) {
                            validationError = "Errore: la data deve essere futura.".t(language)
                        } else if (mode == "Ricorrente" && interval <= 0) {
                            validationError = "Errore: inserisci un intervallo valido per la ricorrenza.".t(language)
                        } else {
                            validationError = null
                            step = 2
                        }
                    }
                ) {
                    Text("Avanti".t(language))
                }
            } else {
                Button(
                    onClick = {
                        val amount = amountStr.replace(',', '.').toDoubleOrNull() ?: 0.0
                        val interval = frequencyIntervalStr.toIntOrNull() ?: 0
                        
                        if (amount <= 0.0) {
                            validationError = "Errore: inserisci un importo valido.".t(language)
                        } else if (type == "Transfer" && destinationAccountId == null) {
                            validationError = "Errore: seleziona un conto di destinazione.".t(language)
                        } else {
                            // All checks passed! Save!
                            val mainCats = categories.filter { it.parentCategoryId == null && it.type == type }
                            val catId = if (type == "Transfer") null else {
                                selectedCategoryId ?: mainCats.firstOrNull()?.id
                            }
                            
                            val newPlanned = PlannedTransaction(
                                title = title,
                                type = type,
                                isRecurring = (mode == "Ricorrente"),
                                frequencyInterval = if (mode == "Ricorrente") interval else null,
                                frequencyUnit = if (mode == "Ricorrente") frequencyUnit else null,
                                startDate = startDate,
                                amount = amount,
                                categoryId = catId,
                                subCategoryId = if (type == "Transfer") null else selectedSubCategoryId,
                                sourceAccountId = sourceAccountId,
                                destinationAccountId = if (type == "Transfer") destinationAccountId else null
                            )
                            
                            viewModel.addPlannedTransaction(newPlanned)
                            onDismiss()
                        }
                    }
                ) {
                    Text("Conferma".t(language))
                }
            }
        },
        dismissButton = {
            if (step == 1) {
                TextButton(onClick = onDismiss) {
                    Text("Annulla".t(language))
                }
            } else {
                TextButton(onClick = { step = 1 }) {
                    Text("Indietro".t(language))
                }
            }
        }
    )
}


