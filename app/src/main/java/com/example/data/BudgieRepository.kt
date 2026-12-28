package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class BudgieRepository(
    private val dao: BudgieDao,
    private val runInTransaction: suspend (block: suspend () -> Unit) -> Unit = { it() }
) {

    val allAccounts: Flow<List<Account>> = dao.getAllAccounts()
    val allTransactions: Flow<List<Transaction>> = dao.getAllTransactions()
    val allCategories: Flow<List<Category>> = dao.getAllCategories()
    val allBudgets: Flow<List<Budget>> = dao.getAllBudgets()
    val allSavingsGoals: Flow<List<SavingsGoal>> = dao.getAllSavingsGoals()
    val allPlannedTransactions: Flow<List<PlannedTransaction>> = dao.getAllPlannedTransactions()

    suspend fun getAccountById(id: Int): Account? = dao.getAccountById(id)

    suspend fun insertAccount(account: Account): Long = dao.insertAccount(account)
    suspend fun updateAccount(account: Account) = dao.updateAccount(account)
    suspend fun deleteAccount(account: Account) = dao.deleteAccount(account)

    suspend fun insertTransaction(transaction: Transaction): Long = dao.insertTransaction(transaction)
    suspend fun updateTransaction(transaction: Transaction) = dao.updateTransaction(transaction)
    suspend fun deleteTransaction(transaction: Transaction) = dao.deleteTransaction(transaction)

    suspend fun insertCategory(category: Category): Long = dao.insertCategory(category)
    suspend fun updateCategory(category: Category) = dao.updateCategory(category)
    suspend fun deleteCategory(category: Category) = dao.deleteCategory(category)

    suspend fun insertBudget(budget: Budget): Long = dao.insertBudget(budget)
    suspend fun updateBudget(budget: Budget) = dao.updateBudget(budget)
    suspend fun deleteBudget(budget: Budget) = dao.deleteBudget(budget)

    suspend fun insertSavingsGoal(goal: SavingsGoal): Long = dao.insertSavingsGoal(goal)
    suspend fun updateSavingsGoal(goal: SavingsGoal) = dao.updateSavingsGoal(goal)
    suspend fun deleteSavingsGoal(goal: SavingsGoal) = dao.deleteSavingsGoal(goal)

    suspend fun insertPlannedTransaction(planned: PlannedTransaction): Long = dao.insertPlannedTransaction(planned)
    suspend fun updatePlannedTransaction(planned: PlannedTransaction) = dao.updatePlannedTransaction(planned)
    suspend fun deletePlannedTransaction(planned: PlannedTransaction) = dao.deletePlannedTransaction(planned)

    /**
     * Applies or reverts a transaction's effect on account balances.
     * @param sign +1 to apply the transaction, -1 to revert it.
     */
    private suspend fun applyBalanceDelta(
        type: String,
        amount: Double,
        sourceAccountId: Int,
        destinationAccountId: Int?,
        sign: Int
    ) {
        val src = dao.getAccountById(sourceAccountId) ?: return
        when (type) {
            "Expense" -> {
                dao.updateAccount(src.copy(balance = src.balance - (sign * amount)))
            }
            "Income" -> {
                dao.updateAccount(src.copy(balance = src.balance + (sign * amount)))
            }
            "Transfer" -> {
                if (destinationAccountId != null && destinationAccountId != sourceAccountId) {
                    val dest = dao.getAccountById(destinationAccountId) ?: return
                    dao.updateAccount(src.copy(balance = src.balance - (sign * amount)))
                    dao.updateAccount(dest.copy(balance = dest.balance + (sign * amount)))
                }
            }
        }
    }

    suspend fun addTransactionAtomically(transaction: Transaction) {
        runInTransaction {
            applyBalanceDelta(
                type = transaction.type,
                amount = transaction.amount,
                sourceAccountId = transaction.sourceAccountId,
                destinationAccountId = transaction.destinationAccountId,
                sign = 1
            )
            dao.insertTransaction(transaction)
        }
    }

    suspend fun updateTransactionAtomically(newTx: Transaction, oldTx: Transaction) {
        runInTransaction {
            applyBalanceDelta(
                type = oldTx.type,
                amount = oldTx.amount,
                sourceAccountId = oldTx.sourceAccountId,
                destinationAccountId = oldTx.destinationAccountId,
                sign = -1
            )
            applyBalanceDelta(
                type = newTx.type,
                amount = newTx.amount,
                sourceAccountId = newTx.sourceAccountId,
                destinationAccountId = newTx.destinationAccountId,
                sign = 1
            )
            dao.updateTransaction(newTx)
        }
    }

    suspend fun deleteTransactionAtomically(transaction: Transaction) {
        runInTransaction {
            applyBalanceDelta(
                type = transaction.type,
                amount = transaction.amount,
                sourceAccountId = transaction.sourceAccountId,
                destinationAccountId = transaction.destinationAccountId,
                sign = -1
            )
            dao.deleteTransaction(transaction)
        }
    }

    suspend fun executePlannedTransactionAtomically(
        planned: PlannedTransaction,
        transaction: Transaction,
        updatedPlanned: PlannedTransaction?,
        deleteAfterExecution: Boolean
    ) {
        runInTransaction {
            applyBalanceDelta(
                type = transaction.type,
                amount = transaction.amount,
                sourceAccountId = transaction.sourceAccountId,
                destinationAccountId = transaction.destinationAccountId,
                sign = 1
            )
            dao.insertTransaction(transaction)
            if (deleteAfterExecution) {
                dao.deletePlannedTransaction(planned)
            } else if (updatedPlanned != null) {
                dao.updatePlannedTransaction(updatedPlanned)
            }
        }
    }

    suspend fun completeSavingsGoalAtomically(
        goal: SavingsGoal,
        recordAsExpense: Boolean,
        amount: Double,
        fromAccountId: Int,
        categoryId: Int?,
        note: String,
        timestamp: Long
    ) {
        runInTransaction {
            if (recordAsExpense) {
                applyBalanceDelta(
                    type = "Expense",
                    amount = amount,
                    sourceAccountId = fromAccountId,
                    destinationAccountId = null,
                    sign = 1
                )
                dao.insertTransaction(
                    Transaction(
                        title = note.ifBlank { goal.name },
                        amount = amount,
                        type = "Expense",
                        timestamp = timestamp,
                        categoryId = categoryId,
                        sourceAccountId = fromAccountId
                    )
                )
                dao.insertTransaction(
                    Transaction(
                        title = "Svincolato per acquisto: ${goal.name}",
                        amount = amount,
                        type = "VirtualWithdrawal",
                        timestamp = timestamp,
                        sourceAccountId = fromAccountId
                    )
                )
            }
            dao.deleteSavingsGoal(goal)
        }
    }

    suspend fun replaceAllDataFromBackup(backup: BudgieBackup) {
        runInTransaction {
            clearAllUserData()

            val accountIdMap = mutableMapOf<Int, Int>()
            backup.accounts.forEach { acc ->
                val newId = dao.insertAccount(
                    Account(
                        name = acc.name.trim().ifEmpty { "Conto" },
                        type = acc.type,
                        balance = if (acc.balance.isFinite()) acc.balance else 0.0,
                        isIncludedInTotal = acc.isIncludedInTotal
                    )
                ).toInt()
                accountIdMap[acc.id] = newId
            }

            val categoryIdMap = mutableMapOf<Int, Int>()
            backup.categories.filter { it.parentCategoryId == null }.forEach { cat ->
                val newId = dao.insertCategory(
                    Category(
                        name = cat.name.trim().ifEmpty { "Categoria" },
                        iconEmoji = cat.iconEmoji.ifBlank { "🌍" },
                        parentCategoryId = null,
                        isCustom = cat.isCustom,
                        type = cat.type,
                        isQuickAction = cat.isQuickAction,
                        defaultAccountId = cat.defaultAccountId?.let { accountIdMap[it] }
                    )
                ).toInt()
                categoryIdMap[cat.id] = newId
            }
            backup.categories.filter { it.parentCategoryId != null }.forEach { subCat ->
                val newParentId = subCat.parentCategoryId?.let { categoryIdMap[it] }
                val newId = dao.insertCategory(
                    Category(
                        name = subCat.name.trim().ifEmpty { "Sottocategoria" },
                        iconEmoji = subCat.iconEmoji.ifBlank { "🌍" },
                        parentCategoryId = newParentId,
                        isCustom = subCat.isCustom,
                        type = subCat.type,
                        isQuickAction = subCat.isQuickAction,
                        defaultAccountId = subCat.defaultAccountId?.let { accountIdMap[it] }
                    )
                ).toInt()
                categoryIdMap[subCat.id] = newId
            }

            val goalIdMap = mutableMapOf<Int, Int>()
            backup.savingsGoals.forEach { goal ->
                val safeTarget = if (goal.targetAmount.isFinite() && goal.targetAmount >= 0.0) goal.targetAmount else 0.0
                val safeCurrent = if (goal.currentAmount.isFinite() && goal.currentAmount >= 0.0) goal.currentAmount else 0.0
                val newId = dao.insertSavingsGoal(
                    SavingsGoal(
                        name = goal.name.trim().ifEmpty { "Obiettivo" },
                        targetAmount = safeTarget,
                        currentAmount = safeCurrent,
                        deadline = goal.deadline,
                        iconEmoji = goal.iconEmoji
                    )
                ).toInt()
                goalIdMap[goal.id] = newId
            }

            backup.transactions.forEach { tx ->
                if (!tx.amount.isFinite() || tx.amount < 0.0) return@forEach
                val newSourceAcc = accountIdMap[tx.sourceAccountId] ?: return@forEach
                val newDestAcc = tx.destinationAccountId?.let { accountIdMap[it] }
                val newCatId = tx.categoryId?.let { categoryIdMap[it] }
                val newGoalId = tx.savingsGoalId?.let { goalIdMap[it] }

                dao.insertTransaction(
                    Transaction(
                        title = tx.title,
                        amount = tx.amount,
                        type = tx.type,
                        timestamp = tx.timestamp,
                        categoryId = newCatId,
                        sourceAccountId = newSourceAcc,
                        destinationAccountId = newDestAcc,
                        savingsGoalId = newGoalId,
                        isFromPlanned = tx.isFromPlanned
                    )
                )
            }

            backup.budgets.forEach { budget ->
                if (!budget.amountLimit.isFinite() || budget.amountLimit <= 0.0) return@forEach
                val newCatId = budget.categoryId?.let { categoryIdMap[it] }
                val newSubId = budget.subCategoryId?.let { categoryIdMap[it] }
                val newAccId = budget.accountId?.let { accountIdMap[it] }
                dao.insertBudget(
                    Budget(
                        categoryId = newCatId,
                        subCategoryId = newSubId,
                        accountId = newAccId,
                        amountLimit = budget.amountLimit,
                        period = budget.period,
                        notifyOnOverflow = budget.notifyOnOverflow,
                        autoRenew = budget.autoRenew,
                        createdAt = budget.createdAt,
                        isPinnedToHome = budget.isPinnedToHome
                    )
                )
            }

            backup.plannedTransactions.forEach { planned ->
                if (!planned.amount.isFinite() || planned.amount <= 0.0) return@forEach
                val newCatId = planned.categoryId?.let { categoryIdMap[it] }
                val newSubId = planned.subCategoryId?.let { categoryIdMap[it] }
                val newSourceAcc = accountIdMap[planned.sourceAccountId] ?: return@forEach
                val newDestAcc = planned.destinationAccountId?.let { accountIdMap[it] }

                dao.insertPlannedTransaction(
                    PlannedTransaction(
                        title = planned.title,
                        type = planned.type,
                        isRecurring = planned.isRecurring,
                        frequencyInterval = planned.frequencyInterval,
                        frequencyUnit = planned.frequencyUnit,
                        startDate = planned.startDate,
                        amount = planned.amount,
                        categoryId = newCatId,
                        subCategoryId = newSubId,
                        sourceAccountId = newSourceAcc,
                        destinationAccountId = newDestAcc,
                        lastExecutedDate = planned.lastExecutedDate,
                        isActive = planned.isActive
                    )
                )
            }
        }
    }

    suspend fun clearAllUserData() {
        dao.clearAccounts()
        dao.clearTransactions()
        dao.clearBudgets()
        dao.clearSavingsGoals()
        dao.clearPlannedTransactions()
        dao.clearCategories()
    }

    suspend fun seedInitialDataIfEmpty(language: String = "Italiano") {
        val categories = dao.getAllCategories().first()
        if (categories.isEmpty()) {
            val (cibo, rist, spesa, bar) = when (language) {
                "English" -> listOf("Food", "Restaurants", "Groceries", "Bar")
                "Español" -> listOf("Comida", "Restaurantes", "Supermercado", "Bar")
                "Català" -> listOf("Menjar", "Restaurants", "Supermercat", "Bar")
                "Français" -> listOf("Nourriture", "Restaurants", "Courses", "Bar")
                "Deutsch" -> listOf("Essen", "Restaurants", "Lebensmittel", "Bar")
                else -> listOf("Cibo", "Ristoranti", "Spesa", "Bar")
            }

            val (trasporti, carb, mezzi) = when (language) {
                "English" -> listOf("Transportation", "Fuel", "Public Transport")
                "Español" -> listOf("Transporte", "Combustible", "Transporte Público")
                "Català" -> listOf("Transport", "Combustible", "Transport Públic")
                "Français" -> listOf("Transports", "Carburant", "Transports en Commun")
                "Deutsch" -> listOf("Transport", "Kraftstoff", "Öffentliche Verkehrsmittel")
                else -> listOf("Trasporti", "Carburante", "Mezzi Pubblici")
            }

            val (casa, affitto, bollette) = when (language) {
                "English" -> listOf("Home", "Rent/Mortgage", "Bills")
                "Español" -> listOf("Casa", "Alquiler/Hipoteca", "Facturas")
                "Català" -> listOf("Casa", "Lloguer/Hipoteca", "Factures")
                "Français" -> listOf("Maison", "Loyer/Prêt", "Factures")
                "Deutsch" -> listOf("Zuhause", "Miete/Hypothek", "Rechnungen")
                else -> listOf("Casa", "Affitto/Mutuo", "Bollette")
            }

            val (svago, cinema, abbo) = when (language) {
                "English" -> listOf("Leisure", "Cinema", "Subscriptions")
                "Español" -> listOf("Ocio", "Cine", "Suscripciones")
                "Català" -> listOf("Oci", "Cinema", "Subscripcions")
                "Français" -> listOf("Loisirs", "Cinéma", "Abonnements")
                "Deutsch" -> listOf("Freizeit", "Kino", "Abonnements")
                else -> listOf("Svago", "Cinema", "Abbonamenti")
            }

            val (stipendio, lav, free) = when (language) {
                "English" -> listOf("Salary", "Main Job", "Freelance")
                "Español" -> listOf("Salario", "Trabajo Principal", "Freelance")
                "Català" -> listOf("Salari", "Feina Principal", "Freelance")
                "Français" -> listOf("Salaire", "Travail Principal", "Freelance")
                "Deutsch" -> listOf("Gehalt", "Hauptjob", "Freelance")
                else -> listOf("Stipendio", "Lavoro Principale", "Freelance")
            }

            val (invest, div) = when (language) {
                "English" -> listOf("Investments", "Dividends")
                "Español" -> listOf("Inversiones", "Dividendos")
                "Català" -> listOf("Inversions", "Dividends")
                "Français" -> listOf("Investissements", "Dividendes")
                "Deutsch" -> listOf("Investitionen", "Dividenden")
                else -> listOf("Investimenti", "Dividendi")
            }

            // Seed Categories
            val ciboId = dao.insertCategory(Category(name = cibo, iconEmoji = "🍕", parentCategoryId = null, type = "Expense")).toInt()
            dao.insertCategory(Category(name = rist, iconEmoji = "🍕", parentCategoryId = ciboId, type = "Expense"))
            dao.insertCategory(Category(name = spesa, iconEmoji = "🛒", parentCategoryId = ciboId, type = "Expense"))
            dao.insertCategory(Category(name = bar, iconEmoji = "☕", parentCategoryId = ciboId, type = "Expense"))

            val trasportiId = dao.insertCategory(Category(name = trasporti, iconEmoji = "🚗", parentCategoryId = null, type = "Expense")).toInt()
            dao.insertCategory(Category(name = carb, iconEmoji = "⛽", parentCategoryId = trasportiId, type = "Expense"))
            dao.insertCategory(Category(name = mezzi, iconEmoji = "🚌", parentCategoryId = trasportiId, type = "Expense"))

            val casaId = dao.insertCategory(Category(name = casa, iconEmoji = "🏠", parentCategoryId = null, type = "Expense")).toInt()
            dao.insertCategory(Category(name = affitto, iconEmoji = "🔑", parentCategoryId = casaId, type = "Expense"))
            dao.insertCategory(Category(name = bollette, iconEmoji = "⚡", parentCategoryId = casaId, type = "Expense"))

            val svagoId = dao.insertCategory(Category(name = svago, iconEmoji = "🎭", parentCategoryId = null, type = "Expense")).toInt()
            dao.insertCategory(Category(name = cinema, iconEmoji = "🎬", parentCategoryId = svagoId, type = "Expense"))
            dao.insertCategory(Category(name = abbo, iconEmoji = "📱", parentCategoryId = svagoId, type = "Expense"))

            // Seed Income Categories
            val stipendioId = dao.insertCategory(Category(name = stipendio, iconEmoji = "💼", parentCategoryId = null, type = "Income")).toInt()
            dao.insertCategory(Category(name = lav, iconEmoji = "🏢", parentCategoryId = stipendioId, type = "Income"))
            dao.insertCategory(Category(name = free, iconEmoji = "💻", parentCategoryId = stipendioId, type = "Income"))

            val investimentiId = dao.insertCategory(Category(name = invest, iconEmoji = "📈", parentCategoryId = null, type = "Income")).toInt()
            dao.insertCategory(Category(name = div, iconEmoji = "💰", parentCategoryId = investimentiId, type = "Income"))
        }
    }
}
