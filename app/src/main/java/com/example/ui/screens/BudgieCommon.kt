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
fun ResponsiveText(
    text: String,
    style: androidx.compose.ui.text.TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    maxLines: Int = 1,
    targetFontSize: androidx.compose.ui.unit.TextUnit = style.fontSize
) {
    var resizedFontSize by remember(text, targetFontSize) { mutableStateOf(targetFontSize) }
    var readyToDraw by remember(text, targetFontSize) { mutableStateOf(false) }

    Text(
        text = text,
        color = color,
        modifier = modifier.drawWithContent {
            if (readyToDraw) drawContent()
        },
        textAlign = textAlign,
        fontSize = resizedFontSize,
        softWrap = false,
        maxLines = maxLines,
        style = style,
        onTextLayout = { textLayoutResult ->
            if (textLayoutResult.hasVisualOverflow && resizedFontSize > 8.sp) {
                resizedFontSize = (resizedFontSize.value * 0.95f).sp
            } else {
                readyToDraw = true
            }
        }
    )
}

@Composable
fun ResponsiveTextAnnotated(
    text: AnnotatedString,
    style: androidx.compose.ui.text.TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    maxLines: Int = 1,
    targetFontSize: androidx.compose.ui.unit.TextUnit = style.fontSize
) {
    var resizedFontSize by remember(text, targetFontSize) { mutableStateOf(targetFontSize) }
    var readyToDraw by remember(text, targetFontSize) { mutableStateOf(false) }

    Text(
        text = text,
        color = color,
        modifier = modifier.drawWithContent {
            if (readyToDraw) drawContent()
        },
        textAlign = textAlign,
        fontSize = resizedFontSize,
        softWrap = false,
        maxLines = maxLines,
        style = style,
        onTextLayout = { textLayoutResult ->
            if (textLayoutResult.hasVisualOverflow && resizedFontSize > 8.sp) {
                resizedFontSize = (resizedFontSize.value * 0.95f).sp
            } else {
                readyToDraw = true
            }
        }
    )
}

fun String.t(language: String): String {
    return TranslationProvider.translate(this, language)
}

// --- MAIN ENUM FOR NAVIGATION ---
enum class BudgieScreen(val route: String, val title: String) {
    HOME("home", "Dashboard"),
    HISTORY("history", "Cronologia"),
    REPORTS("reports", "Statistiche"),
    BUDGETS("budgets", "Budget"),
    GOALS("goals", "Obiettivi"),
    PLANNING("planning", "Pianificazione"),
    CATEGORIES("categories", "Categorie"),
    SETTINGS("settings", "Impostazioni"),
    ACCOUNTS("accounts", "Conti"),
    EXPORT("export", "Esportazione")
}

// --- UTILS ---
val LocalCurrencySymbol = staticCompositionLocalOf { "€" }

data class AppCurrency(
    val code: String,
    val symbol: String,
    val name: String,
    val flag: String
)

val supportedCurrencies = listOf(
    AppCurrency("EUR", "€", "Euro", "🇪🇺"),
    AppCurrency("USD", "$", "US Dollar", "🇺🇸"),
    AppCurrency("GBP", "£", "British Pound", "🇬🇧"),
    AppCurrency("CHF", "CHF", "Swiss Franc", "🇨🇭"),
    AppCurrency("JPY", "¥", "Japanese Yen", "🇯🇵"),
    AppCurrency("CAD", "CA$", "Canadian Dollar", "🇨🇦"),
    AppCurrency("AUD", "AU$", "Australian Dollar", "🇦🇺"),
    AppCurrency("BRL", "R$", "Brazilian Real", "🇧🇷"),
    AppCurrency("CNY", "¥", "Chinese Yuan", "🇨🇳"),
    AppCurrency("INR", "₹", "Indian Rupee", "🇮🇳"),
    AppCurrency("MXN", "MX$", "Mexican Peso", "🇲🇽"),
    AppCurrency("PLN", "zł", "Polish Zloty", "🇵🇱"),
    AppCurrency("SEK", "kr", "Swedish Krona", "🇸🇪"),
    AppCurrency("NOK", "kr", "Norwegian Krone", "🇳🇴"),
    AppCurrency("TRY", "₺", "Turkish Lira", "🇹🇷"),
    AppCurrency("RUB", "₽", "Russian Ruble", "🇷🇺")
)

fun Double.formatAmount(symbol: String = "€"): String {
    val symbols = java.text.DecimalFormatSymbols(Locale.ITALY)
    val df = DecimalFormat("#,##0.00", symbols)
    val formatted = df.format(this)
    return if (symbol.length > 1 && !symbol.startsWith("CA") && !symbol.startsWith("AU") && !symbol.startsWith("MX") && !symbol.startsWith("R")) {
        "$symbol $formatted"
    } else {
        "$symbol$formatted"
    }
}

@Composable
fun Double.formatEuro(): String {
    val symbol = LocalCurrencySymbol.current
    return formatAmount(symbol)
}

@Composable
fun Double.formatEuroAnnotated(
    prefix: String = "",
    suffix: String = ""
): AnnotatedString {
    val symbol = LocalCurrencySymbol.current
    val symbols = java.text.DecimalFormatSymbols(Locale.ITALY)
    val df = DecimalFormat("#,##0.00", symbols)
    val absVal = kotlin.math.abs(this)
    val formattedNum = df.format(absVal)
    val isMultiLetter = symbol.length > 1

    return buildAnnotatedString {
        if (prefix.isNotEmpty()) {
            append(prefix)
        } else if (this@formatEuroAnnotated < 0) {
            append("-")
        }

        if (isMultiLetter) {
            withStyle(SpanStyle(fontSize = 0.48.em, fontWeight = FontWeight.SemiBold)) {
                append(symbol)
                append(" ")
            }
        } else {
            append(symbol)
        }

        append(formattedNum)

        if (suffix.isNotEmpty()) {
            append(suffix)
        }
    }
}

fun formatTimestamp(timestamp: Long, language: String = "Italiano"): String {
    val locale = when (language) {
        "English" -> Locale.ENGLISH
        "Español" -> Locale("es")
        "Català" -> Locale("ca")
        "Français" -> Locale.FRENCH
        "Deutsch" -> Locale.GERMAN
        else -> Locale.ITALIAN
    }
    val sdf = SimpleDateFormat("dd MMM, HH:mm", locale)
    return sdf.format(Date(timestamp))
}

fun formatFullDateTime(timestamp: Long, language: String = "Italiano"): String {
    val locale = when (language) {
        "English" -> Locale.ENGLISH
        "Español" -> Locale("es")
        "Català" -> Locale("ca")
        "Français" -> Locale.FRENCH
        "Deutsch" -> Locale.GERMAN
        else -> Locale.ITALIAN
    }
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", locale)
    return sdf.format(Date(timestamp))
}

fun isValidSingleEmoji(s: String): Boolean {
    val clean = s.trim()
    if (clean.isEmpty()) return false
    
    // Convert to code points
    val codePoints = clean.codePoints().toArray()
    if (codePoints.isEmpty()) return false
    
    // Verify each code point belongs to an emoji or auxiliary formatting character
    for (cp in codePoints) {
        val isEmoji = (cp in 0x1F300..0x1F9FF) || // Miscellaneous Symbols and Pictographs, Food, etc.
                      (cp in 0x1F600..0x1F64F) || // Emoticons
                      (cp in 0x1F680..0x1F6FF) || // Transport and Map
                      (cp in 0x2600..0x27BF) ||   // Misc Symbols, Dingbats
                      (cp in 0x1F1E6..0x1F1FF) || // Regional Indicator Symbols (flags)
                      (cp in 0x1F900..0x1F9FF) || // Supplemental Symbols
                      (cp in 0x1FA00..0x1FAFF) || // Symbols and Pictographs Extended-A
                      cp == 0x200D ||             // Zero Width Joiner
                      cp == 0xFE0F                // Variation Selector-16
        
        if (!isEmoji) return false
    }
    
    // Count grapheme clusters (an emoji is a single grapheme cluster)
    val boundary = java.text.BreakIterator.getCharacterInstance()
    boundary.setText(clean)
    var count = 0
    while (boundary.next() != java.text.BreakIterator.DONE) {
        count++
    }
    
    return count == 1
}

fun suggestEmoji(name: String): String {
    val clean = name.lowercase(java.util.Locale.ITALIAN).trim()
    if (clean.isEmpty()) return "🍕" // default
    
    val mappings = mapOf(
        "stipendio" to "💰", "lavoro" to "💼", "fattura" to "📄", "guadagno" to "📈", "bonus" to "💵",
        "cibo" to "🍕", "ristorante" to "🍔", "pizza" to "🍕", "pasta" to "🍝", "cena" to "🍽️", "pranzo" to "🍱", "spesa" to "🛒", "alimentari" to "🍎",
        "casa" to "🏠", "affitto" to "🔑", "bollette" to "💡", "luce" to "⚡", "gas" to "🔥", "arredamento" to "🪑",
        "auto" to "🚗", "benzina" to "⛽", "carburante" to "⛽", "trasporti" to "🚌", "treno" to "🚆", "viaggi" to "✈️", "viaggio" to "✈️", "volo" to "✈️",
        "salute" to "💊", "farmacia" to "⚕️", "medico" to "🩺", "dentista" to "🦷", "visita" to "🏥",
        "sport" to "⚽", "palestra" to "🏋️", "fitness" to "💪", "calcio" to "⚽", "corsa" to "🏃",
        "cinema" to "🎬", "film" to "🎥", "teatro" to "🎭", "concerti" to "🎵", "musica" to "🎧", "svago" to "🕹️", "giochi" to "🎮",
        "regali" to "🎁", "regalo" to "🎁", "compleanno" to "🎂", "festa" to "🎉",
        "abbigliamento" to "👕", "vestiti" to "👗", "scarpe" to "👟", "shopping" to "🛍️",
        "tecnologia" to "💻", "telefono" to "📱", "computer" to "🖥️", "abbonamenti" to "📅", "internet" to "🌐",
        "scuola" to "🎒", "università" to "🎓", "libri" to "📚", "corso" to "✏️",
        "animali" to "🐶", "cane" to "🐕", "gatto" to "🐈", "veterinario" to "🐾",
        "tasse" to "🏦", "banca" to "🏛️", "interessi" to "🪙", "investimenti" to "📊", "mutuo" to "🏠"
    )
    
    for ((keyword, emoji) in mappings) {
        if (clean.contains(keyword)) {
            return emoji
        }
    }
    
    return "🌍" // Default fallback
}

// --- SCREEN 1: DASHBOARD (HOME) ---


@Composable
fun TransactionItemRow(
    tx: Transaction,
    viewModel: WalletViewModel
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()

    val cat = categories.find { it.id == tx.categoryId }
    val parentCat = if (cat?.parentCategoryId != null) categories.find { it.id == cat.parentCategoryId } else null

    val emoji = when {
        tx.type == "Transfer" -> "💸"
        cat != null -> cat.iconEmoji
        else -> "💼"
    }

    val sourceAccName = accounts.find { it.id == tx.sourceAccountId }?.name ?: "Conto".t(language)
    val destAccName = if (tx.type == "Transfer" && tx.destinationAccountId != null) {
        accounts.find { it.id == tx.destinationAccountId }?.name
    } else null

    val isFromScheduled = tx.isFromPlanned || tx.title.startsWith("Pianificato Ricorrente") || tx.title.startsWith("Pianificato Programmato")

    var showEditDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showEditDialog = true }
            .padding(vertical = 3.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Circular icon with scheduled badge overlay
                val tintColor = when (tx.type) {
                    "Expense" -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                    "Income" -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    else -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
                }
                Box(
                    modifier = Modifier.size(46.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(tintColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 22.sp)
                    }
                    if (isFromScheduled) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = "Pianificato".t(language),
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                }

                // Text details with clean line wrapping and high legibility
                Column(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val rawTitle = tx.title.trim()
                    val isAutoPlannedTitle = rawTitle.startsWith("Pianificato Ricorrente") || rawTitle.startsWith("Pianificato Programmato")
                    val hasCustomNote = rawTitle.isNotBlank() && !isAutoPlannedTitle

                    val mainTitleText = when {
                        hasCustomNote -> rawTitle
                        tx.type == "Transfer" -> "Giroconto".t(language)
                        parentCat != null -> parentCat.name
                        cat != null -> cat.name
                        else -> "Transazione".t(language)
                    }

                    Text(
                        text = mainTitleText,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Subcategory line if applicable
                    if (!hasCustomNote && parentCat != null && cat != null) {
                        Text(
                            text = "> ${cat.name}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else if (hasCustomNote && cat != null) {
                        val catDisplay = if (parentCat != null) "${parentCat.name} > ${cat.name}" else cat.name
                        Text(
                            text = catDisplay,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Account line
                    val accountText = if (destAccName != null) {
                        "${"Da".t(language)} $sourceAccName ${"a".t(language)} $destAccName"
                    } else {
                        sourceAccName
                    }

                    Text(
                        text = accountText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.outline,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Timestamp line
                    Text(
                        text = formatFullDateTime(tx.timestamp, language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val (amountPrefix, amountColor) = when (tx.type) {
                "Expense" -> {
                    "- " to MaterialTheme.colorScheme.error
                }
                "Income" -> {
                    "+ " to MaterialTheme.colorScheme.primary
                }
                else -> {
                    "" to MaterialTheme.colorScheme.tertiary
                }
            }
            Text(
                text = tx.amount.formatEuroAnnotated(prefix = amountPrefix),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = amountColor,
                modifier = Modifier.padding(start = 4.dp),
                softWrap = false
            )
        }
    }

    if (showEditDialog) {
        EditTransactionDialog(
            transaction = tx,
            viewModel = viewModel,
            onDismiss = { showEditDialog = false }
        )
    }
}

// --- SCREEN 2: HISTORY SCREEN ---


@Composable
fun EmojiSelector(
    selectedEmoji: String,
    onEmojiSelected: (String) -> Unit
) {
    val emojis = listOf(
        "💳", "💰", "💸", "🏦", "📈", "📅", "🔁", "💵", "👛", "📊", 
        "💲", "🪙", "💎", "🧾", "💹", "🏧", "💱", "⚖️", "🤝", "📦", 
        "💴", "💶", "💷", "🛍️", "🛒", "📉", "📋", "🃏", "🔐"
    )
    
    val chunkedEmojis = emojis.chunked(6)
    
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        chunkedEmojis.forEach { rowEmojis ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                rowEmojis.forEach { emoji ->
                    val isSelected = selectedEmoji == emoji
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                else Color.Transparent
                            )
                            .border(
                                width = if (isSelected) 2.dp else 0.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { onEmojiSelected(emoji) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 20.sp)
                    }
                }
                if (rowEmojis.size < 6) {
                    repeat(6 - rowEmojis.size) {
                        Spacer(modifier = Modifier.size(40.dp))
                    }
                }
            }
        }
    }
}


// --- UTILITY EXTENSION ---
fun String.toAccountEmoji(): String = when (this) {
    "Bank" -> "🏦"
    "Card" -> "💳"
    "Cash" -> "💵"
    "Conto Corrente" -> "🏦"
    else -> if (this.isNotBlank()) this else "💰"
}

// --- EDIT ACCOUNT DIALOG ---

// --- BUDGIE CUSTOM DROPDOWN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> BudgieDropdown(
    label: String,
    options: List<T>,
    selectedOption: T,
    optionToString: (T) -> String,
    onOptionSelected: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = optionToString(selectedOption),
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                IconButton(onClick = { expanded = true }) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                        contentDescription = null
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionToString(option)) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

// --- ADD CATEGORY SUBCATEGORY DIALOG ---

