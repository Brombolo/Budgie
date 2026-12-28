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
fun DashboardScreen(
    viewModel: WalletViewModel,
    onNavigateToHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val aggregateBalance by viewModel.aggregateBalance.collectAsStateWithLifecycle()
    val selectedAccountId by viewModel.selectedAccountId.collectAsStateWithLifecycle()
    val dailyBudget by viewModel.dailyBudgetProgress.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val budgets by viewModel.budgets.collectAsStateWithLifecycle()
    val startOfWeek by viewModel.startOfWeek.collectAsStateWithLifecycle()
    val finMonthDay by viewModel.financialMonthStartDay.collectAsStateWithLifecycle()
    val budgetOn by viewModel.budgetModuleEnabled.collectAsStateWithLifecycle()
    val goalsOn by viewModel.goalsModuleEnabled.collectAsStateWithLifecycle()
    val totalAccantonato by viewModel.totalAccantonato.collectAsStateWithLifecycle()
    val totalSavedForGoalsByAccount by viewModel.totalSavedForGoalsByAccount.collectAsStateWithLifecycle()
    val showBudgieTip by viewModel.showBudgieTip.collectAsStateWithLifecycle()

    var showAddTxDialog by remember { mutableStateOf(false) }
    var addTxType by remember { mutableStateOf("Expense") } // "Expense", "Income", "Transfer"
    var showAddAccountDialog by remember { mutableStateOf(false) }

    val language by viewModel.appLanguage.collectAsStateWithLifecycle()
    var showQuickAddDialog by remember { mutableStateOf<Category?>(null) }
    var quickAddAmount by remember { mutableStateOf("") }

    val pagerState = rememberPagerState(
        initialPage = if (selectedAccountId == null) 0 else {
            val index = accounts.indexOfFirst { it.id == selectedAccountId }
            if (index != -1) index + 1 else 0
        },
        pageCount = { 1 + accounts.size }
    )

    LaunchedEffect(pagerState.currentPage, accounts) {
        val page = pagerState.currentPage
        val currentTargetId = if (page == 0) null else accounts.getOrNull(page - 1)?.id
        if (selectedAccountId != currentTargetId) {
            viewModel.selectAccount(currentTargetId)
        }
    }

    LaunchedEffect(selectedAccountId, accounts) {
        val targetPage = if (selectedAccountId == null) 0 else {
            val index = accounts.indexOfFirst { it.id == selectedAccountId }
            if (index != -1) index + 1 else 0
        }
        if (pagerState.currentPage != targetPage && targetPage < pagerState.pageCount) {
            pagerState.scrollToPage(targetPage)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // A. Dynamic Balance Hero Card (Slide Carousel)
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val displayTitle = if (page == 0) {
                "Saldo Totale".t(language)
            } else {
                val acc = accounts.getOrNull(page - 1)
                acc?.let { "${it.type.toAccountEmoji()} ${it.name}" } ?: ""
            }

            val isPageZero = (page == 0)
            val realBalance = if (isPageZero) {
                aggregateBalance
            } else {
                accounts.getOrNull(page - 1)?.balance ?: 0.0
            }

            val savedAmount = if (goalsOn) {
                if (isPageZero) {
                    totalAccantonato
                } else {
                    val accId = accounts.getOrNull(page - 1)?.id
                    if (accId != null) totalSavedForGoalsByAccount[accId] ?: 0.0 else 0.0
                }
            } else {
                0.0
            }

            val disposableBalance = realBalance - savedAmount

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(vertical = 28.dp, horizontal = 16.dp)
                    .testTag("aggregate_balance_card"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Subtitle filled badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = displayTitle,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    // Balance text (disposable) - Punto 9 (Responsive font)
                    ResponsiveTextAnnotated(
                        text = disposableBalance.formatEuroAnnotated(),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-1.5).sp
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                    )

                    // Small detail for accantonati if active
                    if (goalsOn && savedAmount > 0.0) {
                        Text(
                            text = buildAnnotatedString {
                                append("${"Accantonati:".t(language)} ")
                                append(savedAmount.formatEuroAnnotated())
                                append(" (${"Reale:".t(language)} ")
                                append(realBalance.formatEuroAnnotated())
                                append(")")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Swipe Indicator dots
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        repeat(1 + accounts.size) { i ->
                            val isSelected = (i == page)
                            Box(
                                modifier = Modifier
                                    .size(if (isSelected) 8.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary 
                                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                                    )
                            )
                        }
                    }
                }
            }
        }        // ⭐ B. INSERIMENTI RAPIDI (Quick Add Section)
        val quickCategories = categories.filter { it.isQuickAction }
        
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "INSERIMENTI RAPIDI".t(language),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )

            if (quickCategories.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Seleziona, nella sezione Categorie max 8 spese rapide".t(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                // Arrange in 2 rows, up to 4 items per row
                val rows = quickCategories.chunked(4)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { cat ->
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1.2f)
                                        .clickable {
                                            showQuickAddDialog = cat
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(cat.iconEmoji, fontSize = 26.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = cat.name,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            // Fill remaining slots in row if it has less than 4 items to keep spacing balanced
                            val emptySlots = 4 - rowItems.size
                            for (i in 0 until emptySlots) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Quick Add Amount input dialog
        if (showQuickAddDialog != null) {
            val targetCat = showQuickAddDialog!!
            var selectedAccountForQuickAdd by remember(targetCat) {
                mutableStateOf(
                    accounts.find { it.id == targetCat.defaultAccountId }
                    ?: accounts.find { it.id == selectedAccountId }
                    ?: accounts.firstOrNull()
                )
            }

            AlertDialog(
                onDismissRequest = { showQuickAddDialog = null; quickAddAmount = "" },
                title = { Text("Inserimento rapido".t(language)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("${"Inserisci l'importo per".t(language)}: ${targetCat.iconEmoji} ${targetCat.name}")
                        OutlinedTextField(
                            value = quickAddAmount,
                            onValueChange = { quickAddAmount = it },
                            label = { Text("Importo".t(language)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        if (accounts.isNotEmpty()) {
                            BudgieDropdown(
                                label = "Addebita su".t(language),
                                options = accounts,
                                selectedOption = selectedAccountForQuickAdd ?: accounts.first(),
                                optionToString = { it.name },
                                onOptionSelected = { selectedAccountForQuickAdd = it }
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val amountVal = quickAddAmount.replace(',', '.').toDoubleOrNull() ?: 0.0
                            if (amountVal > 0) {
                                val activeAccountId = selectedAccountForQuickAdd?.id ?: accounts.firstOrNull()?.id ?: 1
                                viewModel.addTransaction(
                                    title = targetCat.name,
                                    amount = amountVal,
                                    type = "Expense",
                                    categoryId = targetCat.id,
                                    sourceAccountId = activeAccountId,
                                    destinationAccountId = null
                                )
                                showQuickAddDialog = null
                                quickAddAmount = ""
                            }
                        }
                    ) {
                        Text("Conferma".t(language))
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showQuickAddDialog = null
                            quickAddAmount = ""
                        }
                    ) {
                        Text("Annulla".t(language))
                    }
                }
            )
        }


        // C. Bottoni Rapidi Bento (Replication of Quick Actions Bento from Stitch)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Spesa (Expense)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                    .clickable {
                        addTxType = "Expense"
                        showAddTxDialog = true
                    }
                    .padding(vertical = 16.dp, horizontal = 12.dp)
                    .testTag("quick_expense_btn"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AddCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = "Spesa".t(language),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            // Giroconto (Transfer) - Solo se ci sono più conti
            if (accounts.size > 1) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f))
                        .clickable {
                            addTxType = "Transfer"
                            showAddTxDialog = true
                        }
                        .padding(vertical = 16.dp, horizontal = 12.dp)
                        .testTag("quick_transfer_btn"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Text(
                        text = "Giroconto".t(language),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            // Entrata (Income)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f))
                    .clickable {
                        addTxType = "Income"
                        showAddTxDialog = true
                    }
                    .padding(vertical = 16.dp, horizontal = 12.dp)
                    .testTag("quick_income_btn"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Payments,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = "Entrata".t(language),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        // D. Mascotte (Budgie) Feedback & Tip Area (Replication of Tip Card from Stitch) OR Pinned Budget
        val pinnedBudget = if (budgetOn) budgets.find { it.isPinnedToHome } else null
        if (pinnedBudget != null) {
            val spending = viewModel.getBudgetSpending(pinnedBudget, transactions)
            val percentage = if (pinnedBudget.amountLimit > 0) (spending / pinnedBudget.amountLimit) else 0.0
            val progressColor = when {
                percentage < 0.7 -> Color(0xFF76D6A0) // Green
                percentage < 1.0 -> Color(0xFFFCD664) // Yellow
                else -> Color(0xFFBA1A1A)             // Red
            }
            
            val accountName = if (pinnedBudget.accountId == null) {
                "Tutti i Conti".t(language)
            } else {
                accounts.find { it.id == pinnedBudget.accountId }?.name ?: "Conto".t(language)
            }
            
            val cat = if (pinnedBudget.categoryId != null) categories.find { it.id == pinnedBudget.categoryId } else null
            val sub = if (pinnedBudget.subCategoryId != null) categories.find { it.id == pinnedBudget.subCategoryId } else null
            
            val categoryMainName = if (cat != null) {
                "${cat.iconEmoji} ${cat.name}"
            } else {
                "🌍 " + "Complessivo".t(language) + " ($accountName)"
            }
            
            val isAllSubcategories = pinnedBudget.categoryId != null && pinnedBudget.subCategoryId == null
            val subCategoryName = sub?.name ?: ""

            val periodLabel = when (pinnedBudget.period) {
                "Daily" -> "Giornaliero".t(language)
                "Weekly" -> "Settimanale".t(language)
                "Monthly" -> "Mensile".t(language)
                else -> "Mensile".t(language)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(20.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFCD664),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "Budget in Evidenza".t(language).uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = periodLabel.t(language),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = categoryMainName,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isAllSubcategories) {
                            Text(
                                text = "(Tutte le sottocategorie)".t(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else if (subCategoryName.isNotEmpty()) {
                            Text(
                                text = "($subCategoryName)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LinearProgressIndicator(
                            progress = { percentage.toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = progressColor,
                            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = spending.formatEuroAnnotated(),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = buildAnnotatedString {
                                        append("${"di".t(language)} ")
                                        append(pinnedBudget.amountLimit.formatEuroAnnotated())
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                )
                            }
                            Text(
                                text = "${(percentage * 100).toInt()}%",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = progressColor
                            )
                        }
                    }
                }
            }
        }

        if (showBudgieTip) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.15f))
                    .border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(16.dp)
            ) {
                // Close 'x' button in the top-right corner
                IconButton(
                    onClick = { viewModel.setShowBudgieTip(false) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Nascondi Tip",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // App icon/logo
                    Image(
                        painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.budgie_logo),
                        contentDescription = "Budgie Logo",
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .border(1.dp, MaterialTheme.colorScheme.secondaryContainer, CircleShape)
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Andamento Finanziario".t(language),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        var trendPeriod by remember { mutableStateOf("Settimana") } // "Settimana" | "Mese" | "Anno"

                        // Toggle Row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf("Settimana", "Mese", "Anno").forEach { period ->
                                val isSelected = trendPeriod == period
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary 
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        )
                                        .clickable { trendPeriod = period }
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = period.t(language),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Calculations
                        val nowTime = System.currentTimeMillis()
                        val bounds = when (trendPeriod) {
                            "Settimana" -> viewModel.getWeeklyPeriodBounds(nowTime, startOfWeek)
                            "Mese" -> viewModel.getMonthlyPeriodBounds(nowTime, finMonthDay)
                            else -> {
                                val currentCal = java.util.Calendar.getInstance().apply { timeInMillis = nowTime }
                                val currentYear = currentCal.get(Calendar.YEAR)
                                val startOfYear = java.util.Calendar.getInstance().apply {
                                    set(currentYear, java.util.Calendar.JANUARY, 1, 0, 0, 0)
                                    set(java.util.Calendar.MILLISECOND, 0)
                                }.timeInMillis
                                val endOfYear = java.util.Calendar.getInstance().apply {
                                    set(currentYear, java.util.Calendar.DECEMBER, 31, 23, 59, 59)
                                    set(java.util.Calendar.MILLISECOND, 999)
                                }.timeInMillis
                                Pair(startOfYear, endOfYear)
                            }
                        }

                        val filteredTx = transactions.filter { it.timestamp in bounds.first..bounds.second }
                        val totalExp = filteredTx.filter { it.type == "Expense" }.sumOf { it.amount }
                        val totalInc = filteredTx.filter { it.type == "Income" }.sumOf { it.amount }
                        val netBalance = totalInc - totalExp

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Entrate:".t(language), style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                                Text(
                                    text = totalInc.formatEuroAnnotated(prefix = "+"),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF006D43)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Spese:".t(language), style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                                Text(
                                    text = totalExp.formatEuroAnnotated(prefix = "-"),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFFBA1A1A)
                                )
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Risparmio netto:".t(language), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                Text(
                                    text = kotlin.math.abs(netBalance).formatEuroAnnotated(prefix = if (netBalance >= 0) "+" else "-"),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (netBalance >= 0) Color(0xFF006D43) else Color(0xFFBA1A1A)
                                )
                            }
                        }
                    }
                }
            }
        }

        // E. Attività Recenti Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Attività Recenti".t(language),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            TextButton(onClick = onNavigateToHistory) {
                Text(
                    text = "Vedi Tutto".t(language),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // F. Recent transactions list items (Max 4)
        val recentTx = transactions.take(4)
        if (recentTx.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Nessuna transazione registrata.".t(language), color = Color.Gray)
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                recentTx.forEach { tx ->
                    TransactionItemRow(tx = tx, viewModel = viewModel)
                }
            }
        }
    }

    // --- POPUP DIALOGS ---
    if (showAddTxDialog) {
        AddTransactionDialog(
            type = addTxType,
            viewModel = viewModel,
            onDismiss = { showAddTxDialog = false }
        )
    }

    if (showAddAccountDialog) {
        AddAccountDialog(
            viewModel = viewModel,
            onDismiss = { showAddAccountDialog = false }
        )
    }
}

